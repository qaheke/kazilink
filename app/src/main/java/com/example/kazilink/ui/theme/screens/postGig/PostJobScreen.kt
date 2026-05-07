package com.example.kazilink.ui.theme.screens.postGig

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.models.Job
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.example.kazilink.utils.CloudinaryHelper
import android.net.Uri
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostJobScreen(
    navController: NavController = rememberNavController()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Cash after gig") }
    var gigDate by remember { mutableLongStateOf(0L) }
    var gigDateText by remember { mutableStateOf("Select Date") }
    var category by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    // val storage = FirebaseStorage.getInstance("gs://kazilink-b216c.firebasestorage.app")

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    // Premium Palette - Using theme constants
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentPrimary = MaterialTheme.colorScheme.primary // GoldYellow
    val accentSecondary = MaterialTheme.colorScheme.secondary // ElectricRed
    val textWhite = MaterialTheme.colorScheme.onBackground

    val mainGradient = Brush.verticalGradient(
        colors = listOf(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f), darkBg)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "POST A GIG", 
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
                .imePadding() // Added to handle keyboard overlap
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ignite your project. Find the best.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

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
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("ADD GIG HEADER IMAGE", color = accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
                        // Title
                        PostTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = "Job Title",
                            icon = Icons.Default.RocketLaunch,
                            accentColor = accentPrimary
                        )

                        // Category
                        PostTextField(
                            value = category,
                            onValueChange = { category = it },
                            label = "Category (e.g. Design, Tech)",
                            icon = Icons.Default.Category,
                            accentColor = accentSecondary
                        )

                        // Description
                        PostTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = "Description",
                            icon = Icons.Default.Description,
                            accentColor = accentSecondary,
                            singleLine = false,
                            minLines = 4
                        )

                        // Budget
                        PostTextField(
                            value = budget,
                            onValueChange = { budget = it },
                            label = "Budget (KES)",
                            icon = Icons.Default.Payments,
                            accentColor = accentPrimary,
                            keyboardType = KeyboardType.Number
                        )

                        // Location
                        PostTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = "Location (e.g. Nairobi)",
                            icon = Icons.Default.LocationOn,
                            accentColor = accentSecondary
                        )

                        // Date of Gig
                        Column {
                            Text(
                                "Date of Gig",
                                color = textWhite.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                            )
                            
                            val calendar = java.util.Calendar.getInstance()
                            val datePickerDialog = DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val selectedCalendar = java.util.Calendar.getInstance()
                                    selectedCalendar.set(year, month, dayOfMonth)
                                    gigDate = selectedCalendar.timeInMillis
                                    gigDateText = "$dayOfMonth/${month + 1}/$year"
                                },
                                calendar.get(java.util.Calendar.YEAR),
                                calendar.get(java.util.Calendar.MONTH),
                                calendar.get(java.util.Calendar.DAY_OF_MONTH)
                            )

                            OutlinedCard(
                                onClick = { datePickerDialog.show() },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (gigDate != 0L) accentPrimary else MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = accentPrimary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = gigDateText,
                                        color = if (gigDate != 0L) textWhite else Color.Gray,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        // Payment Method
                        Column {
                            Text(
                                "Payment Method",
                                color = textWhite.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PaymentOption(
                                    label = "Cash after gig",
                                    selected = paymentMethod == "Cash after gig",
                                    icon = Icons.Default.Payments,
                                    modifier = Modifier.weight(1f),
                                    accentColor = accentPrimary
                                ) { paymentMethod = "Cash after gig" }
                                PaymentOption(
                                    label = "Via M-Pesa",
                                    selected = paymentMethod == "Via M-Pesa",
                                    icon = Icons.Default.PhoneAndroid,
                                    modifier = Modifier.weight(1f),
                                    accentColor = accentSecondary
                                ) { paymentMethod = "Via M-Pesa" }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Post Button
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
                                        val userId = auth.currentUser?.uid ?: "anonymous"
                                        val jobId = database.getReference("jobs").push().key ?: ""

                                        fun uploadJob(imageUrl: String = "") {
                                            database.getReference("users").child(userId).get()
                                                .addOnSuccessListener { snapshot ->
                                                    val firstName = snapshot.child("firstName").getValue(String::class.java) ?: "Anonymous"
                                                    val secondName = snapshot.child("secondName").getValue(String::class.java) ?: ""
                                                    val fullName = "$firstName $secondName".trim()

                                                    val newJob = Job(
                                                        id = jobId,
                                                        title = title,
                                                        description = description,
                                                        budget = budget,
                                                        location = location,
                                                        category = category,
                                                        postedBy = fullName,
                                                        contact = userId,
                                                        imageUrl = imageUrl,
                                                        paymentMethod = paymentMethod,
                                                        gigDate = gigDate
                                                    )

                                                    database.getReference("jobs").child(jobId).setValue(newJob)
                                                        .addOnSuccessListener {
                                                            isLoading = false
                                                            Toast.makeText(context, "Gig Launched successfully", Toast.LENGTH_SHORT).show()
                                                            navController.popBackStack()
                                                        }
                                                        .addOnFailureListener { e ->
                                                            isLoading = false
                                                            Toast.makeText(context, "Transmission Failed: ${e.message}", Toast.LENGTH_LONG).show()
                                                        }
                                                }
                                        }

                                        if (imageUri != null) {
                                            CloudinaryHelper.uploadImage(
                                                context = context,
                                                imageUri = imageUri!!,
                                                folder = "job_images",
                                                onSuccess = { imageUrl ->
                                                    uploadJob(imageUrl)
                                                },
                                                onError = { error ->
                                                    isLoading = false
                                                    Toast.makeText(context, "Upload Failed: $error", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        } else {
                                            uploadJob()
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
                                        "LAUNCH GIG",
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

@Composable
fun PaymentOption(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor.copy(alpha = 0.15f) else Color.Transparent,
        border = BorderStroke(
            1.dp,
            if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) accentColor else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                label,
                color = if (selected) accentColor else Color.Gray,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun PostTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = accentColor) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = accentColor,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = accentColor,
            focusedLabelColor = accentColor,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Preview
@Composable
fun PreviewPostJobScreen() {
    PostJobScreen()
}
