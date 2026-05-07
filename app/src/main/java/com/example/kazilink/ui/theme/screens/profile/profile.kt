package com.example.kazilink.ui.theme.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.navigation.ROUTE_LOGIN
import com.example.kazilink.navigation.ROUTE_EDIT_PROFILE
import com.example.kazilink.navigation.ROUTE_CHAT
import com.example.kazilink.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn

@Composable
fun ProfileScreen(
    navController: NavController,
    userId: String? = null,
    phone: String = "+254 712 345678",
    bio: String = "Connect with me for professional gigs.",
    skills: List<String> = listOf("Kotlin", "Android", "Firebase", "UI/UX")
) {
    val isPreview = LocalInspectionMode.current
    val auth = if (isPreview) null else FirebaseAuth.getInstance()
    val database = if (isPreview) null else FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    
    val targetUserId = userId ?: auth?.currentUser?.uid
    val isOwnProfile = targetUserId == auth?.currentUser?.uid

    var fullName by remember { mutableStateOf(if (isPreview) "John Doe" else "User Profile") }
    var userBio by remember { mutableStateOf(bio) }
    var userPhone by remember { mutableStateOf(phone) }
    var userLocation by remember { mutableStateOf("Nairobi, Kenya") }
    var userEmail by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }

    // Premium Palette - Using Centralized Theme
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val textWhite = MaterialTheme.colorScheme.onBackground
    val accentPrimary = MaterialTheme.colorScheme.primary
    val accentSecondary = MaterialTheme.colorScheme.secondary
    val accentTertiary = MaterialTheme.colorScheme.tertiary

    LaunchedEffect(targetUserId) {
        if (!isPreview && targetUserId != null && database != null) {
            database.getReference("users").child(targetUserId)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val first = snapshot.child("firstName").getValue(String::class.java) ?: ""
                        val second = snapshot.child("secondName").getValue(String::class.java) ?: ""
                        val b = snapshot.child("bio").getValue(String::class.java) ?: ""
                        val p = snapshot.child("phone").getValue(String::class.java) ?: ""
                        val l = snapshot.child("location").getValue(String::class.java) ?: ""
                        val e = snapshot.child("email").getValue(String::class.java) ?: ""
                        val img = snapshot.child("profileImageUrl").getValue(String::class.java) ?: ""
                        
                        if (first.isNotEmpty() || second.isNotEmpty()) {
                            fullName = "$first $second"
                        }
                        if (b.isNotEmpty()) userBio = b
                        if (p.isNotEmpty()) userPhone = p
                        if (l.isNotEmpty()) userLocation = l
                        if (e.isNotEmpty()) userEmail = e
                        profileImageUrl = img
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    val headerGradient = Brush.verticalGradient(
        colors = listOf(accentTertiary.copy(alpha = 0.2f), darkBg)
    )

    val vibrantGradient = Brush.linearGradient(
        colors = listOf(accentPrimary, accentSecondary, accentTertiary)
    )

    Scaffold(
        containerColor = darkBg
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 🔵 TOP SECTION (Header)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textWhite)
                        }
                        if (isOwnProfile) {
                            IconButton(onClick = { navController.navigate(ROUTE_EDIT_PROFILE) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = accentPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Profile Image with Glow
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .border(3.dp, vibrantGradient, CircleShape)
                            .shadow(20.dp, CircleShape, spotColor = accentPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        val imagePainter = if (profileImageUrl.isNotEmpty()) {
                            rememberAsyncImagePainter(profileImageUrl)
                        } else {
                            rememberVectorPainter(image = Icons.Default.AccountCircle)
                        }

                        Image(
                            painter = imagePainter,
                            contentDescription = "Profile Image",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = fullName.uppercase(),
                        color = textWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = userEmail.ifEmpty { "IDENTITY UNKNOWN" },
                        color = accentPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Brush.horizontalGradient(listOf(accentSecondary.copy(0.3f), Color.Transparent)), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("MISSION BRIEF (BIO)", color = accentSecondary, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(userBio, color = textWhite, lineHeight = 22.sp)
                    }
                }

                // Skills / Details
                Card(
                    modifier = Modifier.fillMaxWidth().border(1.dp, Brush.horizontalGradient(listOf(Color.Transparent, accentPrimary.copy(0.3f))), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("COMMUNICATIONS", color = accentPrimary, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = accentPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(userPhone, color = textWhite, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = accentPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(userLocation, color = textWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ✉️ MESSAGE BUTTONS (Only for other users)
                if (!isOwnProfile && targetUserId != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // WhatsApp Button
                        Button(
                            onClick = {
                                if (userPhone.isNotEmpty()) {
                                    val intent = Intent(Intent.ACTION_VIEW)
                                    val url = "https://api.whatsapp.com/send?phone=$userPhone"
                                    intent.data = Uri.parse(url)
                                    navController.context.startActivity(intent)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("WHATSAPP", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }

                        // In-app Message Button
                        Button(
                            onClick = { navController.navigate("$ROUTE_CHAT/$targetUserId") },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(accentPrimary, accentSecondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SECURE", color = Color.Black, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Logout Button
                if (isOwnProfile) {
                    Button(
                        onClick = {
                            auth?.signOut()
                            navController.navigate(ROUTE_LOGIN) {
                                popUpTo(0)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(12.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(accentTertiary, accentSecondary, accentPrimary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("TERMINATE SESSION", color = Color.White, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewProfileScreen() {
    ProfileScreen(navController = rememberNavController())
}
