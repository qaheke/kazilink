package com.example.kazilink.ui.theme.screens.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.kazilink.data.MessageViewModel
import com.example.kazilink.models.Message
import com.example.kazilink.models.UserModel
import com.example.kazilink.navigation.ROUTE_CHAT
import com.example.kazilink.ui.theme.screens.home.BottomNavBar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun MessagesScreen(navController: NavController) {
    val messageViewModel: MessageViewModel = viewModel()
    val chatPartners by messageViewModel.conversations.collectAsState()
    var isLoading by remember { mutableStateOf(true) }

    // Premium Palette - Using theme constants
    val darkBg = MaterialTheme.colorScheme.background
    val accentPrimary = MaterialTheme.colorScheme.primary
    val textWhite = MaterialTheme.colorScheme.onBackground

    LaunchedEffect(Unit) {
        messageViewModel.listenForConversations()
        // Simple delay to hide loader after initial fetch attempt
        kotlinx.coroutines.delay(1000)
        isLoading = false
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController) },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(
                    text = "MESSAGES",
                    style = MaterialTheme.typography.headlineMedium,
                    color = accentPrimary,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
            }
        },
        containerColor = darkBg
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accentPrimary)
            }
        } else if (chatPartners.isEmpty()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(accentPrimary.copy(alpha = 0.3f), Color.Transparent))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MarkEmailUnread,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = accentPrimary
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "NO CONVERSATIONS",
                    color = textWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
            ) {
                items(chatPartners) { (partnerId, lastMsg) ->
                    ChatPartnerItem(
                        partnerId = partnerId, 
                        lastMsg = lastMsg, 
                        onClick = {
                            navController.navigate("$ROUTE_CHAT/$partnerId")
                        },
                        onDelete = {
                            messageViewModel.deleteConversation(partnerId)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatPartnerItem(partnerId: String, lastMsg: Message, onClick: () -> Unit, onDelete: () -> Unit) {
    val accentSecondary = MaterialTheme.colorScheme.secondary
    val accentPrimary = MaterialTheme.colorScheme.primary
    val textWhite = MaterialTheme.colorScheme.onBackground
    val cardBg = MaterialTheme.colorScheme.surface

    var partnerName by remember { mutableStateOf("Loading...") }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Chat?") },
            text = { Text("Are you sure you want to delete this entire conversation?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("DELETE", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    LaunchedEffect(partnerId) {
        FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
            .getReference("users").child(partnerId)
            .get().addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(UserModel::class.java)
                partnerName = user?.firstName ?: "User"
                profileImageUrl = user?.profileImageUrl
            }
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { showDeleteDialog = true }
                )
            },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!profileImageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = profileImageUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(accentSecondary.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = partnerName.take(1).uppercase(),
                        color = accentSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partnerName.uppercase(),
                    color = textWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = lastMsg.text,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = accentPrimary.copy(alpha = 0.5f)
            )
        }
    }
}
