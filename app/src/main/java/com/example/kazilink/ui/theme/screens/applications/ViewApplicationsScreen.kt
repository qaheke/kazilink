package com.example.kazilink.ui.theme.screens.applications

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.kazilink.models.Job
import com.example.kazilink.models.Application as JobApplication
import com.example.kazilink.models.UserModel
import com.example.kazilink.ui.theme.screens.notifications.NotificationItem
import com.example.kazilink.navigation.ROUTE_CHAT
import com.example.kazilink.navigation.ROUTE_PROFILE
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewApplicationsScreen(navController: NavController, jobId: String) {
    val context = LocalContext.current
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentPrimary = MaterialTheme.colorScheme.primary
    val textWhite = MaterialTheme.colorScheme.onBackground

    var applications by remember { mutableStateOf<List<JobApplication>>(emptyList()) }
    var jobObject by remember { mutableStateOf<Job?>(null) }
    var jobTitle by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showStkPrompt by remember { mutableStateOf(false) }
    var acceptedApplicantName by remember { mutableStateOf("") }

    DisposableEffect(jobId) {
        val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
        
        // Fetch Job Details
        database.getReference("jobs").child(jobId).get().addOnSuccessListener {
            jobObject = it.getValue(Job::class.java)
            jobTitle = jobObject?.title ?: ""
        }

        val ref = database.getReference("applications").child(jobId)
        
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<JobApplication>()
                for (child in snapshot.children) {
                    child.getValue(JobApplication::class.java)?.let { list.add(it) }
                }
                applications = list.sortedByDescending { it.timestamp }
                isLoading = false
            }
            override fun onCancelled(error: DatabaseError) {
                isLoading = false
            }
        }
        
        ref.addValueEventListener(listener)
        
        onDispose {
            ref.removeEventListener(listener)
        }
    }

    fun handleAccept(app: JobApplication) {
        val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
        
        // 1. Update Application Status
        db.getReference("applications").child(jobId).child(app.id).child("status").setValue("ACCEPTED")
            .addOnSuccessListener {
                // 2. Update Job Status to CLOSED
                db.getReference("jobs").child(jobId).child("status").setValue("CLOSED")

                // 3. Notify the Applicant
                val notifId = db.getReference("notifications").child(app.applicantId).push().key ?: ""
                val notification = NotificationItem(
                    id = notifId,
                    title = "Job Granted! 🎊",
                    message = "Congratulations! You have been selected for the gig: $jobTitle. Check your messages to coordinate with the poster.",
                    type = "JOB_ACCEPTED",
                    timestamp = System.currentTimeMillis()
                )
                db.getReference("notifications").child(app.applicantId).child(notifId).setValue(notification)
                
                acceptedApplicantName = app.applicantName
                showSuccessDialog = true
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("APPLICATIONS", fontWeight = FontWeight.Black, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = darkBg,
                    titleContentColor = textWhite,
                    navigationIconContentColor = textWhite
                )
            )
        },
        containerColor = darkBg
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = accentPrimary)
            } else if (applications.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No applications yet.", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(applications) { app ->
                        ApplicationItem(
                            app = app,
                            navController = navController,
                            cardBg = cardBg,
                            accentPrimary = accentPrimary,
                            textWhite = textWhite,
                            paymentMethod = jobObject?.paymentMethod ?: "Cash after gig",
                            onAccept = { handleAccept(app) },
                            onPay = { showStkPrompt = true }
                        )
                    }
                }
            }

            if (showSuccessDialog) {
                SuccessCelebrationDialog(
                    applicantName = acceptedApplicantName,
                    onDismiss = { showSuccessDialog = false }
                )
            }

            if (showStkPrompt) {
                StkPushDialog(
                    amount = jobObject?.budget ?: "0",
                    onConfirm = {
                        showStkPrompt = false
                        Toast.makeText(context, "M-PESA prompt sent successfully!", Toast.LENGTH_LONG).show()
                    },
                    onDismiss = { showStkPrompt = false }
                )
            }
        }
    }
}

