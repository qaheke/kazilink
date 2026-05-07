package com.example.kazilink.ui.theme.screens.postGig

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.models.Job
import com.example.kazilink.utils.CloudinaryHelper
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateJobScreen(
    navController: NavController,
    jobId: String
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isFetching by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    // val storage = FirebaseStorage.getInstance("gs://kazilink-b216c.firebasestorage.app")

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(jobId) {
        database.getReference("jobs").child(jobId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(Job::class.java)?.let { job ->
                    title = job.title
                    description = job.description
                    budget = job.budget
                    location = job.location
                    category = job.category
                    existingImageUrl = job.imageUrl
                }
                isFetching = false
            }
            override fun onCancelled(error: DatabaseError) {
                isFetching = false
                Toast.makeText(context, "Failed to load gig", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Premium Palette
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentPrimary = MaterialTheme.colorScheme.primary
    val accentSecondary = MaterialTheme.colorScheme.secondary
    val textWhite = MaterialTheme.colorScheme.onBackground

    val mainGradient = Brush.verticalGradient(
        colors = listOf(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), darkBg)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "UPDATE GIG", 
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
                .imePadding()
        ) {
            if (isFetching) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = accentPrimary)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Image Picker
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(cardBg)
                            .border(1.dp, Brush.horizontalGradient(listOf(accentPrimary, accentSecondary)), RoundedCornerShape(24.dp))
                            .clickable { launcher.launch("image/*") }
                            .padding(bottom = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(imageUri),
                                contentDescription = "Gig Header",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else if (existingImageUrl.isNotEmpty()) {
                            Image(
                                painter = rememberAsyncImagePainter(existingImageUrl),
                                contentDescription = "Gig Header",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("UPDATE GIG HEADER IMAGE", color = accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, shape = RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            PostTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = "Job Title",
                                icon = Icons.Default.RocketLaunch,
                                accentColor = accentPrimary
                            )

                            PostTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = "Category",
                                icon = Icons.Default.Category,
                                accentColor = accentSecondary
                            )

                            PostTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = "Description",
                                icon = Icons.Default.Description,
                                accentColor = accentSecondary,
                                singleLine = false,
                                minLines = 4
                            )

                            PostTextField(
                                value = budget,
                                onValueChange = { budget = it },
                                label = "Budget (KES)",
                                icon = Icons.Default.Payments,
                                accentColor = accentPrimary,
                                keyboardType = KeyboardType.Number
                            )

                            PostTextField(
                                value = location,
                                onValueChange = { location = it },
                                label = "Location",
                                icon = Icons.Default.LocationOn,
                                accentColor = accentSecondary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (isLoading) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = accentPrimary)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (title.isBlank() || description.isBlank() || budget.isBlank()) {
                                            Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                                        } else {
                                            isLoading = true
                                            
                                            fun updateJobData(imageUrl: String) {
                                                val updates = mapOf(
                                                    "title" to title,
                                                    "description" to description,
                                                    "budget" to budget,
                                                    "location" to location,
                                                    "category" to category,
                                                    "imageUrl" to imageUrl
                                                )
                                                
                                                database.getReference("jobs").child(jobId).updateChildren(updates)
                                                    .addOnSuccessListener {
                                                        isLoading = false
                                                        Toast.makeText(context, "Gig updated successfully", Toast.LENGTH_SHORT).show()
                                                        navController.popBackStack()
                                                    }
                                                    .addOnFailureListener { e ->
                                                        isLoading = false
                                                        Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                                                    }
                                            }

                                            if (imageUri != null) {
                                                CloudinaryHelper.uploadImage(
                                                    context = context,
                                                    imageUri = imageUri!!,
                                                    folder = "job_images",
                                                    onSuccess = { imageUrl ->
                                                        updateJobData(imageUrl)
                                                    },
                                                    onError = { error ->
                                                        isLoading = false
                                                        Toast.makeText(context, "Upload Failed: $error", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            } else {
                                                updateJobData(existingImageUrl)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(listOf(accentSecondary, accentPrimary))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "UPDATE GIG",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            letterSpacing = 1.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
