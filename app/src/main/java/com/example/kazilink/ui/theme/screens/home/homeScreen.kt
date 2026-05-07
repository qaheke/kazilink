package com.example.kazilink.ui.theme.screens.home

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.models.Job
import com.example.kazilink.navigation.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
    val currentUser = auth.currentUser
    var userName by remember { mutableStateOf("") }
    var profileImageUrl by remember { mutableStateOf("") }

    // Premium Palette - Using Theme colors
    val darkBg = MaterialTheme.colorScheme.background
    val cardBg = MaterialTheme.colorScheme.surface
    val accentYellow = MaterialTheme.colorScheme.primary
    val accentRed = MaterialTheme.colorScheme.secondary
    val accentMaroon = MaterialTheme.colorScheme.tertiary
    val textWhite = MaterialTheme.colorScheme.onBackground

    val mainGradient = Brush.verticalGradient(
        listOf(accentMaroon, darkBg) // Maroon Fade to Black
    )

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            database.getReference("users").child(currentUser.uid)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val name = snapshot.child("firstName").getValue(String::class.java)
                        val img = snapshot.child("profileImageUrl").getValue(String::class.java) ?: ""
                        if (!name.isNullOrEmpty()) {
                            userName = name
                        }
                        profileImageUrl = img
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    val greetingText = if (userName.isNotEmpty()) {
        "Hi ${userName.split(" ").firstOrNull()} 👋"
    } else {
        "Welcome to KaziLink 👋"
    }

    var jobList by remember { mutableStateOf<List<Job>>(emptyList()) }

    val myJobs = jobList.filter { it.contact == currentUser?.uid }
    val otherJobs = jobList.filter { it.contact != currentUser?.uid }

    LaunchedEffect(Unit) {
        database.getReference("jobs").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Job>()
                for (jobSnapshot in snapshot.children) {
                    val job = jobSnapshot.getValue(Job::class.java)
                    if (job != null) list.add(job)
                }
                jobList = list
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController) },
        containerColor = darkBg
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(darkBg)
        ) {

            // 🔵 HEADER SECTION
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(mainGradient)
                        .padding(24.dp)
                ) {

                    Column {
                        // Top Row (Profile + Bell)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val imagePainter = if (profileImageUrl.isNotEmpty()) {
                                    rememberAsyncImagePainter(profileImageUrl)
                                } else {
                                    androidx.compose.ui.graphics.vector.rememberVectorPainter(image = Icons.Default.Person)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, accentYellow, CircleShape)
                                        .clickable { navController.navigate(ROUTE_PROFILE) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = imagePainter,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = greetingText,
                                        style = androidx.compose.ui.text.TextStyle(
                                            brush = Brush.horizontalGradient(listOf(accentYellow, accentRed))
                                        ),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 22.sp
                                    )

                                    Text(
                                        text = "BRIDGE TO OPPORTUNITY",
                                        color = accentRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                }
                            }

                            Box {
                                var hasNotifications by remember { mutableStateOf(false) }
                                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                                
                                DisposableEffect(currentUserId) {
                                    if (currentUserId == null) return@DisposableEffect onDispose {}
                                    
                                    val ref = database.getReference("notifications").child(currentUserId)
                                    val listener = object : ValueEventListener {
                                        override fun onDataChange(snapshot: DataSnapshot) {
                                            hasNotifications = snapshot.exists() && snapshot.childrenCount > 0
                                        }
                                        override fun onCancelled(error: DatabaseError) {}
                                    }
                                    ref.addValueEventListener(listener)
                                    onDispose { ref.removeEventListener(listener) }
                                }

                                IconButton(onClick = {
                                    navController.navigate(ROUTE_NOTIFICATIONS)
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "Notifications",
                                        tint = textWhite,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                // Notification Badge
                                if (hasNotifications) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(accentRed)
                                            .align(Alignment.TopEnd)
                                            .border(1.dp, darkBg, CircleShape)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // 🔍 Search Bar
                        OutlinedTextField(
                            value = "",
                            onValueChange = { },
                            readOnly = true,
                            enabled = true,
                            placeholder = { Text("Search gigs...", color = Color.Gray) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = accentYellow)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(16.dp))
                                .clickable { navController.navigate(ROUTE_SEARCH) },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = textWhite,
                                unfocusedTextColor = textWhite,
                                focusedContainerColor = cardBg,
                                unfocusedContainerColor = cardBg,
                                focusedBorderColor = accentYellow,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                disabledContainerColor = cardBg
                            )
                        )
                    }
                }
            }

            // ⚡ QUICK ACTIONS
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "EXPLORE",
                        color = textWhite.copy(0.6f),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionCard("Post Gig", Icons.Default.Add, accentRed, Modifier.weight(1f)) {
                            navController.navigate(ROUTE_ADD_POST)
                        }
                        ActionCard("My Jobs", Icons.Default.ListAlt, accentMaroon, Modifier.weight(1f)) {
                            navController.navigate("$ROUTE_SEARCH?onlyMine=true")
                        }
                        ActionCard("Find Jobs", Icons.Default.Work, accentYellow, Modifier.weight(1f)) {
                            navController.navigate(ROUTE_SEARCH)
                        }
                    }
                }
            }

            // 💼 MY JOBS SECTION
            if (myJobs.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(top = 32.dp)) {
                        Text(
                            text = "MY JOBS",
                            color = textWhite.copy(0.6f),
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(start = 24.dp)
                        )

                        LazyRow(
                            modifier = Modifier
                                .padding(vertical = 16.dp)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(myJobs) { job ->
                                MyJobSmallCard(job, navController, cardBg, textWhite, accentYellow) {
                                    navController.navigate("$ROUTE_JOB_DETAIL/${job.id}")
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(top = 32.dp)) {
                    Text(
                        text = "CATEGORIES",
                        color = textWhite.copy(0.6f),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(start = 24.dp)
                    )

                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        val categories = listOf(
                            "Tech" to accentYellow,
                            "Design" to accentRed,
                            "Plumbing" to accentMaroon,
                            "Tutoring" to Color.White,
                            "Cleaning" to accentYellow,
                            "Carpentry" to accentRed
                        )
                        categories.forEach { (category, color) ->
                            CategoryChip(category, color) {
                                navController.navigate("$ROUTE_SEARCH?category=$category")
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LATEST OPPORTUNITIES",
                        color = textWhite.copy(0.6f),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp
                    )
                    
                    TextButton(onClick = { navController.navigate(ROUTE_SEARCH) }) {
                        Text(
                            "View All",
                            color = accentYellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (otherJobs.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = Color.Gray.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No new opportunities at the moment",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Check back later or try a different category",
                            color = Color.Gray.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                val chunkedJobs = otherJobs.chunked(2)
                items(chunkedJobs) { rowJobs ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowJobs.forEach { job ->
                            Box(modifier = Modifier.weight(1f)) {
                                CompactJobCard(job, navController, cardBg, textWhite, accentYellow) {
                                    navController.navigate("$ROUTE_JOB_DETAIL/${job.id}")
                                }
                            }
                        }
                        if (rowJobs.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Bottom Spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MyJobSmallCard(job: Job, navController: NavController, cardBg: Color, textWhite: Color, accentYellow: Color, onClick: () -> Unit) {
    val context = LocalContext.current
    val isOutdated = job.gigDate != 0L && job.gigDate < System.currentTimeMillis() && job.status == "OPEN"
    val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
    val dateStr = if (job.gigDate != 0L) sdf.format(Date(job.gigDate)) else ""

    Card(
        modifier = Modifier
            .width(220.dp)
            .height(160.dp)
            .clickable { onClick() }
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isOutdated) Color.DarkGray else cardBg),
        border = BorderStroke(1.dp, if (isOutdated) Color.Gray else accentYellow.copy(0.3f))
    ) {
        Box {
            Column {
                Box {
                    if (job.imageUrl.isNotEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(job.imageUrl),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentScale = ContentScale.Crop,
                            alpha = if (isOutdated) 0.5f else 1.0f
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .background(accentYellow.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Work, contentDescription = null, tint = accentYellow.copy(alpha = 0.3f))
                        }
                    }
                    
                    if (dateStr.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.padding(8.dp).align(Alignment.TopStart),
                            color = if (isOutdated) Color.Black.copy(0.6f) else accentYellow.copy(0.9f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                dateStr,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = if (isOutdated) Color.LightGray else Color.Black,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            job.title,
                            color = if (isOutdated) Color.Gray else textWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        if (isOutdated) {
                            Text("OUTDATED", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        } else if (job.status == "CLOSED") {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Filled",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(job.location, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                        }
                        Text(
                            text = job.budget,
                            color = if (isOutdated) Color.Gray else accentYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            // Edit/Delete Icons
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color.Black.copy(0.5f), CircleShape)
            ) {
                IconButton(
                    onClick = { navController.navigate("$ROUTE_UPDATE_POST/${job.id}") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                IconButton(
                    onClick = {
                        val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
                        db.getReference("jobs").child(job.id).removeValue().addOnSuccessListener {
                            Toast.makeText(context, "Gig deleted", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun ActionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() }
            .shadow(12.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun CategoryChip(text: String, accentColor: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A1A1A),
        border = BorderStroke(1.dp, accentColor.copy(0.3f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun JobCard(job: Job, navController: NavController, cardBg: Color, textWhite: Color, accentYellow: Color, accentRed: Color, accentMaroon: Color, accentRedAlt: Color, onClick: () -> Unit) {
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val isMyJob = job.contact == currentUserId

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .clickable { onClick() }
            .shadow(16.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(accentYellow, accentRed)))
    ) {
        Box {
            Column {
                if (job.imageUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(job.imageUrl),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(accentRedAlt))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(job.title, color = textWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        if (job.status == "CLOSED") {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "ACCEPTED",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = Color(0xFF4CAF50),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(job.location, color = Color.Gray, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = job.budget,
                            color = accentYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )

                        if (job.status != "CLOSED") {
                            Button(
                                onClick = onClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                contentPadding = PaddingValues()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(accentMaroon, accentRed, accentYellow)))
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("APPLY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                                }
                            }
                        } else {
                            Text(
                                "FULFILLED",
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            if (isMyJob) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(0.5f), RoundedCornerShape(8.dp))
                ) {
                    IconButton(onClick = { navController.navigate("$ROUTE_UPDATE_POST/${job.id}") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                    }
                    IconButton(onClick = {
                        val db = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/")
                        db.getReference("jobs").child(job.id).removeValue().addOnSuccessListener {
                            Toast.makeText(context, "Gig deleted successfully", Toast.LENGTH_SHORT).show()
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun CompactJobCard(job: Job, navController: NavController, cardBg: Color, textWhite: Color, accentYellow: Color, onClick: () -> Unit) {
    val isOutdated = job.gigDate != 0L && job.gigDate < System.currentTimeMillis() && job.status == "OPEN"
    val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
    val dateStr = if (job.gigDate != 0L) sdf.format(Date(job.gigDate)) else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isOutdated) Color.DarkGray else cardBg),
        border = BorderStroke(1.dp, if (isOutdated) Color.Gray else accentYellow.copy(0.3f))
    ) {
        Column {
            Box {
                if (job.imageUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(job.imageUrl),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentScale = ContentScale.Crop,
                        alpha = if (isOutdated) 0.5f else 1.0f
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(accentYellow.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Work, contentDescription = null, tint = accentYellow.copy(alpha = 0.3f))
                    }
                }

                if (dateStr.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.padding(8.dp).align(Alignment.TopStart),
                        color = if (isOutdated) Color.Black.copy(0.6f) else accentYellow.copy(0.9f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            dateStr,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = if (isOutdated) Color.LightGray else Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        job.title,
                        color = if (isOutdated) Color.Gray else textWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (isOutdated) {
                        Text("OUTDATED", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(job.location, color = Color.Gray, fontSize = 11.sp, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = job.budget,
                    color = if (isOutdated) Color.Gray else accentYellow,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// Bottom NavBar Implementation
@Composable
fun BottomNavBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        val accentYellow = MaterialTheme.colorScheme.primary
        val accentRed = MaterialTheme.colorScheme.secondary

        NavigationBarItem(
            selected = currentRoute == ROUTE_HOME,
            onClick = {
                if (currentRoute != ROUTE_HOME) {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_HOME) { inclusive = true }
                    }
                }
            },
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = accentYellow,
                selectedTextColor = accentYellow,
                indicatorColor = accentYellow.copy(0.1f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentRoute == ROUTE_SEARCH,
            onClick = {
                if (currentRoute != ROUTE_SEARCH) {
                    navController.navigate(ROUTE_SEARCH)
                }
            },
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = accentYellow,
                selectedTextColor = accentYellow,
                indicatorColor = accentYellow.copy(0.1f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentRoute == ROUTE_ADD_POST,
            onClick = {
                if (currentRoute != ROUTE_ADD_POST) {
                    navController.navigate(ROUTE_ADD_POST)
                }
            },
            icon = { Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(32.dp)) },
            label = { Text("Post") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = accentYellow,
                selectedTextColor = accentYellow,
                unselectedIconColor = Color.White,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = currentRoute == ROUTE_MESSAGES,
            onClick = {
                if (currentRoute != ROUTE_MESSAGES) {
                    navController.navigate(ROUTE_MESSAGES)
                }
            },
            icon = { Icon(Icons.Default.Email, contentDescription = null) },
            label = { Text("Messages") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = accentYellow,
                selectedTextColor = accentYellow,
                indicatorColor = accentYellow.copy(0.1f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentRoute == ROUTE_PROFILE,
            onClick = {
                if (currentRoute != ROUTE_PROFILE) {
                    navController.navigate(ROUTE_PROFILE)
                }
            },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = accentYellow,
                selectedTextColor = accentYellow,
                indicatorColor = accentYellow.copy(0.1f),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() {
    HomeScreen(navController = rememberNavController())
}
