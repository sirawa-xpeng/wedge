package com.example.wedge.ui.activity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedge.ui.theme.WedgeTheme
import java.text.SimpleDateFormat
import java.util.*

data class ActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val icon: ImageVector,
    val category: String,
    val timestamp: Long,
    val status: ActivityStatus = ActivityStatus.COMPLETED,
    val isIncome: Boolean = false
)

enum class ActivityStatus {
    COMPLETED, PENDING, FAILED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    onBackClick: () -> Unit,
    onDashboardClick: () -> Unit = {},
    onRevampClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val allActivities = remember { getMockActivities() }
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var selectedActivity by remember { mutableStateOf<ActivityItem?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }

    val filters = listOf("All", "Sent", "Received", "Pending")

    // Filter logic
    val filteredActivities = remember(selectedFilter, searchQuery) {
        allActivities.filter { activity ->
            val matchesFilter = when (selectedFilter) {
                "Sent" -> !activity.isIncome && activity.status == ActivityStatus.COMPLETED
                "Received" -> activity.isIncome
                "Pending" -> activity.status == ActivityStatus.PENDING
                else -> true
            }
            val matchesSearch = activity.title.contains(searchQuery, ignoreCase = true) || 
                              activity.category.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (isSearchActive) {
                SearchTopAppBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onCloseClick = { 
                        isSearchActive = false
                        searchQuery = ""
                    }
                )
            } else {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    title = {
                        Text("Activity", fontWeight = FontWeight.Bold)
                    },
                    actions = {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                        Box {
                            IconButton(onClick = { showFilterMenu = true }) {
                                Icon(Icons.Default.Tune, contentDescription = "Filter")
                            }
                            DropdownMenu(
                                expanded = showFilterMenu,
                                onDismissRequest = { showFilterMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Oldest First") },
                                    onClick = { showFilterMenu = false },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Sort, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("High to Low") },
                                    onClick = { showFilterMenu = false },
                                    leadingIcon = { Icon(Icons.Default.ArrowDownward, null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Low to High") },
                                    onClick = { showFilterMenu = false },
                                    leadingIcon = { Icon(Icons.Default.ArrowUpward, null) }
                                )
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            BottomNavigationMock(
                onDashboardClick = onDashboardClick,
                onRevampClick = onRevampClick,
                onAddClick = onAddClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            if (filteredActivities.isEmpty()) {
                EmptyActivityState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val grouped = filteredActivities.groupBy { formatDate(it.timestamp) }
                    
                    grouped.forEach { (date, items) ->
                        item {
                            Text(
                                text = date,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        
                        items(items) { activity ->
                            ActivityRow(activity) {
                                selectedActivity = activity
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog
    selectedActivity?.let { activity ->
        ActivityDetailDialog(
            activity = activity,
            onDismiss = { selectedActivity = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopAppBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onCloseClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        title = {
            TextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search activities...") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                singleLine = true
            )
        },
        navigationIcon = {
            IconButton(onClick = onCloseClick) {
                Icon(Icons.Default.Close, contentDescription = "Close Search")
            }
        }
    )
}

@Composable
fun EmptyActivityState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.History,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "No activities found",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ActivityRow(activity: ActivityItem, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Surface(
                modifier = Modifier.size(48.dp),
                color = if (activity.isIncome) 
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                else 
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        activity.icon,
                        contentDescription = null,
                        tint = if (activity.isIncome) 
                            MaterialTheme.colorScheme.secondary 
                        else 
                            MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    activity.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    activity.subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Amount
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (activity.isIncome) "+" else "-"} ${activity.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (activity.isIncome) 
                        MaterialTheme.colorScheme.secondary 
                    else 
                        MaterialTheme.colorScheme.onSurface
                )
                if (activity.status != ActivityStatus.COMPLETED) {
                    Text(
                        text = activity.status.name.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 10.sp,
                        color = if (activity.status == ActivityStatus.PENDING) 
                            Color(0xFFFFA500) 
                        else 
                            Color.Red
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityDetailDialog(activity: ActivityItem, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    color = if (activity.isIncome) MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(activity.icon, null, tint = if (activity.isIncome) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(activity.title, fontWeight = FontWeight.Bold)
                Text("${if (activity.isIncome) "+" else "-"} ${activity.amount}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow("Status", activity.status.name.lowercase().replaceFirstChar { it.uppercase() })
                DetailRow("Date", formatDate(activity.timestamp))
                DetailRow("Time", SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(activity.timestamp)))
                DetailRow("Category", activity.category)
                DetailRow("Transaction ID", "WEDGE-${activity.id}")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.1f))
                Text(activity.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun BottomNavigationMock(
    onDashboardClick: () -> Unit = {},
    onRevampClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem("Dashboard", Icons.Default.Home, false, onClick = onDashboardClick)
            BottomNavItem("Loans", Icons.AutoMirrored.Filled.Assignment, false, onClick = onRevampClick)

            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.size(56.dp).offset(y = (-16).dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }

            BottomNavItem("Activity", Icons.Default.SwapHoriz, true)
            BottomNavItem("Profile", Icons.Default.Person, false, onClick = onProfileClick)
        }
    }
}

@Composable
fun BottomNavItem(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit = {}) {
    val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp).clickable { onClick() }
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Text(label, fontSize = 9.sp, color = color)
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun getMockActivities(): List<ActivityItem> {
    val now = System.currentTimeMillis()
    val day = 24 * 60 * 60 * 1000L
    
    return listOf(
        ActivityItem("1", "Grocery Store", "Sent to Supermarket", "45.00", Icons.Default.ShoppingCart, "Shopping", now),
        ActivityItem("2", "Salary Deposit", "Received from Wedge Corp", "3,500.00", Icons.Default.AccountBalanceWallet, "Income", now - 2 * 60 * 60 * 1000, isIncome = true),
        ActivityItem("3", "Netflix Subscription", "Auto-payment", "15.99", Icons.Default.Movie, "Entertainment", now - day),
        ActivityItem("4", "David Sirawa", "Sent to Friend", "200.00", Icons.Default.Person, "Transfer", now - day, ActivityStatus.PENDING),
        ActivityItem("5", "Starbucks", "Coffee & Snacks", "8.50", Icons.Default.Coffee, "Food", now - 2 * day),
        ActivityItem("6", "Gym Membership", "Monthly fee", "50.00", Icons.Default.FitnessCenter, "Health", now - 3 * day),
        ActivityItem("7", "Amazon", "Tech gadgets", "120.00", Icons.Default.ShoppingBag, "Shopping", now - 4 * day, ActivityStatus.FAILED),
        ActivityItem("8", "Refund", "Returned item", "45.00", Icons.AutoMirrored.Filled.Undo, "Refund", now - 5 * day, isIncome = true)
    )
}

@Preview(showBackground = true)
@Composable
fun ActivityScreenPreview() {
    WedgeTheme {
        ActivityScreen(onBackClick = {})
    }
}
