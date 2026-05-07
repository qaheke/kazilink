package com.example.kazilink.ui.theme.screens.search



import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.rememberAsyncImagePainter
import com.example.kazilink.models.Job
import com.example.kazilink.ui.theme.screens.home.BottomNavBar
import com.example.kazilink.navigation.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@Composable
fun SearchScreen(
    navController: NavController,
    initialCategory: String = "",
    onlyMine: Boolean = false,
    jobs: List<Job> = emptyList(),   // ✅ injected for preview
    useFirebase: Boolean = true      // ✅ toggle Firebase
) {
    val auth = FirebaseAuth.getInstance()
    val currentUserId = auth.currentUser?.uid

    var searchQuery by remember { mutableStateOf(initialCategory) }
    var allJobs by remember { mutableStateOf(jobs) }

    val filteredJobs = allJobs.filter { job ->
        val matchesSearch = searchQuery.isBlank() ||
                job.title.contains(searchQuery, true) ||
                job.category.contains(searchQuery, true) ||
                job.location.contains(searchQuery, true)

        val matchesScope = if (onlyMine) {
            job.contact == currentUserId
        } else {
            job.contact != currentUserId // "Find Jobs" shows others' gigs
        }

        matchesSearch && matchesScope
    }

    // ✅ Firebase only in real app
    if (useFirebase) {
        DisposableEffect(Unit) {
            val ref = FirebaseDatabase.getInstance("https://kazilink-b216c-default-rtdb.firebaseio.com/").getReference("jobs")

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Job>()
                    for (child in snapshot.children) {
                        val job = child.getValue(Job::class.java)
                        if (job != null) {
                            val jobWithId = job.copy(id = child.key ?: "")
                            list.add(jobWithId)
                        }
                    }
                    allJobs = list
                }

                override fun onCancelled(error: DatabaseError) {}
            }

            ref.addValueEventListener(listener)

            onDispose {
                ref.removeEventListener(listener)
            }
        }
    }

    Scaffold(
        bottomBar = { BottomNavBar(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {

            // 🔷 Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (onlyMine) "My Gigs" else "Find Jobs",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search...", color = Color.Gray) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Gray
                    )
                )
            }

            // 🔷 List
            if (filteredJobs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No jobs found", color = Color.Gray)
                }
            } else {
                LazyColumn {
                    items(filteredJobs) { job ->
                        JobItem(job) {
                            navController.navigate("$ROUTE_JOB_DETAIL/${job.id}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobItem(job: Job, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() }
            .shadow(12.dp, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Column {
            if (job.imageUrl.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(job.imageUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = null,
                        tint = colorScheme.primary.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(job.title, color = colorScheme.onSurface, fontWeight = FontWeight.Black, fontSize = 18.sp, modifier = Modifier.weight(1f))
                    if (job.status == "CLOSED") {
                        Surface(
                            color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "CLOSED",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = Color(0xFF4CAF50),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(job.category, color = colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(" • ", color = Color.Gray)
                    Text(job.location, color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    job.budget,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.horizontalGradient(listOf(colorScheme.primary, colorScheme.secondary))
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchScreenPreview() {

    val fakeJobs = listOf(
        Job("1", "Android Developer", "Build apps", "50k", "Nairobi", "Tech"),
        Job("2", "UI/UX Designer", "Design interfaces", "40k", "Mombasa", "Design"),
        Job("3", "Backend Engineer", "Server logic", "60k", "Kisumu", "Tech")
    )

    SearchScreen(
        navController = rememberNavController(),
        initialCategory = "",
        jobs = fakeJobs,
        useFirebase = false   // 🚨 disables Firebase in preview
    )
}