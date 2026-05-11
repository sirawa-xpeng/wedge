package com.example.wedge.data.repository

import com.example.wedge.data.Expense
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val userId: String?
        get() = auth.currentUser?.uid

    private val userExpensesCollection
        get() = userId?.let { uid ->
            firestore.collection("users").document(uid).collection("expenses")
        }

    suspend fun saveExpense(expense: Expense) {
        userExpensesCollection?.let { collection ->
            // Using ID as document name to avoid duplicates during sync
            val expenseMap = hashMapOf(
                "id" to expense.id,
                "title" to expense.title,
                "amount" to expense.amount,
                "date" to expense.date,
                "category" to expense.category
            )
            collection.document(expense.id.toString()).set(expenseMap, SetOptions.merge()).await()
        }
    }

    suspend fun getAllExpenses(): List<Expense> {
        return userExpensesCollection?.get()?.await()?.map { doc ->
            Expense(
                id = (doc.get("id") as? Long)?.toInt() ?: 0,
                title = doc.getString("title") ?: "",
                amount = doc.getDouble("amount") ?: 0.0,
                date = doc.getLong("date") ?: 0L,
                category = doc.getString("category") ?: "Other"
            )
        } ?: emptyList()
    }

    suspend fun deleteExpense(expenseId: Int) {
        userExpensesCollection?.document(expenseId.toString())?.delete()?.await()
    }
}
