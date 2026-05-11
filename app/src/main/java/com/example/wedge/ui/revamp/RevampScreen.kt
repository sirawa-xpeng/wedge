package com.example.wedge.ui.revamp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedge.ui.theme.WedgeTheme

// Modern Fintech Palette (Matching the rest of the app)
private val DarkBg = Color(0xFF000000)
private val CardBg = Color(0xFF1C1C1E)
private val BlueAccent = Color(0xFF3B82F6)
private val MintAccent = Color(0xFFB2F2BB)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGrey = Color(0xFF8E949A)
private val StatusOrange = Color(0xFFF59E0B)

data class LoanItem(
    val id: Int,
    val type: String,
    val amount: String,
    val org: String,
    val date: String,
    val dueDate: String,
    val reminder: String,
    val status: String,
)

val mockLoans = listOf(
    LoanItem(1, "Personal Loan", "150,000", "KCB Bank", "2024-02-10", "2024-08-10", "3 days before", "Active"),
    LoanItem(2, "Business Loan", "500,000", "Faulu Kenya", "2024-01-15", "2025-01-15", "7 days before", "Active"),
    LoanItem(3, "M-Pesa Fuliza", "35,000", "Safaricom", "2024-03-05", "2024-06-05", "1 day before", "Pending"),
    LoanItem(4, "Credit Card Debt", "75,000", "Standard Chartered", "2024-02-20", "2024-07-20", "5 days before", "Active"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevampScreen(
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onActivityClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = DarkBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBg,
                    titleContentColor = TextWhite,
                    navigationIconContentColor = TextWhite
                ),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text("Loans & Debts", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Overview of your loans and obligations", style = MaterialTheme.typography.labelSmall, color = TextGrey)
                    }
                },
                actions = {
                    BadgedBox(
                        badge = { Badge(containerColor = Color.Red) { Text("3", color = Color.White) } },
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = TextWhite)
                    }
                }
            )
        },
        bottomBar = {
            BottomNavigationMock(
                onDashboardClick = onDashboardClick,
                onProfileClick = onProfileClick,
                onAddClick = onAddClick,
                onActivityClick = onActivityClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status Summary Card
            item {
                StatusCard()
            }

            // Loans & Debts Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Your Loans & Debts", fontWeight = FontWeight.Bold, color = TextWhite)
                    Text("View all", color = BlueAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Loans Table
            item {
                LoansTable(mockLoans)
            }

            // Reminders Card
            item {
                RemindersCard()
            }

            // Summary Info
            item {
                SummaryInfoCard()
            }

            // Other Financial Disciplines
            item {
                Text("Other Financial Disciplines", fontWeight = FontWeight.Bold, color = TextWhite, modifier = Modifier.padding(vertical = 8.dp))
                DisciplinesGrid()
            }
            
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun StatusCard() {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueAccent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("You're in good shape", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextWhite)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                }
                Text("Stay on top of your payments and keep your financial health strong.", fontSize = 12.sp, color = TextGrey)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Active", fontSize = 10.sp, color = TextGrey)
                Text("4", fontWeight = FontWeight.Bold, color = BlueAccent)
                Spacer(Modifier.height(4.dp))
                Text("Total", fontSize = 10.sp, color = TextGrey)
                Text("KES 760k", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextWhite)
            }
        }
    }
}

@Composable
fun LoansTable(loans: List<LoanItem>) {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            // Table Header
            Row(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.03f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableHeaderCell("#", 30.dp)
                TableHeaderCell("Loan / Debt Type", 120.dp)
                TableHeaderCell("Amount (KES)", 100.dp)
                TableHeaderCell("Organisation", 120.dp)
                TableHeaderCell("Accredited On", 100.dp)
                TableHeaderCell("Due Date", 100.dp)
                TableHeaderCell("Reminder", 120.dp)
                TableHeaderCell("Status", 80.dp)
            }
            
            // Table Rows
            loans.forEach { loan ->
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TableCell(loan.id.toString(), 30.dp)
                    TableCell(loan.type, 120.dp, fontWeight = FontWeight.Medium)
                    TableCell(loan.amount, 100.dp)
                    TableCell(loan.org, 120.dp)
                    TableCell(loan.date, 100.dp)
                    TableCell(loan.dueDate, 100.dp)
                    TableCell(loan.reminder, 120.dp)
                    StatusBadge(loan.status, 80.dp)
                }
            }
        }
    }
}

