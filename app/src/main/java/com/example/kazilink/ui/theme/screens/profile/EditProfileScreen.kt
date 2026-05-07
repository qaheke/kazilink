package com.example.kazilink.ui.theme.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage
import com.example.kazilink.utils.CloudinaryHelper
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    // val storage = FirebaseStorage.getInstance("gs://kazilink-b216c.firebasestorage.app")
    val currentUser = auth.currentUser

    var firstName by remember { mutableStateOf("") }
    var secondName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Premium Multi-Color Palette
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentPrimary = MaterialTheme.colorScheme.primary
    val accentSecondary = MaterialTheme.colorScheme.secondary
    val accentTertiary = MaterialTheme.colorScheme.tertiary

    val vibrantGradient = Brush.linearGradient(
        colors = listOf(accentPrimary, accentSecondary, accentTertiary)
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            database.getReference("users").child(currentUser.uid)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        firstName = snapshot.child("firstName").getValue(String::class.java) ?: ""
                        secondName = snapshot.child("secondName").getValue(String::class.java) ?: ""
                        phone = snapshot.child("phone").getValue(String::class.java) ?: ""
                        location = snapshot.child("location").getValue(String::class.java) ?: ""
                        bio = snapshot.child("bio").getValue(String::class.java) ?: ""
                        profileImageUrl = snapshot.child("profileImageUrl").getValue(String::class.java) ?: ""
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    val mainGradient = Brush.verticalGradient(
        colors = listOf(accentTertiary.copy(alpha = 0.2f), darkBg)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("EDIT PROFILE", fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.onBackground) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = accentPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(mainGradient).padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Image Picker with Glow
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .border(3.dp, vibrantGradient, CircleShape)
                        .background(cardBg)
                        .clickable { launcher.launch("image/*") }
                        .shadow(20.dp, CircleShape, spotColor = accentPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    val painter = if (imageUri != null) {
                        rememberAsyncImagePainter(imageUri)
                    } else if (profileImageUrl.isNotEmpty()) {
                        rememberAsyncImagePainter(profileImageUrl)
                    } else {
                        null
                    }

                    if (painter != null) {
                        Image(
                            painter = painter,
                            contentDescription = "Profile Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(70.dp),
                            tint = Color.Gray
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Change Photo",
                            tint = accentPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Form Container
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Brush.horizontalGradient(listOf(accentSecondary.copy(0.3f), Color.Transparent, accentPrimary.copy(0.3f))), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        
                        EditProfileTextField(value = firstName, onValueChange = { firstName = it }, label = "First Name", accentColor = accentPrimary)
                        EditProfileTextField(value = secondName, onValueChange = { secondName = it }, label = "Second Name", accentColor = accentPrimary)
                        
                        // Phone Number with Kenya Prefix logic
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { 
                                if (it.startsWith("+254")) {
                                    phone = it 
                                } else if (it.isEmpty()) {
                                    phone = "+254"
                                } else if (!it.startsWith("+")) {
                                    phone = "+254$it"
                                }
                            },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = accentPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                cursorColor = accentPrimary,
                                focusedLabelColor = accentPrimary
                            )
                        )

                        EditProfileTextField(value = location, onValueChange = { location = it }, label = "Location", accentColor = accentPrimary)
                        EditProfileTextField(value = bio, onValueChange = { bio = it }, label = "Bio", accentColor = accentSecondary, singleLine = false, minLines = 3)

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isLoading) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = accentPrimary)
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (currentUser != null) {
                                        isLoading = true
                                        
                                        fun saveUserData(finalImageUrl: String) {
                                            val updates = mapOf(
                                                "firstName" to firstName,
                                                "secondName" to secondName,
                                                "phone" to phone,
                                                "location" to location,
                                                "bio" to bio,
                                                "profileImageUrl" to finalImageUrl
                                            )
                                            
                                            database.getReference("users").child(currentUser.uid)
                                                .updateChildren(updates)
                                                .addOnSuccessListener {
                                                    isLoading = false
                                                    Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                                                    navController.popBackStack()
                                                }
                                                .addOnFailureListener { e ->
                                                    isLoading = false
                                                    Toast.makeText(context, "Update Failed: ${e.message}", Toast.LENGTH_LONG).show()
                                                }
                                        }

                                        if (imageUri != null) {
                                            CloudinaryHelper.uploadImage(
                                                context = context,
                                                imageUri = imageUri!!,
                                                folder = "profile_images",
                                                onSuccess = { imageUrl ->
                                                    saveUserData(imageUrl)
                                                },
                                                onError = { error ->
                                                    isLoading = false
                                                    Toast.makeText(context, "Upload Failed: $error", Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        } else {
                                            saveUserData(profileImageUrl)
                                        }
                                    } else {
                                        Toast.makeText(context, "Unauthorized: Please log in again", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues()
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(accentSecondary, accentTertiary, accentPrimary))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("SAVE PROFILE", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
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
fun EditProfileTextField(value: String, onValueChange: (String) -> Unit, label: String, accentColor: Color, singleLine: Boolean = true, minLines: Int = 1) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        minLines = minLines,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedBorderColor = accentColor,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            cursorColor = accentColor,
            focusedLabelColor = accentColor,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    )
}
