package com.example.wedge.ui.add_expense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wedge.ui.theme.WedgeTheme
import com.example.wedge.ui.ExpenseViewModel

private val DarkBg = Color(0xFF000000)
private val CardBg = Color(0xFF1C1C1E)
private val BlueAccent = Color(0xFF3B82F6)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGrey = Color(0xFF8E949A)

data class Category(val name: String, val icon: ImageVector, val color: Color)

val categories = listOf(
    Category("Food", Icons.Default.Restaurant, Color(0xFFFACC15)),
    Category("Transport", Icons.Default.DirectionsCar, Color(0xFF60A5FA)),
    Category("Shopping", Icons.Default.ShoppingBag, Color(0xFFF472B6)),
    Category("Bills", Icons.Default.Receipt, Color(0xFF4ADE80)),
    Category("Entertainment", Icons.Default.ConfirmationNumber, Color(0xFFA78BFA)),
    Category("Health", Icons.Default.Favorite, Color(0xFFFB7185)),
    Category("Home", Icons.Default.Home, Color(0xFF38BDF8)),
    Category("Education", Icons.Default.School, Color(0xFFFB923C))
)

@Composable
fun AddExpenseScreen(
    viewModel: ExpenseViewModel,
    onNavigateBack: () -> Unit,
) {
    AddExpenseScreenContent(
        onNavigateBack = onNavigateBack,
        onSaveExpense = { title, amount, category ->
            viewModel.addExpense(title, amount, category)
            onNavigateBack()
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreenContent(
    onNavigateBack: () -> Unit = {},
    onSaveExpense: (String, Double, String) -> Unit
) {
    var amount by remember { mutableStateOf("0") }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var note by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Text(
                    text = "Add Transaction",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(48.dp)) // Balanced back button
            }

            Spacer(Modifier.height(24.dp))

            // Type Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBg)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(BlueAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Expense", color = TextWhite, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Income", color = TextGrey)
                }
            }

            Spacer(Modifier.height(32.dp))

            // Amount
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Amount", color = TextGrey, fontSize = 14.sp)
                TextField(
                    value = "$$amount",
                    onValueChange = { 
                        if (it.startsWith("$")) {
                            amount = it.substring(1)
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = BlueAccent
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        color = TextWhite,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            Spacer(Modifier.height(24.dp))

            // Category Grid
            Text("Category", color = TextWhite, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categories) { category ->
                    CategoryIconItem(
                        category = category,
                        isSelected = selectedCategory == category,
                        onClick = { selectedCategory = category }
                    )
                }
            }

            // Description
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BlueAccent,
                    unfocusedBorderColor = CardBg,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    val amountDouble = amount.toDoubleOrNull() ?: 0.0
                    onSaveExpense(note.ifBlank { selectedCategory.name }, amountDouble, selectedCategory.name)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BlueAccent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Add Transaction", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun CategoryIconItem(category: Category, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) category.color else CardBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                category.icon,
                contentDescription = category.name,
                tint = if (isSelected) Color.Black else category.color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(category.name, color = if (isSelected) TextWhite else TextGrey, fontSize = 10.sp)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun AddExpenseScreenPreview() {
    WedgeTheme {
        AddExpenseScreenContent(onSaveExpense = { _, _, _ -> })
    }
}
