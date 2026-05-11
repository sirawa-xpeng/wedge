package com.example.wedge.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedge.data.Expense
import java.text.SimpleDateFormat
import java.util.*
import com.example.wedge.ui.theme.WedgeTheme
import com.example.wedge.ui.ExpenseViewModel

// Modern Fintech Palette
private val DarkBg = Color(0xFF000000)
private val CardBg = Color(0xFF1C1C1E)
private val BlueAccent = Color(0xFF3B82F6)
private val BlueGradient = Brush.verticalGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB)))
private val MintAccent = Color(0xFFB2F2BB)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGrey = Color(0xFF8E949A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onAddExpenseClick: () -> Unit,
    onRevampClick: () -> Unit,
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onActivityClick: () -> Unit = {},
) {
    val expenses by viewModel.expenses.collectAsState()
    val aiInsight by viewModel.aiInsight.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()

    HomeScreenContent(
        expenses = expenses,
        aiInsight = aiInsight,
        isAnalyzing = isAnalyzing,
        onAddExpenseClick = onAddExpenseClick,
        onRevampClick = onRevampClick,
        onChatClick = onChatClick,
        onProfileClick = onProfileClick,
        onActivityClick = onActivityClick,
        onAnalyzeClick = { viewModel.getAIInsights() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    expenses: List<Expense>,
    aiInsight: String?,
    isAnalyzing: Boolean,
    onAddExpenseClick: () -> Unit,
    onRevampClick: () -> Unit,
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onActivityClick: () -> Unit = {},
    onAnalyzeClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dashboard", style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Summer 2024", style = MaterialTheme.typography.labelSmall, color = TextGrey)
                }
                Row {
                    IconButton(onClick = onChatClick, modifier = Modifier.size(40.dp).clip(CircleShape).background(CardBg)) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = TextWhite, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = onProfileClick, modifier = Modifier.size(40.dp).clip(CircleShape).background(CardBg)) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = TextWhite, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = onRevampClick, modifier = Modifier.size(40.dp).clip(CircleShape).background(CardBg)) {
                        Icon(Icons.Default.GridView, contentDescription = "Menu", tint = TextWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // AI Insight Section (Active/Functional)
                item {
                    Surface(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp).fillMaxWidth(),
                        color = CardBg,
                        shape = RoundedCornerShape(24.dp),
                        onClick = onAnalyzeClick
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = BlueAccent)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = aiInsight ?: "Tap to get AI spending insights",
                                color = if (aiInsight == null) TextGrey else TextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Balance Card
                item {
                    Box(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(BlueGradient)
                            .padding(24.dp)
                    ) {
                        Column {
                            Text("Total Balance", color = TextWhite.copy(alpha = 0.8f), fontSize = 14.sp)
                            val totalBalance = expenses.sumOf { it.amount }
                            Text("$${String.format(Locale.getDefault(), "%.2f", totalBalance)}", color = TextWhite, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                            
                            Spacer(Modifier.weight(1f))
                            
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MintAccent, modifier = Modifier.size(14.dp))
                                        Text("Income", color = TextWhite.copy(alpha = 0.8f), fontSize = 12.sp)
                                    }
                                    Text("$0.00", color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color(0xFFFF6B6B), modifier = Modifier.size(14.dp))
                                        Text("Expenses", color = TextWhite.copy(alpha = 0.8f), fontSize = 12.sp)
                                    }
                                    Text("$${String.format(Locale.getDefault(), "%.2f", totalBalance)}", color = TextWhite, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Spending by Category
                item {
                    Text(
                        "Spending by Category",
                        modifier = Modifier.padding(horizontal = 24.dp),
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Dummy Donut Chart
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                            Canvas(modifier = Modifier.size(100.dp)) {
                                drawArc(
                                    color = Color.DarkGray,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 20f, cap = StrokeCap.Round)
                                )
                            }
                            Text("0%", color = TextWhite, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(Modifier.width(32.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CategoryItem("Food & Drink", "$0.00", Color(0xFFFACC15))
                            CategoryItem("Transport", "$0.00", Color(0xFF60A5FA))
                            CategoryItem("Shopping", "$0.00", Color(0xFFF472B6))
                            CategoryItem("Bills", "$0.00", Color(0xFF4ADE80))
                        }
                    }
                }

                // Recent Transactions
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Transactions", color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("See All", color = BlueAccent, fontSize = 12.sp)
                    }
                }

                items(expenses) { expense ->
                    TransactionItem(expense)
                }
                
                if (expenses.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            Text("No transactions yet", color = TextGrey)
                        }
                    }
                }
            }
        }
        
        // Navigation / FAB
        Box(modifier = Modifier.fillMaxSize()) {
            // Floating Action Button
            Box(modifier = Modifier.fillMaxSize().padding(24.dp).padding(bottom = 60.dp), contentAlignment = Alignment.BottomEnd) {
                FloatingActionButton(
                    onClick = onAddExpenseClick,
                    containerColor = BlueAccent,
                    contentColor = TextWhite,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }

            // Bottom Navigation
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                Surface(
                    color = CardBg,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HomeBottomNavItem("Dashboard", Icons.Default.Home, isSelected = true)
                        HomeBottomNavItem("Loans", Icons.AutoMirrored.Filled.Assignment, isSelected = false, onClick = onRevampClick)
                        
                        Spacer(modifier = Modifier.width(56.dp)) // Space for FAB-like area if needed, or just padding
                        
                        HomeBottomNavItem("Activity", Icons.Default.SwapHoriz, isSelected = false, onClick = onActivityClick)
                        HomeBottomNavItem("Profile", Icons.Default.Person, isSelected = false, onClick = onProfileClick)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeBottomNavItem(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally, 
        modifier = Modifier
            .width(80.dp)
            .clickable { onClick() }
    ) {
        Icon(icon, contentDescription = null, tint = if (isSelected) BlueAccent else TextGrey, modifier = Modifier.size(24.dp))
        Text(label, fontSize = 9.sp, color = if (isSelected) BlueAccent else TextGrey)
    }
}

@Composable
fun CategoryItem(name: String, amount: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(name, color = TextGrey, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(amount, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TransactionItem(expense: Expense) {
    val categoryIcon = when (expense.category) {
        "Food" -> Icons.Default.Restaurant
        "Transport" -> Icons.Default.DirectionsCar
        "Shopping" -> Icons.Default.ShoppingBag
        "Bills" -> Icons.Default.Receipt
        "Entertainment" -> Icons.Default.ConfirmationNumber
        "Health" -> Icons.Default.Favorite
        "Home" -> Icons.Default.Home
        "Education" -> Icons.Default.School
        else -> Icons.Default.Category
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .fillMaxWidth(),
        color = CardBg,
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(DarkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = BlueAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(expense.title, color = TextWhite, fontWeight = FontWeight.SemiBold)
                Text(
                    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(expense.date)),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextGrey
                )
            }
            Text("-$${String.format(Locale.getDefault(), "%.2f", expense.amount)}", color = TextWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    WedgeTheme {
        HomeScreenContent(
            expenses = emptyList(),
            aiInsight = "You're spending 15% less than last week. Great job!",
            isAnalyzing = false,
            onAddExpenseClick = {},
            onRevampClick = {},
            onChatClick = {},
            onProfileClick = {},
            onAnalyzeClick = {}
        )
    }
}