@Composable
fun TableHeaderCell(text: String, width: Dp = 100.dp) {
    Text(text, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGrey, modifier = Modifier.width(width))
}

@Composable
fun TableCell(text: String, width: Dp, fontWeight: FontWeight = FontWeight.Normal) {
    Text(text, fontSize = 11.sp, color = TextWhite, fontWeight = fontWeight, modifier = Modifier.width(width))
}

@Composable
fun StatusBadge(status: String, width: Dp) {
    val color = if (status == "Active") MintAccent else StatusOrange
    Box(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(status, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RemindersCard() {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = StatusOrange, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Reminders", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextWhite)
            }
            Spacer(Modifier.height(16.dp))
            ReminderItem("Personal Loan payment due in 76 days")
            ReminderItem("Business Loan payment due in 225 days")
            ReminderItem("M-Pesa Fuliza payment due in 24 days")
            ReminderItem("Credit Card payment due in 69 days")
        }
    }
}

@Composable
fun ReminderItem(text: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(StatusOrange))
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 12.sp, color = TextGrey)
    }
}

@Composable
fun SummaryInfoCard() {
    Surface(
        color = CardBg,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryPart("Total Outstanding", "KES 760k", BlueAccent)
            VerticalDivider(modifier = Modifier.height(30.dp), color = Color.White.copy(alpha = 0.1f))
            SummaryPart("Active", "4", BlueAccent)
            VerticalDivider(modifier = Modifier.height(30.dp), color = Color.White.copy(alpha = 0.1f))
            SummaryPart("Next Due", "June 05", TextWhite)
        }
    }
}

@Composable
fun SummaryPart(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 10.sp, color = TextGrey)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = valueColor, textAlign = TextAlign.Center)
    }
}

@Composable
fun DisciplinesGrid() {
    val disciplines = listOf(
        Pair("Investments", Icons.AutoMirrored.Filled.TrendingUp),
        Pair("Insurance", Icons.Default.Shield),
        Pair("Savings", Icons.Default.Savings),
        Pair("Subscriptions", Icons.Default.CardMembership),
        Pair("Budgets", Icons.Default.PieChart),
        Pair("Goals", Icons.Default.TrackChanges),
        Pair("Payments", Icons.Default.Payments),
        Pair("Reports", Icons.Default.Assessment)
    )
    
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (i in disciplines.indices step 4) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                for (j in 0 until 4) {
                    if ((i + j) < disciplines.size) {
                        DisciplineCard(disciplines[i + j].first, disciplines[i + j].second, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DisciplineCard(title: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.aspectRatio(1f),
        color = CardBg,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = BlueAccent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, color = TextWhite)
            Text("Explore", fontSize = 8.sp, color = TextGrey)
        }
    }
}

@Composable
fun BottomNavigationMock(
    onDashboardClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onActivityClick: () -> Unit = {}
) {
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
            BottomNavItem("Dashboard", Icons.Default.Home, isSelected = false, onClick = onDashboardClick)
            BottomNavItem("Loans", Icons.AutoMirrored.Filled.Assignment, true)
            
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = BlueAccent,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp).offset(y = (-16).dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
            
            BottomNavItem("Activity", Icons.Default.SwapHoriz, false, onClick = onActivityClick)
            BottomNavItem("Profile", Icons.Default.Person, false, onClick = onProfileClick)
        }
    }
}

@Composable
fun BottomNavItem(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit = {}) {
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

@Preview(showBackground = true)
@Composable
fun RevampScreenPreview() {
    WedgeTheme {
        RevampScreen(onBackClick = {})
    }
}
