package com.example.wedge.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.wedge.WedgeApplication
import com.example.wedge.data.Expense
import com.example.wedge.data.ExpenseDao
import com.example.wedge.data.repository.FirestoreRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(val text: String, val isUser: Boolean)

class ExpenseViewModel(
    private val expenseDao: ExpenseDao,
    private val firestoreRepository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val generativeModel = Firebase.ai.generativeModel(
        modelName = "gemini-flash-latest",
    )

    private val _aiInsight = MutableStateFlow<String?>(null)
    val aiInsight: StateFlow<String?> = _aiInsight.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Hi! I'm Wedge, your AI finance assistant. You can tell me about your expenses or ask for insights.", false)
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    val expenses: StateFlow<List<Expense>> = expenseDao.getAllExpenses()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Sync Firestore to Room on startup
        viewModelScope.launch {
            try {
                val remoteExpenses = firestoreRepository.getAllExpenses()
                if (remoteExpenses.isNotEmpty()) {
                    remoteExpenses.forEach { expenseDao.insertExpense(it) }
                }
            } catch (e: Exception) {
                // Silently fail or log for crashlytics
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as WedgeApplication
                return ExpenseViewModel(application.database.expenseDao()) as T
            }
        }
    }

    fun addExpense(title: String, amount: Double, category: String = "Other") {
        viewModelScope.launch {
            val expense = Expense(
                title = title,
                amount = amount,
                date = System.currentTimeMillis(),
                category = category
            )
            // Save to Local Room
            val id = expenseDao.insertExpense(expense).toInt()
            val expenseWithId = expense.copy(id = id)
            
            // Sync to Firestore
            try {
                firestoreRepository.saveExpense(expenseWithId)
            } catch (e: Exception) {
                // Handle sync error (e.g., store for later sync)
            }
        }
    }

    fun getAIInsights() {
        val currentExpenses = expenses.value
        if (currentExpenses.isEmpty()) {
            _aiInsight.value = "Add some expenses first so I can analyze your spending!"
            return
        }

        _isAnalyzing.value = true
        viewModelScope.launch {
            try {
                val expenseSummary = currentExpenses.joinToString("\n") { 
                    "${it.title}: $${it.amount} on ${java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date(it.date))}"
                }
                
                val prompt = "Analyze these expenses and give me a short, helpful financial insight or tip:\n$expenseSummary"
                
                val response = generativeModel.generateContent(
                    content { text(prompt) }
                )
                _aiInsight.value = response.text
            } catch (e: Exception) {
                _aiInsight.value = "Error getting insights: ${e.message}"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun quickAddExpense(prompt: String, onSuccess: () -> Unit) {
        _chatMessages.value += ChatMessage(prompt, true)
        viewModelScope.launch {
            try {
                val aiPrompt = """
                    Parse the following text into an expense. 
                    Text: "$prompt"
                    Return ONLY a JSON object with "title" (String), "amount" (Double), and a short "feedback" (String) message to the user confirming the addition.
                    If you can't find an amount, assume 0.0. If you can't find a title, use "Unknown".
                """.trimIndent()

                val response = generativeModel.generateContent(
                    content { text(aiPrompt) }
                )
                
                val resultText = response.text ?: ""
                val jsonRegex = """\{.*\}""".toRegex(RegexOption.DOT_MATCHES_ALL)
                val jsonMatch = jsonRegex.find(resultText)?.value

                if (jsonMatch != null) {
                    val title = """ "title"\s*:\s*"([^"]*)" """.toRegex().find(jsonMatch)?.groupValues?.get(1) ?: "Unknown"
                    val amount = """ "amount"\s*:\s*([\d.]+) """.toRegex().find(jsonMatch)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
                    val feedback = """ "feedback"\s*:\s*"([^"]*)" """.toRegex().find(jsonMatch)?.groupValues?.get(1) ?: "Got it! Added $title."
                    
                    addExpense(title, amount)
                    _chatMessages.value += ChatMessage(feedback, false)
                    onSuccess()
                } else {
                    _chatMessages.value += ChatMessage("I'm not sure I understood that. Could you try rephrasing? e.g., '10 for coffee'", false)
                }
            } catch (e: Exception) {
                _chatMessages.value += ChatMessage("Sorry, I'm having trouble connecting right now.", false)
            }
        }
    }
}
