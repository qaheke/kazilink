package com.example.kazilink.ui.theme.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.auth.FirebaseAuth
import com.example.kazilink.ui.theme.*

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "SYSTEM", // "MESSAGE", "JOB", "SYSTEM"
    val timestamp: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    val colorScheme = MaterialTheme.colorScheme
    
    val auth = FirebaseAuth.getInstance()
    val userId = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    val notificationsRef = database.getReference("notifications").child(userId ?: "anonymous")

    // Real-time Notifications
    var notifications by remember { mutableStateOf(listOf<NotificationItem>()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(userId) {
        if (userId == null) {
            isLoading = false
            return@DisposableEffect onDispose {}
        }
        
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<NotificationItem>()
                for (child in snapshot.children) {
                    try {
                        val item = child.getValue(NotificationItem::class.java)
                        if (item != null) {
                            list.add(item.copy(id = child.key ?: ""))
                        }
                    } catch (e: Exception) {
                        // Skip corrupted items instead of crashing
                    }
                }
                notifications = list.reversed()
                isLoading = false
            }

            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        }
        notificationsRef.addValueEventListener(listener)
        
        onDispose {
            notificationsRef.removeEventListener(listener)
        }
    }

    val mainGradient = Brush.verticalGradient(
        colors = listOf(colorScheme.primary.copy(alpha = 0.1f), colorScheme.background)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("NOTIFICATIONS", fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = colorScheme.onBackground) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colorScheme.primary)
                    }
                },
                actions = {
                    if (notifications.isNotEmpty()) {
                        IconButton(onClick = { notificationsRef.removeValue() }) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear All", tint = Color.Red.copy(alpha = 0.7f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(mainGradient).padding(padding)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colorScheme.primary)
                }
            } else if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = colorScheme.onBackground.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("NO NOTIFICATIONS", color = colorScheme.onBackground.copy(alpha = 0.3f), fontWeight = FontWeight.Bold)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(notifications) { item ->
                        NotificationCard(item) {
                            notificationsRef.child(item.id).removeValue()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCard(item: NotificationItem, onDelete: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    val accentColor = when(item.type) {
        "MESSAGE" -> colorScheme.primary
        "JOB" -> colorScheme.secondary
        "SYSTEM" -> colorScheme.tertiary
        else -> colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.RadioButtonChecked, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title.uppercase(), color = accentColor, fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.sp)
                Text(item.message, color = colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("RECEIVED: ${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(item.timestamp)}", color = colorScheme.onSurface.copy(alpha = 0.5f), fontSize = 10.sp)
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete, 
                    contentDescription = "Delete", 
                    tint = colorScheme.onSurface.copy(alpha = 0.2f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