@Composable
fun StkPushDialog(amount: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            modifier = Modifier.width(320.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(48.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "M-PESA",
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Do you want to pay $amount to KAZILINK for this gig?",
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4) pin = it },
                    label = { Text("Enter M-PESA PIN", color = Color.Gray) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color(0xFF4CAF50),
                        unfocusedBorderColor = Color.LightGray,
                        cursorColor = Color(0xFF4CAF50)
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        enabled = pin.length >= 4
                    ) {
                        Text("PAY", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SuccessCelebrationDialog(applicantName: String, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(32.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1E1E1E), Color(0xFF121212))))
                    .border(2.dp, Color(0xFF4CAF50).copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .padding(32.dp)
            ) {
                Text(
                    "🎊 MASSIVE SELECTION! 🎊",
                    color = Color(0xFF4CAF50),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFF4CAF50)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "You've chosen",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
                
                Text(
                    applicantName.uppercase(),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Text(
                    "for this gig!",
                    color = Color.Gray,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("AWESOME", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ApplicationItem(
    app: JobApplication,
    navController: NavController,
    cardBg: Color,
    accentPrimary: Color,
    textWhite: Color,
    paymentMethod: String = "Cash after gig",
    onAccept: () -> Unit,
    onPay: () -> Unit
) {
    val context = LocalContext.current
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    val dateString = sdf.format(Date(app.timestamp))
    val isAccepted = app.status == "ACCEPTED"

    // Fetch Applicant Details
    var applicantData by remember { mutableStateOf<UserModel?>(null) }
    LaunchedEffect(app.applicantId) {
        val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
        db.getReference("users").child(app.applicantId).get().addOnSuccessListener {
            applicantData = it.getValue(UserModel::class.java)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("$ROUTE_PROFILE/${app.applicantId}") },
        colors = CardDefaults.cardColors(containerColor = if (isAccepted) Color(0xFF1B3921) else cardBg),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (isAccepted) 8.dp else 4.dp),
        border = if (isAccepted) BorderStroke(1.dp, Color(0xFF4CAF50)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (isAccepted) Color(0xFF4CAF50).copy(alpha = 0.2f) else accentPrimary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isAccepted) Icons.Default.CheckCircle else Icons.Default.Person, 
                    contentDescription = null, 
                    tint = if (isAccepted) Color(0xFF4CAF50) else accentPrimary
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(app.applicantName, color = textWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    if (isAccepted) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "SELECTED",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = Color(0xFF4CAF50),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                
                Text(
                    text = applicantData?.bio ?: "Loading bio...",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    maxLines = 2,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(dateString, color = Color.Gray, fontSize = 12.sp)
            }
            
            Row {
                if (!isAccepted) {
                    IconButton(onClick = onAccept) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Accept", tint = Color(0xFF4CAF50))
                    }
                } else {
                    // Pay Button if M-Pesa
                    if (paymentMethod == "Via M-Pesa") {
                        IconButton(onClick = onPay) {
                            Icon(
                                Icons.Default.Payments,
                                contentDescription = "Pay via M-Pesa",
                                tint = Color(0xFF4CAF50)
                            )
                        }
                    }
                }

                var showMessageDialog by remember { mutableStateOf(false) }

                IconButton(onClick = { showMessageDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Message", tint = accentPrimary)
                }

                if (showMessageDialog) {
                    AlertDialog(
                        onDismissRequest = { showMessageDialog = false },
                        title = { Text("SEND MESSAGE", fontWeight = FontWeight.Black) },
                        text = { Text("How would you like to contact ${app.applicantName}?") },
                        confirmButton = {
                            TextButton(onClick = {
                                showMessageDialog = false
                                navController.navigate("$ROUTE_CHAT/${app.applicantId}")
                            }) {
                                Text("IN-APP MESSAGE", color = accentPrimary, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showMessageDialog = false
                                applicantData?.phone?.let { phone ->
                                    val intent = Intent(Intent.ACTION_VIEW)
                                    val url = "https://api.whatsapp.com/send?phone=$phone"
                                    intent.data = Uri.parse(url)
                                    context.startActivity(intent)
                                }
                            }) {
                                Text("WHATSAPP", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }
            }
        }
    }
}
