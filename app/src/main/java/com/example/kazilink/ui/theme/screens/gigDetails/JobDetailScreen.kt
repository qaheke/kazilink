package com.example.kazilink.ui.theme.screens.gigDetails

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kazilink.ui.theme.screens.notifications.NotificationItem
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.navigation.ROUTE_CHAT
import com.example.kazilink.navigation.ROUTE_UPDATE_POST
import com.example.kazilink.navigation.ROUTE_HOME
import com.example.kazilink.models.Job
import com.example.kazilink.models.Application as JobApplication
import com.example.kazilink.models.UserModel
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    navController: NavController = rememberNavController(),
    jobId: String? = null
) {
    val context = LocalContext.current
    // Premium Palette - Using theme constants
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentPrimary = MaterialTheme.colorScheme.primary // GoldYellow
    val accentSecondary = MaterialTheme.colorScheme.secondary // ElectricRed
    val textWhite = MaterialTheme.colorScheme.onBackground

    val mainGradient = Brush.verticalGradient(
        colors = listOf(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), darkBg)
    )

    // Placeholder job data (In real app, fetch using jobId)
    var job by remember {
        mutableStateOf(Job(
            title = "Loading...",
            description = "Fetching gig details...",
            budget = "---",
            location = "Scanning...",
            category = "General",
            postedBy = "System"
        ))
    }

    var hasApplied by remember { mutableStateOf(false) }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val isClosed = job.status == "CLOSED"

    LaunchedEffect(jobId, currentUserId) {
        if (jobId != null) {
            val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
            
            // Fetch job details
            db.getReference("jobs").child(jobId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        snapshot.getValue(Job::class.java)?.let { job = it }
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })

            // Check if user has already applied
            if (currentUserId != null) {
                db.getReference("applications").child(jobId)
                    .orderByChild("applicantId").equalTo(currentUserId)
                    .addValueEventListener(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            hasApplied = snapshot.exists()
                        }
                        override fun onCancelled(error: DatabaseError) {}
                    })
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "GIG DETAILS", 
                        fontWeight = FontWeight.Black, 
                        letterSpacing = 2.sp,
                        color = textWhite
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textWhite)
                    }
                },
                actions = {
                    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                    if (currentUserId == job.contact) {
                        IconButton(onClick = {
                            navController.navigate("$ROUTE_UPDATE_POST/${job.id}")
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Gig", tint = textWhite)
                        }
                        IconButton(onClick = {
                            val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
                            db.getReference("jobs").child(job.id).removeValue().addOnSuccessListener {
                                Toast.makeText(context, "Gig deleted successfully", Toast.LENGTH_SHORT).show()
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_HOME) { inclusive = true }
                                }
                            }.addOnFailureListener {
                                Toast.makeText(context, "Failed to delete gig", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Gig", tint = Color.Red)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(mainGradient)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Image
                if (job.imageUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(job.imageUrl),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(modifier = Modifier.padding(24.dp)) {
                    // Header Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, shape = RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(accentPrimary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = accentPrimary.copy(alpha = 0.1f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, accentPrimary.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = job.category.uppercase(),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = accentPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = job.title,
                                color = textWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp,
                                lineHeight = 34.sp
                            )
                            if (isClosed) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "ACCEPTED / FULFILLED",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = Color(0xFF4CAF50),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(job.location, color = Color.Gray, fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                text = "COMPENSATION",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = job.budget,
                                color = accentPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 32.sp
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (job.paymentMethod == "Via M-Pesa") Icons.Default.PhoneAndroid else Icons.Default.Payments,
                                    contentDescription = null,
                                    tint = accentSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = job.paymentMethod,
                                    color = accentSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Description Section
                    Text(
                        text = "DESCRIPTION",
                        color = textWhite.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = cardBg.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = job.description,
                            modifier = Modifier.padding(20.dp),
                            color = Color.LightGray,
                            lineHeight = 24.sp,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Posted By
                    Text(
                        text = "POSTED BY",
                        color = textWhite.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(cardBg, RoundedCornerShape(20.dp))
                            .clickable {
                                if (job.contact.isNotEmpty()) {
                                    navController.navigate("profile/${job.contact}")
                                }
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(accentSecondary.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = accentSecondary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(job.postedBy, color = textWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Verified Client", color = accentPrimary, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        var posterPhone by remember { mutableStateOf("") }
                        LaunchedEffect(job.contact) {
                            if (job.contact.isNotEmpty()) {
                                FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
                                    .getReference("users").child(job.contact)
                                    .addListenerForSingleValueEvent(object : ValueEventListener {
                                        override fun onDataChange(snapshot: DataSnapshot) {
                                            posterPhone = snapshot.getValue(UserModel::class.java)?.phone ?: ""
                                        }
                                        override fun onCancelled(error: DatabaseError) {}
                                    })
                            }
                        }

                        var showMessageDialog by remember { mutableStateOf(false) }

                        IconButton(onClick = { 
                            if (job.contact.isNotEmpty()) {
                                showMessageDialog = true
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Message, contentDescription = "Message", tint = accentPrimary)
                        }

                        if (showMessageDialog) {
                            AlertDialog(
                                onDismissRequest = { showMessageDialog = false },
                                title = { Text("SEND MESSAGE", fontWeight = FontWeight.Black) },
                                text = { Text("How would you like to contact ${job.postedBy}?") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showMessageDialog = false
                                        navController.navigate("$ROUTE_CHAT/${job.contact}")
                                    }) {
                                        Text("IN-APP MESSAGE", color = accentPrimary, fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = {
                                        showMessageDialog = false
                                        if (posterPhone.isNotEmpty()) {
                                            val intent = Intent(Intent.ACTION_VIEW)
                                            val url = "https://api.whatsapp.com/send?phone=$posterPhone"
                                            intent.data = Uri.parse(url)
                                            context.startActivity(intent)
                                        }
                                    }) {
                                        Text("WHATSAPP", color = Color(0xFF25D366), fontWeight = FontWeight.Bold)
                                    }
                                }
                            )
                        }

                        // WhatsApp Button
                        IconButton(onClick = {
                            if (posterPhone.isNotEmpty()) {
                                val intent = Intent(Intent.ACTION_VIEW)
                                val url = "https://api.whatsapp.com/send?phone=$posterPhone"
                                intent.data = Uri.parse(url)
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "WhatsApp",
                                tint = Color(0xFF25D366)
                            )
                        }

                        IconButton(onClick = { 
                            if (posterPhone.isNotEmpty()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$posterPhone"))
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Icon(Icons.Default.Phone, contentDescription = "Call", tint = accentPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Apply Button
                    val isPoster = currentUserId == job.contact
                    
                    if (!isPoster) {
                        Button(
                            onClick = {
                                val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
                                
                                if (currentUserId == null) {
                                    Toast.makeText(context, "Please sign in to perform this action", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                // Apply for Gig
                                db.getReference("users").child(currentUserId).child("firstName").get().addOnSuccessListener { snapshot ->
                                    val applicantName = snapshot.getValue(String::class.java) ?: "A user"

                                    // 1. Notify the Applicant (Confirmation)
                                    val appNotifId = db.getReference("notifications").child(currentUserId).push().key ?: ""
                                    val applicantAlert = NotificationItem(
                                        id = appNotifId,
                                        title = "Application Sent",
                                        message = "You have applied for: ${job.title}",
                                        type = "JOB",
                                        timestamp = System.currentTimeMillis()
                                    )
                                    db.getReference("notifications").child(currentUserId).child(appNotifId).setValue(applicantAlert)

                                    // 2. Notify the Poster (The Owner of the Gig)
                                    if (job.contact.isNotEmpty()) {
                                        val posterNotifId = db.getReference("notifications").child(job.contact).push().key ?: ""
                                        val posterAlert = NotificationItem(
                                            id = posterNotifId,
                                            title = "New Applicant! 🚀",
                                            message = "$applicantName has expressed interest in your gig: ${job.title}",
                                            type = "JOB",
                                            timestamp = System.currentTimeMillis()
                                        )
                                        db.getReference("notifications").child(job.contact).child(posterNotifId).setValue(posterAlert)
                                        
                                        // 3. Save Application Record
                                        val appId = db.getReference("applications").child(jobId ?: "").push().key ?: ""
                                        val application = JobApplication(
                                            id = appId,
                                            jobId = jobId ?: "",
                                            applicantId = currentUserId,
                                            applicantName = applicantName,
                                            timestamp = System.currentTimeMillis()
                                        )
                                        db.getReference("applications").child(jobId ?: "").child(appId).setValue(application)
                                    }

                                    Toast.makeText(context, "Application Broadcasted!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !hasApplied && !isClosed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .shadow(16.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (hasApplied || isClosed) Brush.horizontalGradient(listOf(Color.Gray, Color.DarkGray))
                                        else Brush.horizontalGradient(listOf(accentSecondary, accentPrimary))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    when {
                                        isClosed -> "GIG CLOSED (FULFILLED)"
                                        hasApplied -> "APPLIED FOR THIS GIG"
                                        else -> "APPLY FOR THIS GIG"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.sp,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        // Poster view - Show "View Applications" button instead
                        Button(
                            onClick = {
                                navController.navigate("view_applications/${jobId}")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .shadow(16.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF4CAF50))) // Green gradient
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "VIEW APPLICATIONS",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewJobDetailScreen() {
    JobDetailScreen()
}
