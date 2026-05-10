package com.example.wedge.ui.chat

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.wedge.ui.ExpenseViewModel
import com.example.wedge.ui.ChatMessage

private val DarkBg = Color(0xFF000000)
private val CardBg = Color(0xFF1C1C1E)
private val MintAccent = Color(0xFFB2F2BB)
private val TextWhite = Color(0xFFFFFFFF)
private val TextGrey = Color(0xFF8E949A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Text(
                    "Wedge AI Assistant",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { /* History */ }) {
                    Icon(Icons.Default.History, contentDescription = "History", tint = TextWhite)
                }
            }

            // Chat Messages or Prompt Cards
            Box(modifier = Modifier.weight(1f)) {
                if (messages.size <= 1) { // Only welcome message
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AIPromptCard("Who is this person?", "Select a Photo", Icons.Default.AddPhotoAlternate)
                        Spacer(Modifier.height(12.dp))
                        AIPromptCard("What type of plant is this?", "Select a Photo", Icons.Default.CameraAlt)
                        Spacer(Modifier.height(12.dp))
                        AIPromptCard("Summarize this PDF file", "Select from Files", Icons.Default.Description)
                        Spacer(Modifier.height(12.dp))
                        AIPromptCard("Summarize this web page", "Add URL", Icons.Default.Link)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages) { message ->
                            ChatBubble(message.text, message.isUser)
                        }
                    }
                }
            }

            // Bottom Input Bar
            ChatInputBarModern(onSend = { viewModel.quickAddExpense(it) {} })

            // Bottom Nav Mock
            BottomNavPlaceholder()
        }
    }
}

@Composable
fun AIPromptCard(title: String, subtitle: String, icon: ImageVector) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { /* Action */ },
        color = CardBg
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = TextGrey, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(subtitle, color = TextGrey, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: String, isUser: Boolean) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            color = if (isUser) MintAccent else CardBg,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 20.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(14.dp),
                color = if (isUser) Color.Black else TextWhite,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun ChatInputBarModern(onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }

    Surface(
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { /* Add file/image */ },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(CardBg)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = TextWhite)
            }
            
            Spacer(Modifier.width(12.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp)),
                placeholder = { Text("Write a message...", color = TextGrey, fontSize = 14.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = CardBg,
                    unfocusedContainerColor = CardBg,
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite
                ),
                trailingIcon = {
                    if (text.isNotBlank()) {
                        IconButton(onClick = { onSend(text); text = "" }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MintAccent)
                        }
                    }
                },
                singleLine = true
            )
        }
    }
}

@Composable
fun BottomNavPlaceholder() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(DarkBg)
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem("Chat", Icons.Default.ChatBubbleOutline, true)
        BottomNavItem("Explore", Icons.Default.GridView, false)
        BottomNavItem("Recents", Icons.Default.History, false)
    }
}

@Composable
fun BottomNavItem(label: String, icon: ImageVector, isSelected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon, 
            contentDescription = label, 
            tint = if (isSelected) MintAccent else TextGrey,
            modifier = Modifier.size(24.dp)
        )
        Text(label, color = if (isSelected) MintAccent else TextGrey, fontSize = 10.sp)
    }
}

@Preview
@Composable
fun ChatScreenPreview() {
    WedgeTheme {
        ChatScreenContentPlaceholder()
    }
}

@Composable
fun ChatScreenContentPlaceholder() {
    Surface(color = DarkBg, modifier = Modifier.fillMaxSize()) {
        Column {
            Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextWhite)
                Spacer(Modifier.width(16.dp))
                Text("Wedge AI Assistant", color = TextWhite, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Default.History, contentDescription = null, tint = TextWhite)
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                AIPromptCard("Who is this person?", "Select a Photo", Icons.Default.AddPhotoAlternate)
                Spacer(Modifier.height(12.dp))
                AIPromptCard("What type of plant is this?", "Select a Photo", Icons.Default.CameraAlt)
                Spacer(Modifier.height(12.dp))
                AIPromptCard("Summarize this PDF file", "Select from Files", Icons.Default.Description)
                Spacer(Modifier.height(12.dp))
                AIPromptCard("Summarize this web page", "Add URL", Icons.Default.Link)
            }
            
            ChatInputBarModern(onSend = {})
            BottomNavPlaceholder()
        }
    }
}
