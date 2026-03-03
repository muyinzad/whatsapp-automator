package com.waautomator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhatsAppAutomatorTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showFab by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WA Automator") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { /* Settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                    label = { Text("Auto Reply") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                    label = { Text("Bulk") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                    label = { Text("Quick") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                    label = { Text("Schedule") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Logs") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when (selectedTab) {
                0 -> AutoReplyTab()
                1 -> BulkMessageTab()
                2 -> QuickReplyTab()
                3 -> ScheduleTab()
                4 -> LogsTab()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoReplyTab() {
    var showAddDialog by remember { mutableStateOf(false) }
    val replies = remember { 
        mutableStateListOf(
            AutoReplyItem("hello", "Hi! How can I help you?", true),
            AutoReplyItem("price", "Our prices start from \$10", true),
            AutoReplyItem("delivery", "Delivery takes 2-3 business days", true)
        )
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Auto Replies", style = MaterialTheme.typography.headlineSmall)
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        replies.forEach { reply ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Keyword: ${reply.keyword}", style = MaterialTheme.typography.titleMedium)
                        Text("Reply: ${reply.response}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(
                        checked = reply.isActive,
                        onCheckedChange = { reply.isActive = it }
                    )
                }
            }
        }
    }
    
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Auto Reply") },
            text = {
                Column {
                    OutlinedTextField(
                        value = "",
                        onValueChange = { },
                        label = { Text("Keyword") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = "",
                        onValueChange = { },
                        label = { Text("Response") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkMessageTab() {
    var messageText by remember { mutableStateOf("") }
    var contactsText by remember { mutableStateOf("") }
    var delaySeconds by remember { mutableIntStateOf(5) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Bulk Message", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = messageText,
            onValueChange = { messageText = it },
            label = { Text("Message") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = contactsText,
            onValueChange = { contactsText = it },
            label = { Text("Phone Numbers (one per line)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            supportingText = { Text("+1234567890") }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text("Delay: $delaySeconds seconds")
            Slider(
                value = delaySeconds.toFloat(),
                onValueChange = { delaySeconds = it.toInt() },
                valueRange = 1f..30f,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = { /* Send bulk */ },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Send to All")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedButton(
            onClick = { /* Import contacts */ },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.FileUpload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Import from CSV")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickReplyTab() {
    var showAddDialog by remember { mutableStateOf(false) }
    val quickReplies = remember { 
        mutableStateListOf(
            QuickReplyItem("greet", "Hey! Thanks for messaging us! 👋", 45),
            QuickReplyItem("thanks", "Thank you for your purchase! 🎉", 32),
            QuickReplyItem("shipping", "Your order will ship tomorrow! 📦", 28),
            QuickReplyItem("hours", "We're open 9AM-6PM Monday-Saturday", 15)
        )
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Quick Replies", style = MaterialTheme.typography.headlineSmall)
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        quickReplies.forEach { reply ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                onClick = { /* Copy to clipboard */ }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "/${reply.shortcut}", 
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(reply.message, style = MaterialTheme.typography.bodyMedium)
                        Text("Used ${reply.useCount} times", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleTab() {
    var showAddDialog by remember { mutableStateOf(false) }
    val scheduledMessages = remember { 
        mutableStateListOf(
            ScheduledItem("John", "+1234567890", "Happy Birthday! 🎂", "Tomorrow 9AM", true),
            ScheduledItem("Mom", "+0987654321", "Call me when you can", "Today 5PM", true)
        )
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Scheduled Messages", style = MaterialTheme.typography.headlineSmall)
            FilledTonalButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Schedule")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        scheduledMessages.forEach { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.contactName, style = MaterialTheme.typography.titleMedium)
                        Text(item.message, style = MaterialTheme.typography.bodyMedium)
                        Text(item.time, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = item.isActive,
                        onCheckedChange = { item.isActive = it }
                    )
                }
            }
        }
    }
}

@Composable
fun LogsTab() {
    val logs = remember { 
        mutableStateListOf(
            LogItem("+1234567890", "Hello!", "Sent", "2 min ago"),
            LogItem("+0987654321", "Thanks for your help!", "Sent", "5 min ago"),
            LogItem("+1122334455", "Is this available?", "Failed", "1 hour ago")
        )
    }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Message Logs", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        
        logs.forEach { log ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.phone, style = MaterialTheme.typography.titleSmall)
                        Text(log.message, style = MaterialTheme.typography.bodyMedium)
                        Text(log.time, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        log.status,
                        color = if (log.status == "Sent") 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

// Data classes for UI
data class AutoReplyItem(
    var keyword: String,
    var response: String,
    var isActive: Boolean
)

data class QuickReplyItem(
    val shortcut: String,
    val message: String,
    val useCount: Int
)

data class ScheduledItem(
    val contactName: String,
    val phoneNumber: String,
    val message: String,
    val time: String,
    var isActive: Boolean
)

data class LogItem(
    val phone: String,
    val message: String,
    val status: String,
    val time: String
)
