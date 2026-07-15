package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.data.remote.GenerateContentRequest
import com.example.data.remote.Content
import com.example.data.remote.Part
import com.example.data.remote.Tool
import com.example.data.remote.GoogleMaps
import com.example.ui.viewmodel.VideoMatchViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import android.util.Log

// Color Palette for VideoMatch - Clean Minimalism Theme
val DarkSlate = Color(0xFFFDF7FF)       // Light Lilac-White Background
val CardSlate = Color(0xFFFFFFFF)       // Clean White Card Background
val MintAccent = Color(0xFF6750A4)      // Brand Primary Purple Accent
val IndigoAccent = Color(0xFFEADDFF)    // Brand Light Lavender Accent
val WarmText = Color(0xFF1D1B20)        // Deep Charcoal/Black Primary Text
val GrayText = Color(0xFF49454F)        // Muted Slate/Grey Secondary Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(viewModel: VideoMatchViewModel) {
    var currentTab by remember { mutableStateOf("dashboard") }
    val userProfile by viewModel.userProfile.collectAsState()
    val isFirebaseEnabled by viewModel.isFirebaseEnabled.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadCount = notifications.count { !it.isRead }
    var showNotificationsMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7),
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab == "dashboard",
                    onClick = { currentTab = "dashboard" },
                    icon = { Icon(if (currentTab == "dashboard") Icons.Filled.VideoCameraFront else Icons.Outlined.VideoCameraFront, contentDescription = "Briefs") },
                    label = { Text("Briefs", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D192B),
                        selectedTextColor = Color(0xFF1D192B),
                        indicatorColor = Color(0xFFE8DEF8),
                        unselectedIconColor = GrayText,
                        unselectedTextColor = GrayText
                    )
                )
                NavigationBarItem(
                    selected = currentTab == "directory",
                    onClick = { currentTab = "directory" },
                    icon = { Icon(if (currentTab == "directory") Icons.Filled.Search else Icons.Outlined.Search, contentDescription = "Creators") },
                    label = { Text("Find", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D192B),
                        selectedTextColor = Color(0xFF1D192B),
                        indicatorColor = Color(0xFFE8DEF8),
                        unselectedIconColor = GrayText,
                        unselectedTextColor = GrayText
                    )
                )
                NavigationBarItem(
                    selected = currentTab == "chatbot",
                    onClick = { currentTab = "chatbot" },
                    icon = { Icon(if (currentTab == "chatbot") Icons.Filled.Chat else Icons.Outlined.Chat, contentDescription = "AI Assistant") },
                    label = { Text("AI Consult", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D192B),
                        selectedTextColor = Color(0xFF1D192B),
                        indicatorColor = Color(0xFFE8DEF8),
                        unselectedIconColor = GrayText,
                        unselectedTextColor = GrayText
                    )
                )
                NavigationBarItem(
                    selected = currentTab == "collaborate",
                    onClick = { currentTab = "collaborate" },
                    icon = { Icon(if (currentTab == "collaborate") Icons.Filled.Handshake else Icons.Outlined.Handshake, contentDescription = "Collabs") },
                    label = { Text("Contracts", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D192B),
                        selectedTextColor = Color(0xFF1D192B),
                        indicatorColor = Color(0xFFE8DEF8),
                        unselectedIconColor = GrayText,
                        unselectedTextColor = GrayText
                    )
                )
                NavigationBarItem(
                    selected = currentTab == "profile",
                    onClick = { currentTab = "profile" },
                    icon = { Icon(if (currentTab == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF1D192B),
                        selectedTextColor = Color(0xFF1D192B),
                        indicatorColor = Color(0xFFE8DEF8),
                        unselectedIconColor = GrayText,
                        unselectedTextColor = GrayText
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkSlate)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(CardSlate, DarkSlate)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            val modeText = if (userProfile?.role == "BUSINESS") "Business Mode" else "Creator Mode"
                            Text(
                                text = modeText.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintAccent,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "VideoMatch AI",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WarmText,
                                fontFamily = FontFamily.SansSerif,
                                letterSpacing = (-0.5).sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isFirebaseEnabled) MintAccent else Color(0xFF6750A4).copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isFirebaseEnabled) "Firebase Synced" else "Room Local-Only",
                                    fontSize = 10.sp,
                                    color = GrayText
                                )
                            }
                        }
                        userProfile?.let {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Notification Bell Badge
                                Box(modifier = Modifier.padding(end = 8.dp)) {
                                    IconButton(
                                        onClick = { 
                                            showNotificationsMenu = !showNotificationsMenu
                                            if (showNotificationsMenu) {
                                                viewModel.markAllNotificationsAsRead()
                                            }
                                        },
                                        modifier = Modifier.testTag("notification_bell_btn")
                                    ) {
                                        Box {
                                            Icon(
                                                imageVector = Icons.Filled.Notifications,
                                                contentDescription = "Notifications",
                                                tint = Color(0xFF1D192B), // Match brand dark text color
                                                modifier = Modifier.size(24.dp)
                                            )
                                            if (unreadCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .background(Color.Red, CircleShape)
                                                        .align(Alignment.TopEnd)
                                                        .offset(x = 4.dp, y = (-4).dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                AsyncImage(
                                    model = it.avatarUrl,
                                    contentDescription = "User Avatar",
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, MintAccent, CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = it.name.substringBefore(" "),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WarmText
                                    )
                                    Text(
                                        text = it.role,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (it.role == "BUSINESS") MintAccent else IndigoAccent
                                    )
                                }
                            }
                        }
                    }
                }

                if (showNotificationsMenu) {
                    NotificationPanel(
                        notifications = notifications,
                        onClose = { showNotificationsMenu = false },
                        onClear = { viewModel.clearNotifications() }
                    )
                }

                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                    },
                    label = "tab_fade"
                ) { targetTab ->
                    when (targetTab) {
                        "dashboard" -> DashboardTab(viewModel)
                        "directory" -> DirectoryTab(viewModel)
                        "chatbot" -> ChatbotTab(viewModel)
                        "collaborate" -> CollaborateTab(viewModel)
                        "profile" -> ProfileTab(viewModel)
                    }
                }
            }
        }
    }
}

// --- TAB 1: DASHBOARD (Creative Briefs & Matchmaker AI) ---
@Composable
fun DashboardTab(viewModel: VideoMatchViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val briefs by viewModel.briefs.collectAsState()
    val isGeneratingMatches by viewModel.isGeneratingBriefMatches.collectAsState()
    val recommendations by viewModel.activeRecommendations.collectAsState()
    val requests by viewModel.collaborationRequests.collectAsState()
    val personalizedCollabFeed by viewModel.personalizedCollabFeed.collectAsState()

    var selectedNicheFilter by remember { mutableStateOf("All") }
    var selectedPlatformFilter by remember { mutableStateOf("All") }
    var selectedUrgencyFilter by remember { mutableStateOf("All") }
    var selectedRequestStatusFilter by remember { mutableStateOf("All") }
    var sortByUrgency by remember { mutableStateOf(false) }

    fun getUrgency(title: String, description: String, budget: Double): String {
        val text = (title + " " + description).lowercase()
        return when {
            text.contains("urgent") || text.contains("asap") || text.contains("deadline") || text.contains("launch") || text.contains("immediately") || budget >= 500 -> "High"
            text.contains("soon") || text.contains("quick") || text.contains("fast") || budget >= 250 -> "Medium"
            else -> "Low"
        }
    }

    fun getRequestUrgency(req: CollaborationRequest, brief: CreativeBrief?): String {
        val messageText = req.message.lowercase()
        val briefText = brief?.let { (it.title + " " + it.description).lowercase() } ?: ""
        val combinedText = messageText + " " + briefText
        val budget = brief?.budget ?: 0.0
        return when {
            combinedText.contains("urgent") || combinedText.contains("asap") || combinedText.contains("deadline") || combinedText.contains("launch") || combinedText.contains("immediately") || budget >= 500 -> "High"
            combinedText.contains("soon") || combinedText.contains("quick") || combinedText.contains("fast") || budget >= 250 -> "Medium"
            else -> "Low"
        }
    }

    val filteredRequests = requests.filter { req ->
        val brief = briefs.find { b -> b.id == req.briefId }
        val briefNiche = brief?.videoStyle ?: ""
        val briefPlatform = brief?.targetPlatform ?: ""
        val urgency = getRequestUrgency(req, brief)
        
        val nicheMatch = selectedNicheFilter == "All" || briefNiche.equals(selectedNicheFilter, ignoreCase = true)
        val platformMatch = selectedPlatformFilter == "All" || briefPlatform.equals(selectedPlatformFilter, ignoreCase = true)
        val urgencyMatch = selectedUrgencyFilter == "All" || urgency.equals(selectedUrgencyFilter, ignoreCase = true)
        val statusMatch = selectedRequestStatusFilter == "All" || req.status.equals(selectedRequestStatusFilter, ignoreCase = true)
        
        nicheMatch && platformMatch && urgencyMatch && statusMatch
    }.sortedWith { a, b ->
        if (sortByUrgency) {
            val briefA = briefs.find { it.id == a.briefId }
            val briefB = briefs.find { it.id == b.briefId }
            val urgencyA = getRequestUrgency(a, briefA)
            val urgencyB = getRequestUrgency(b, briefB)
            
            val scoreA = if (urgencyA == "High") 3 else if (urgencyA == "Medium") 2 else 1
            val scoreB = if (urgencyB == "High") 3 else if (urgencyB == "Medium") 2 else 1
            scoreB.compareTo(scoreA)
        } else {
            b.timestamp.compareTo(a.timestamp)
        }
    }

    val filteredCollabFeed = personalizedCollabFeed.filter { brief ->
        val briefNiche = brief.videoStyle
        val briefPlatform = brief.targetPlatform
        val urgency = getUrgency(brief.title, brief.description, brief.budget)
        
        val nicheMatch = selectedNicheFilter == "All" || briefNiche.equals(selectedNicheFilter, ignoreCase = true)
        val platformMatch = selectedPlatformFilter == "All" || briefPlatform.equals(selectedPlatformFilter, ignoreCase = true)
        val urgencyMatch = selectedUrgencyFilter == "All" || urgency.equals(selectedUrgencyFilter, ignoreCase = true)
        
        nicheMatch && platformMatch && urgencyMatch
    }.sortedWith { a, b ->
        if (sortByUrgency) {
            val urgencyA = getUrgency(a.title, a.description, a.budget)
            val urgencyB = getUrgency(b.title, b.description, b.budget)
            
            val scoreA = if (urgencyA == "High") 3 else if (urgencyA == "Medium") 2 else 1
            val scoreB = if (urgencyB == "High") 3 else if (urgencyB == "Medium") 2 else 1
            scoreB.compareTo(scoreA)
        } else {
            b.timestamp.compareTo(a.timestamp)
        }
    }

    var isCreatingBrief by remember { mutableStateOf(false) }
    var selectedBrief by remember { mutableStateOf<CreativeBrief?>(null) }

    if (isCreatingBrief) {
        CreateBriefView(
            viewModel = viewModel,
            onDismiss = { isCreatingBrief = false }
        )
    } else if (selectedBrief != null) {
        BriefDetailsView(
            brief = selectedBrief!!,
            recommendations = recommendations,
            isGeneratingMatches = isGeneratingMatches,
            onBack = { selectedBrief = null },
            viewModel = viewModel
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Campaign Briefs", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            Text("Define your content needs to auto-match creators", fontSize = 12.sp, color = GrayText)
                        }
                    }
                }

                item {
                    CollaborationMetricsDashboard(requests)
                }

                item {
                    CollaborationFilterBar(
                        selectedNiche = selectedNicheFilter,
                        onNicheSelected = { selectedNicheFilter = it },
                        selectedPlatform = selectedPlatformFilter,
                        onPlatformSelected = { selectedPlatformFilter = it },
                        selectedUrgency = selectedUrgencyFilter,
                        onUrgencySelected = { selectedUrgencyFilter = it },
                        sortByUrgency = sortByUrgency,
                        onSortByUrgencyChanged = { sortByUrgency = it }
                    )
                }

                if (userProfile?.role == "BUSINESS") {
                    item {
                        Column {
                            Text("Incoming Collaboration Proposals", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            Text("Review creators pitching for your campaigns with status filtering options", fontSize = 11.sp, color = GrayText)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("All", "PENDING", "ACCEPTED", "DECLINED").forEach { status ->
                                    val count = if (status == "All") requests.size else requests.count { it.status.equals(status, ignoreCase = true) }
                                    FilterChip(
                                        selected = selectedRequestStatusFilter == status,
                                        onClick = { selectedRequestStatusFilter = status },
                                        label = { Text("$status ($count)", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MintAccent,
                                            selectedLabelColor = Color.White,
                                            containerColor = DarkSlate,
                                            labelColor = Color(0xFF1D192B)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredRequests.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Assignment,
                                        contentDescription = "No proposals",
                                        tint = GrayText,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("No proposals matching status: $selectedRequestStatusFilter", fontSize = 13.sp, color = WarmText, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    } else {
                        items(filteredRequests) { req ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlate),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("received_request_card_${req.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            AsyncImage(
                                                model = req.creatorAvatarUrl.ifBlank { "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80" },
                                                contentDescription = "Creator Avatar",
                                                modifier = Modifier.size(36.dp).clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(req.creatorName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text("Applied to: ${req.briefTitle}", fontSize = 11.sp, color = MintAccent, fontWeight = FontWeight.SemiBold)
                                                    
                                                    val brief = briefs.find { it.id == req.briefId }
                                                    val urgency = getRequestUrgency(req, brief)
                                                    val urgencyColor = when (urgency) {
                                                        "High" -> Color(0xFFE57373)
                                                        "Medium" -> Color(0xFFFFB74D)
                                                        else -> Color(0xFF81C784)
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(urgencyColor.copy(alpha = 0.15f))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Box(modifier = Modifier.size(5.dp).background(urgencyColor, CircleShape))
                                                            Text(urgency, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = urgencyColor)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        
                                        val statusColor = when (req.status.uppercase()) {
                                            "ACCEPTED" -> MintAccent
                                            "DECLINED", "REJECTED" -> Color(0xFFE57373)
                                            else -> Color(0xFFFFB74D)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(statusColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(req.status, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Pitch Message:", fontSize = 11.sp, color = GrayText)
                                    Text(req.message, fontSize = 13.sp, color = WarmText, modifier = Modifier.padding(top = 2.dp))

                                    if (req.status.uppercase() == "PENDING") {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.respondToCollaborationRequest(req, false) },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                                                modifier = Modifier.weight(1f).testTag("decline_request_btn_${req.id}")
                                            ) {
                                                Text("Decline", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = { viewModel.respondToCollaborationRequest(req, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                                modifier = Modifier.weight(1f).testTag("accept_request_btn_${req.id}")
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = "Accept", tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Accept", color = Color.White, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider(
                            color = Color(0xFFCAC4D0).copy(alpha = 0.2f),
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                if (briefs.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 60.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.VideoCameraFront,
                                contentDescription = "No Briefs",
                                tint = GrayText,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No Creative Briefs Yet", fontWeight = FontWeight.SemiBold, color = WarmText)
                            Text(
                                text = "Add a creative brief describing your brand and target vertical platforms, and our AI will recommend top matched local creators.",
                                color = GrayText,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                } else {
                    items(briefs) { brief ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedBrief = brief
                                    viewModel.loadRecommendationsForBrief(brief.id)
                                },
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(brief.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (brief.status == "MATCHED") MintAccent.copy(alpha = 0.2f) else GrayText.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = brief.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (brief.status == "MATCHED") MintAccent else WarmText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(brief.description, fontSize = 13.sp, color = GrayText, maxLines = 2)
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = DarkSlate, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Movie, contentDescription = "Platform", tint = IndigoAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(brief.targetPlatform, fontSize = 11.sp, color = WarmText)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Payments, contentDescription = "Budget", tint = MintAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$${brief.budget.toInt()}", fontSize = 11.sp, color = WarmText, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (userProfile?.role == "CREATOR") {
                val creatorRequests = requests.filter { it.creatorId == viewModel.currentUserId }
                val sentRequests = filteredRequests.filter { it.creatorId == viewModel.currentUserId }
                item {
                    Column {
                        Text("Your Sent Proposals", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Text("Track the status of your campaign applications with real-time indicators and status filtering options", fontSize = 11.sp, color = GrayText)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("All", "PENDING", "ACCEPTED", "DECLINED").forEach { status ->
                                val count = if (status == "All") creatorRequests.size else creatorRequests.count { it.status.equals(status, ignoreCase = true) }
                                FilterChip(
                                    selected = selectedRequestStatusFilter == status,
                                    onClick = { selectedRequestStatusFilter = status },
                                    label = { Text("$status ($count)", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MintAccent,
                                        selectedLabelColor = Color.White,
                                        containerColor = DarkSlate,
                                        labelColor = Color(0xFF1D192B)
                                    )
                                )
                            }
                        }
                    }
                }
 
                if (sentRequests.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Assignment,
                                    contentDescription = "No Sent Proposals",
                                    tint = GrayText,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (selectedRequestStatusFilter == "All") "No Proposals Sent Yet" else "No $selectedRequestStatusFilter Proposals",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WarmText
                                )
                                Text(
                                    text = if (selectedRequestStatusFilter == "All") "Explore the feed below to find matches and send your first pitch!" else "Try selecting another status or pitch to open campaigns below.",
                                    fontSize = 11.sp,
                                    color = GrayText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(sentRequests) { req ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("sent_request_card_${req.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.briefTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                        Text("Brand: ${req.businessName}", fontSize = 11.sp, color = MintAccent, fontWeight = FontWeight.SemiBold)
                                    }
                                    
                                    // Status Indicator System with Icons!
                                    val (statusText, statusColor, statusIcon) = when (req.status.uppercase()) {
                                        "ACCEPTED" -> Triple("Accepted", MintAccent, Icons.Filled.CheckCircle)
                                        "DECLINED", "REJECTED" -> Triple("Rejected", Color(0xFFE57373), Icons.Filled.Close)
                                        else -> Triple("Pending", Color(0xFFFFB74D), Icons.Filled.History)
                                    }
                                    
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(statusColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = statusIcon,
                                            contentDescription = statusText,
                                            tint = statusColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = statusText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Your Pitch:", fontSize = 11.sp, color = GrayText)
                                Text(req.message, fontSize = 13.sp, color = WarmText, modifier = Modifier.padding(top = 2.dp))
                                
                                if (req.status.uppercase() == "ACCEPTED") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "🎉 Accepted! Chat and sign contracts in the Contracts tab.",
                                        fontSize = 11.sp,
                                        color = MintAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
                
                item {
                    HorizontalDivider(
                        color = Color(0xFFCAC4D0).copy(alpha = 0.2f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Personalized Collaboration Feed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            Text("Matched to your saved niche tags from Firestore", fontSize = 11.sp, color = GrayText)
                        }
                        
                        IconButton(
                            onClick = { viewModel.refreshCollaborationFeed() },
                            modifier = Modifier.testTag("refresh_collab_feed_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "Refresh Feed",
                                tint = MintAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                item {
                    val savedNiches = userProfile?.videoStyles?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSlate.copy(alpha = 0.4f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Your Saved Niche Tags:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (savedNiches.isEmpty()) {
                            Text(
                                text = "No saved niches yet. Go to your Profile tab to set up your primary video styles and get customized matches!",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                savedNiches.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MintAccent.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            fontSize = 11.sp,
                                            color = MintAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                if (filteredCollabFeed.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Category,
                                    contentDescription = "No Match",
                                    tint = GrayText,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Matching Campaigns Found",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = WarmText
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Try adding more general tags to your primary video styles (e.g. 'TikTok UGC', 'vlogs') in the Profile tab.",
                                    fontSize = 11.sp,
                                    color = GrayText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredCollabFeed) { brief ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedBrief = brief
                                    viewModel.loadRecommendationsForBrief(brief.id)
                                },
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(brief.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val urgency = getUrgency(brief.title, brief.description, brief.budget)
                                        val urgencyColor = when (urgency) {
                                            "High" -> Color(0xFFE57373)
                                            "Medium" -> Color(0xFFFFB74D)
                                            else -> Color(0xFF81C784)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(urgencyColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(modifier = Modifier.size(5.dp).background(urgencyColor, CircleShape))
                                                Text(urgency, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = urgencyColor)
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MintAccent.copy(alpha = 0.2f))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = brief.status,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MintAccent
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(brief.description, fontSize = 13.sp, color = GrayText, maxLines = 2)
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = DarkSlate, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Movie, contentDescription = "Platform", tint = IndigoAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(brief.targetPlatform, fontSize = 11.sp, color = WarmText)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Payments, contentDescription = "Budget", tint = MintAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$${brief.budget.toInt()}", fontSize = 11.sp, color = WarmText, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
            if (userProfile?.role == "BUSINESS") {
                FloatingActionButton(
                    onClick = { isCreatingBrief = true },
                    containerColor = MintAccent,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 24.dp, end = 20.dp)
                        .testTag("add_brief_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add Brief")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("New Brief", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBriefView(viewModel: VideoMatchViewModel, onDismiss: () -> Unit) {
    val templates by viewModel.templates.collectAsState()

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("TikTok UGC") }
    var platform by remember { mutableStateOf("TikTok") }
    var budget by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Seattle, WA") }

    val platforms = listOf("TikTok", "Instagram Reels", "YouTube Shorts")
    val styles = listOf("TikTok UGC", "Aesthetic Vlogs", "Epic Promos", "Talking Head", "ASMR/Cinematic")

    var platformExpanded by remember { mutableStateOf(false) }
    var styleExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Post Creative Brief", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WarmText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WarmText)
                }
            }
        }

        item {
            Column {
                Text("Select from Template Library", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Spacer(modifier = Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(templates) { tmpl ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (title == tmpl.title) MintAccent.copy(alpha = 0.15f) else CardSlate
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .width(180.dp)
                                .clickable {
                                    title = tmpl.title
                                    desc = tmpl.description
                                    style = tmpl.videoStyle
                                    platform = tmpl.targetPlatform
                                    budget = tmpl.budget.toInt().toString()
                                    location = tmpl.locationPreference
                                }
                                .border(
                                    1.dp,
                                    if (title == tmpl.title) MintAccent else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(tmpl.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmText, maxLines = 1)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(tmpl.description, fontSize = 10.sp, color = GrayText, maxLines = 2)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$${tmpl.budget.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MintAccent)
                                    if (!tmpl.isDefault) {
                                        IconButton(
                                            onClick = { viewModel.deleteTemplate(tmpl.id) },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Template", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = IndigoAccent.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MintAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                var aiPromptText by remember { mutableStateOf("") }
                val isGeneratingOutline by viewModel.isGeneratingBriefOutline.collectAsState()
                
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Assist", tint = MintAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Brief Outline Assistant", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Enter your rough campaign idea. Gemini will generate an optimized title, detailed scope description, platform, recommended budget, and video style details!",
                        fontSize = 11.sp,
                        color = GrayText,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    OutlinedTextField(
                        value = aiPromptText,
                        onValueChange = { aiPromptText = it },
                        placeholder = { Text("e.g. Promote our brand of organic protein cookies for gym-goers, upbeat vibes.") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintAccent,
                            unfocusedBorderColor = Color.White,
                            focusedTextColor = WarmText,
                            unfocusedTextColor = WarmText
                        ),
                        textStyle = TextStyle(fontSize = 12.sp),
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    if (isGeneratingOutline) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini is framing your brief scope...", fontSize = 12.sp, color = MintAccent, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (aiPromptText.isNotBlank()) {
                                    viewModel.generateBriefOutline(aiPromptText) { outline ->
                                        if (outline != null) {
                                            title = outline.title
                                            desc = outline.description
                                            style = if (outline.videoStyle.contains("UGC") || outline.videoStyle.contains("TikTok")) "TikTok UGC" 
                                                    else if (outline.videoStyle.contains("ASMR")) "ASMR/Cinematic" 
                                                    else if (outline.videoStyle.contains("Vlog")) "Aesthetic Vlogs"
                                                    else if (outline.videoStyle.contains("Promo")) "Epic Promos"
                                                    else "TikTok UGC"
                                            platform = if (outline.targetPlatform.contains("TikTok")) "TikTok"
                                                       else if (outline.targetPlatform.contains("Instagram")) "Instagram Reels"
                                                       else if (outline.targetPlatform.contains("YouTube")) "YouTube Shorts"
                                                       else "TikTok"
                                            budget = outline.recommendedBudget.toInt().toString()
                                            location = outline.locationPreference
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                            modifier = Modifier.fillMaxWidth().testTag("ai_generate_brief_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate Complete Brief with AI", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Campaign Name") },
                modifier = Modifier.fillMaxWidth().testTag("brief_title_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = CardSlate,
                    focusedLabelColor = MintAccent,
                    unfocusedLabelColor = GrayText,
                    focusedTextColor = WarmText,
                    unfocusedTextColor = WarmText
                ),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("What is your product and content goal?") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .testTag("brief_desc_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = CardSlate,
                    focusedLabelColor = MintAccent,
                    unfocusedLabelColor = GrayText,
                    focusedTextColor = WarmText,
                    unfocusedTextColor = WarmText
                ),
                maxLines = 5
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = platformExpanded,
                        onExpandedChange = { platformExpanded = !platformExpanded }
                    ) {
                        OutlinedTextField(
                            value = platform,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Platform") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText),
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = platformExpanded,
                            onDismissRequest = { platformExpanded = false }
                        ) {
                            platforms.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        platform = item
                                        platformExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = styleExpanded,
                        onExpandedChange = { styleExpanded = !styleExpanded }
                    ) {
                        OutlinedTextField(
                            value = style,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Style") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = styleExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText),
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = styleExpanded,
                            onDismissRequest = { styleExpanded = false }
                        ) {
                            styles.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        style = item
                                        styleExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it },
                    label = { Text("Budget ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("brief_budget_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText),
                    singleLine = true
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location Preference") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText),
                    singleLine = true
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && desc.isNotBlank() && budget.isNotBlank()) {
                        viewModel.saveBriefAsTemplate(
                            title = title,
                            desc = desc,
                            style = style,
                            platform = platform,
                            budget = budget.toDoubleOrNull() ?: 200.0,
                            location = location
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("save_as_template_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Inputs as Reusable Template", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && desc.isNotBlank() && budget.isNotBlank()) {
                        viewModel.submitCreativeBrief(
                            title = title,
                            description = desc,
                            style = style,
                            platform = platform,
                            budget = budget.toDoubleOrNull() ?: 200.0,
                            location = location
                        )
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_brief_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
            ) {
                Text("Submit & Match with AI", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun BriefDetailsView(
    brief: CreativeBrief,
    recommendations: List<MatchRecommendation>,
    isGeneratingMatches: Boolean,
    onBack: () -> Unit,
    viewModel: VideoMatchViewModel
) {
    var selectedCreatorForShowcase by remember { mutableStateOf<UserProfile?>(null) }

    if (selectedCreatorForShowcase != null) {
        CreatorProfileDetailView(
            creator = selectedCreatorForShowcase!!,
            onBack = { selectedCreatorForShowcase = null },
            viewModel = viewModel
        )
        return
    }

    var selectedRec by remember { mutableStateOf<MatchRecommendation?>(null) }
    val creators by viewModel.creators.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val requests by viewModel.collaborationRequests.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = WarmText)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Brief Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WarmText)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(brief.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(brief.description, fontSize = 14.sp, color = WarmText)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Platform", fontSize = 11.sp, color = GrayText)
                            Text(brief.targetPlatform, fontSize = 13.sp, color = WarmText, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Preferred Style", fontSize = 11.sp, color = GrayText)
                            Text(brief.videoStyle, fontSize = 13.sp, color = WarmText, fontWeight = FontWeight.SemiBold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Budget", fontSize = 11.sp, color = GrayText)
                            Text("$${brief.budget.toInt()}", fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (userProfile?.role == "CREATOR") {
            item {
                Text("Your Collaboration Proposal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Spacer(modifier = Modifier.height(8.dp))

                val existingRequest = requests.find { it.briefId == brief.id && it.creatorId == viewModel.currentUserId }
                if (existingRequest != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("creator_request_status_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Request Status", fontSize = 12.sp, color = GrayText)
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            when (existingRequest.status) {
                                                "ACCEPTED" -> MintAccent.copy(alpha = 0.2f)
                                                "DECLINED" -> Color.Red.copy(alpha = 0.15f)
                                                else -> Color.Yellow.copy(alpha = 0.15f)
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = existingRequest.status,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (existingRequest.status) {
                                            "ACCEPTED" -> MintAccent
                                            "DECLINED" -> Color.Red
                                            else -> Color(0xFFE5A93C)
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Your Message:", fontSize = 11.sp, color = GrayText)
                            Text(
                                text = existingRequest.message,
                                fontSize = 13.sp,
                                color = WarmText,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            if (existingRequest.status == "ACCEPTED") {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "✨ Proposal Accepted! Start collaborating with the brand in the Collaborations tab.",
                                    fontSize = 12.sp,
                                    color = MintAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                } else {
                    var pitchMessage by remember { mutableStateOf("") }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("creator_apply_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Apply to this Brief",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MintAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Pitch yourself directly to the brand. Outline your styles, ideas, and availability.",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = pitchMessage,
                                onValueChange = { pitchMessage = it },
                                label = { Text("Write your proposal message...") },
                                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("creator_pitch_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MintAccent,
                                    focusedTextColor = WarmText,
                                    unfocusedTextColor = WarmText
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (pitchMessage.isNotBlank()) {
                                        viewModel.sendCollaborationRequest(brief, pitchMessage)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                modifier = Modifier.fillMaxWidth().testTag("creator_submit_application_btn"),
                                enabled = pitchMessage.isNotBlank()
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Send Collaboration Request", color = Color.White)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("AI Creator Matches", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Text("Powered by gemini-3.1-pro-preview deep thinking", fontSize = 11.sp, color = GrayText)
                    }
                    if (isGeneratingMatches) {
                        CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(24.dp))
                    }
                }
            }

            if (isGeneratingMatches) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MintAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Deep Analyzing compatible content creators...", color = GrayText, fontSize = 13.sp)
                    }
                }
            } else if (recommendations.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "AI", tint = GrayText, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Calculating Scores...", color = GrayText, fontSize = 13.sp)
                    }
                }
            } else {
                items(recommendations) { rec ->
                    val creatorProfile = creators.find { it.id == rec.creatorId }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (selectedRec?.creatorId == rec.creatorId) MintAccent else Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedRec = rec },
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = creatorProfile?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80",
                                        contentDescription = "Creator Avatar",
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(rec.creatorName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                        Text(creatorProfile?.videoStyles ?: "", fontSize = 11.sp, color = GrayText)
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                rec.matchScore >= 85 -> MintAccent.copy(alpha = 0.2f)
                                                rec.matchScore >= 70 -> IndigoAccent.copy(alpha = 0.2f)
                                                else -> GrayText.copy(alpha = 0.2f)
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${rec.matchScore}% Match",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            rec.matchScore >= 85 -> MintAccent
                                            rec.matchScore >= 70 -> IndigoAccent
                                            else -> WarmText
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = rec.reasoning,
                                fontSize = 13.sp,
                                color = WarmText,
                                lineHeight = 18.sp
                            )

                            if (selectedRec?.creatorId == rec.creatorId) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { selectedCreatorForShowcase = creatorProfile },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                                        border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                                        modifier = Modifier.weight(1f).testTag("brief_view_profile_btn_${rec.creatorId}")
                                    ) {
                                        Icon(Icons.Filled.Analytics, contentDescription = "Metrics", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("View Showcase", fontSize = 11.sp, maxLines = 1)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.proposeCollaboration(brief, creatorProfile!!)
                                        },
                                        modifier = Modifier.weight(1.5f),
                                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
                                    ) {
                                        Icon(Icons.Filled.Handshake, contentDescription = "Propose", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Propose Collab", color = Color.White, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.deleteBrief(brief.id)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete Brief")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Brief")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}


// --- TAB 2: FIND CREATORS (Directory & Maps Grounding Local Discovery) ---
@Composable
fun DirectoryTab(viewModel: VideoMatchViewModel) {
    val creators by viewModel.creators.collectAsState()
    val businesses by viewModel.businesses.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    var selectedCreatorForShowcase by remember { mutableStateOf<UserProfile?>(null) }

    if (selectedCreatorForShowcase != null) {
        CreatorProfileDetailView(
            creator = selectedCreatorForShowcase!!,
            onBack = { selectedCreatorForShowcase = null },
            viewModel = viewModel
        )
        return
    }

    var isSearchingAgencies by remember { mutableStateOf(false) }
    var groundingResponse by remember { mutableStateOf<String?>(null) }
    val apiKey = com.example.BuildConfig.GEMINI_API_KEY
    val scope = rememberCoroutineScope()

    var activeSubTab by remember { mutableStateOf("directory") } // "directory" or "matchmaker"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Sub Tab Switcher at the very top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .background(Color(0xFFF3EDF7), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (activeSubTab == "directory") Color.White else Color.Transparent)
                    .clickable { activeSubTab = "directory" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Browse Directory",
                    fontWeight = FontWeight.Bold,
                    color = if (activeSubTab == "directory") Color(0xFF1D192B) else GrayText,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (activeSubTab == "matchmaker") Color.White else Color.Transparent)
                    .clickable { activeSubTab = "matchmaker" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (activeSubTab == "matchmaker") MintAccent else GrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AI Matchmaker",
                        fontWeight = FontWeight.Bold,
                        color = if (activeSubTab == "matchmaker") Color(0xFF1D192B) else GrayText,
                        fontSize = 12.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (activeSubTab == "trends") Color.White else Color.Transparent)
                    .clickable { activeSubTab = "trends" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = null,
                        tint = if (activeSubTab == "trends") MintAccent else GrayText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Live Trends",
                        fontWeight = FontWeight.Bold,
                        color = if (activeSubTab == "trends") Color(0xFF1D192B) else GrayText,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }

        if (activeSubTab == "directory") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text("Content Creators Directory", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Text("Discover local vertical video specialists and UGC creators", fontSize = 12.sp, color = GrayText)
                    }
                }

                // Feature: MAPS GROUNDING LOCAL DISCOVERY
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MintAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Map, contentDescription = "Local Finder", tint = MintAccent, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Local Agency Discoverer (Google Maps Grounded)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Use Gemini with real-time Google Maps Grounding to lookup real, established video studios, design firms, or content agencies in your city.",
                                fontSize = 12.sp,
                                color = GrayText
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            if (isSearchingAgencies) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Grounding query in Google Maps...", fontSize = 12.sp, color = WarmText)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            isSearchingAgencies = true
                                            try {
                                                val city = userProfile?.location ?: "Seattle, WA"
                                                val prompt = "Find and describe top 3 actual video content agencies or digital studios in $city. Include names, real locations, and contact recommendations."
                                                val request = GenerateContentRequest(
                                                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                                                    tools = listOf(Tool(googleMaps = GoogleMaps())) // Enforce Google Maps tool
                                                )
                                                val response = com.example.data.remote.RetrofitClient.service.generateContent(
                                                    model = "gemini-3.5-flash",
                                                    apiKey = apiKey,
                                                    request = request
                                                )
                                                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                                                
                                                var output = rawText ?: "No local studios returned."
                                                val citations = response.candidates?.firstOrNull()?.groundingMetadata?.groundingChunks
                                                if (!citations.isNullOrEmpty()) {
                                                    output += "\n\n📍 **Grounded Maps References:**"
                                                    citations.forEachIndexed { i, c ->
                                                        if (c.web != null) {
                                                            output += "\n- [${c.web.title}](${c.web.uri})"
                                                        }
                                                    }
                                                }
                                                groundingResponse = output
                                            } catch (e: Exception) {
                                                groundingResponse = "Failed to query local agencies: ${e.message}"
                                            } finally {
                                                isSearchingAgencies = false
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.TravelExplore, contentDescription = "Query Maps", tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Scan Seattle Agencies with Google Maps", color = Color.White)
                                }
                            }

                            groundingResponse?.let {
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = DarkSlate, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = it,
                                    fontSize = 12.sp,
                                    color = WarmText,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                items(creators) { creator ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { selectedCreatorForShowcase = creator }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = creator.avatarUrl,
                                    contentDescription = creator.name,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(creator.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                    Text(creator.location, fontSize = 11.sp, color = GrayText)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(creator.bio, fontSize = 13.sp, color = WarmText)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(IndigoAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(creator.industry, fontSize = 10.sp, color = IndigoAccent, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = creator.pricing,
                                    fontSize = 13.sp,
                                    color = MintAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { selectedCreatorForShowcase = creator },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MintAccent),
                                border = BorderStroke(1.dp, MintAccent.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("view_profile_btn_${creator.id}")
                            ) {
                                Icon(Icons.Filled.Analytics, contentDescription = "Metrics", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("View Showcase & Performance Metrics", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == "matchmaker") {
            MatchmakerDashboardView(
                viewModel = viewModel,
                creators = creators,
                businesses = businesses,
                userProfile = userProfile,
                apiKey = apiKey
            )
        } else {
            TrendsDiscoveryView(
                apiKey = apiKey,
                location = userProfile?.location
            )
        }
    }
}


// --- TAB 3: CHATBOT (Multi-turn Chat & Grounding Choices) ---
@Composable
fun ChatbotTab(viewModel: VideoMatchViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf("thinking") } // "lite", "thinking", "grounded"
    val listState = rememberLazyListState()

    // Scroll to the latest message automatically
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate)
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("AI Engine Mode:", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedModel == "lite") MintAccent else DarkSlate)
                        .clickable { selectedModel = "lite" }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Fast Lite", fontSize = 10.sp, color = if (selectedModel == "lite") Color.White else WarmText)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedModel == "thinking") MintAccent else DarkSlate)
                        .clickable { selectedModel = "thinking" }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Deep Think", fontSize = 10.sp, color = if (selectedModel == "thinking") Color.White else WarmText)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedModel == "grounded") MintAccent else DarkSlate)
                        .clickable { selectedModel = "grounded" }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Live Search/Maps", fontSize = 10.sp, color = if (selectedModel == "grounded") Color.White else WarmText)
                }
            }
            IconButton(onClick = { viewModel.clearChat() }) {
                Icon(Icons.Filled.History, contentDescription = "Clear Chat", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = "Consultant", tint = MintAccent, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("VideoMatch AI Consultant", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Text(
                        text = "I am a multi-turn assistant specialized in content strategies and local creator matches.\n\n" +
                                "💡 ask me to 'write a viral hooks script' or 'analyze TikTok food trends in Seattle'",
                        color = GrayText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        val isFromMe = !msg.isFromBot
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
                        ) {
                            Text(
                                text = if (isFromMe) "You" else "VideoMatch AI (${msg.modelType.uppercase()})",
                                fontSize = 10.sp,
                                color = GrayText,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isFromMe) 12.dp else 0.dp,
                                            bottomEnd = if (isFromMe) 0.dp else 12.dp
                                        )
                                    )
                                    .background(if (isFromMe) IndigoAccent else CardSlate)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .widthIn(max = 280.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.sp,
                                    color = WarmText,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                    if (isLoading) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Thinking deep under high thinking mode...", fontSize = 11.sp, color = GrayText)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSlate)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask your creative consultant...", fontSize = 13.sp, color = GrayText) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MintAccent,
                    unfocusedBorderColor = DarkSlate,
                    focusedTextColor = WarmText,
                    unfocusedTextColor = WarmText
                ),
                maxLines = 3,
                singleLine = false
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessageToAI(inputText, selectedModel)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MintAccent)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}


// --- TAB 4: COLLABORATION (Joint Scripts & Milestone Payouts) ---
@Composable
fun CollaborateTab(viewModel: VideoMatchViewModel) {
    val collaborations by viewModel.collaborations.collectAsState()
    val selectedCollab by viewModel.selectedCollaboration.collectAsState()
    val collabMessages by viewModel.selectedCollabMessages.collectAsState()
    val isGeneratingScript by viewModel.isGeneratingScript.collectAsState()
    val isGeneratingContract by viewModel.isGeneratingContract.collectAsState()

    var activeScriptText by remember { mutableStateOf("") }
    val userProfile by viewModel.userProfile.collectAsState()

    LaunchedEffect(selectedCollab) {
        selectedCollab?.let {
            activeScriptText = it.currentScript
            if (it.contractText.isBlank() && !isGeneratingContract) {
                viewModel.generateContractWithAI(it)
            }
        }
    }

    if (selectedCollab != null) {
        val collab = selectedCollab!!
        var workspaceSubTab by remember { mutableStateOf("contract") } // "contract" or "script"
        var chatInputText by remember { mutableStateOf("") }

        // Local state for payment gateway inputs
        var signatureInput by remember { mutableStateOf("") }
        var cardNumberInput by remember { mutableStateOf("") }
        var cardExpiryInput by remember { mutableStateOf("") }
        var cardCvcInput by remember { mutableStateOf("") }
        var billingZipInput by remember { mutableStateOf("") }
        var checkoutError by remember { mutableStateOf<String?>(null) }
        
        var isProcessingPayment by remember { mutableStateOf(false) }
        var paymentStepMsg by remember { mutableStateOf("") }
        var showInvoiceDetails by remember { mutableStateOf(false) }

        val scope = rememberCoroutineScope()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.selectCollaboration(null) }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = WarmText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Workspace Detail", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WarmText)
                }
            }

            // Sub Tab Navigation
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (workspaceSubTab == "contract") Color.White else Color.Transparent)
                            .clickable { workspaceSubTab = "contract" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Assignment,
                                contentDescription = null,
                                tint = if (workspaceSubTab == "contract") MintAccent else GrayText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Contract",
                                fontWeight = FontWeight.Bold,
                                color = if (workspaceSubTab == "contract") Color(0xFF1D192B) else GrayText,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (workspaceSubTab == "script") Color.White else Color.Transparent)
                            .clickable { workspaceSubTab = "script" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = if (workspaceSubTab == "script") MintAccent else GrayText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Script",
                                fontWeight = FontWeight.Bold,
                                color = if (workspaceSubTab == "script") Color(0xFF1D192B) else GrayText,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (workspaceSubTab == "chat") Color.White else Color.Transparent)
                            .clickable { workspaceSubTab = "chat" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Chat,
                                contentDescription = null,
                                tint = if (workspaceSubTab == "chat") MintAccent else GrayText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Chat",
                                fontWeight = FontWeight.Bold,
                                color = if (workspaceSubTab == "chat") Color(0xFF1D192B) else GrayText,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (workspaceSubTab == "schedule") Color.White else Color.Transparent)
                            .clickable { workspaceSubTab = "schedule" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CalendarToday,
                                contentDescription = null,
                                tint = if (workspaceSubTab == "schedule") MintAccent else GrayText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Meetings",
                                fontWeight = FontWeight.Bold,
                                color = if (workspaceSubTab == "schedule") Color(0xFF1D192B) else GrayText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            if (workspaceSubTab == "contract") {
                // CONTRACT TAB LAYOUT
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(collab.briefTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                    Text("Partner: ${if (userProfile?.role == "BUSINESS") collab.creatorName else collab.businessName}", fontSize = 12.sp, color = GrayText)
                                }
                                Text("$${collab.paymentAmount.toInt()}", fontSize = 18.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Milestone Contract Status:", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            val steps = listOf("PROPOSED", "SIGNED", "DELIVERED", "PAID")
                            val currentStepIdx = steps.indexOf(collab.contractStatus)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                steps.forEachIndexed { idx, step ->
                                    val isActive = idx <= currentStepIdx
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (isActive) MintAccent else DarkSlate)
                                                .border(1.dp, if (isActive) MintAccent else GrayText, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isActive) {
                                                Icon(Icons.Filled.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(14.dp))
                                            } else {
                                                Text((idx + 1).toString(), fontSize = 11.sp, color = GrayText)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(step, fontSize = 9.sp, color = if (isActive) MintAccent else GrayText, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Generated Contract Viewer Paper Layout
                item {
                    Text("Automated Legal Contract Template", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    if (isGeneratingContract) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(30.dp))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("AI Drafting Legal Collaboration Agreement...", fontSize = 12.sp, color = GrayText)
                            }
                        }
                    } else if (collab.contractText.isNotBlank()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFCFBF8)), // Realistic legal cream paper background
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2DDD5), RoundedCornerShape(8.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Assignment, contentDescription = null, tint = Color(0xFF8D7F70), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("VERIFIED CONTRACT SPECIFICATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8D7F70), letterSpacing = 1.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = collab.contractText,
                                    fontSize = 11.sp,
                                    color = Color(0xFF2B2520),
                                    lineHeight = 17.sp,
                                    fontFamily = FontFamily.Serif
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = Color(0xFFE2DDD5))
                                Spacer(modifier = Modifier.height(12.dp))

                                // Signatures visualization
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text("Brand Partner Authorization:", fontSize = 9.sp, color = GrayText, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (collab.businessSignature.isNotBlank()) {
                                            Text(
                                                text = collab.businessSignature,
                                                fontSize = 16.sp,
                                                fontFamily = FontFamily.Cursive,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text("Digitally Signed", fontSize = 8.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("Awaiting Brand Sign-off", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                        Text("Creator Partner Authorization:", fontSize = 9.sp, color = GrayText, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        if (collab.creatorSignature.isNotBlank()) {
                                            Text(
                                                text = collab.creatorSignature,
                                                fontSize = 16.sp,
                                                fontFamily = FontFamily.Cursive,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text("Digitally Signed", fontSize = 8.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                        } else {
                                            Text("Awaiting Creator Sign-off", fontSize = 10.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { viewModel.generateContractWithAI(collab) },
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Customized Deal Contract", color = Color.White)
                        }
                    }
                }

                // Escrow hold and payment details section
                if (collab.contractStatus != "PROPOSED") {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Escrow Secure", tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SECURE ESCROW HOLDS ACTIVE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Platform Escrow successfully locked $${collab.paymentAmount.toInt()} USD. Funds will only be distributed upon delivered creative task signoff.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF166534)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Transaction reference: ${collab.escrowTxId}", fontSize = 10.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                // Interactive Sign/Checkout Action Forms
                if (collab.contractStatus == "PROPOSED") {
                    // BUSINESS SIGNING AND STRIPE-GATEWAY CHECKOUT FLOW
                    if (userProfile?.role == "BUSINESS") {
                        if (collab.businessSignature.isBlank()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Authorize & Fund Escrow Gateway", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("To authorize this partnership, sign below and fund the agreed budget into platform escrow.", fontSize = 11.sp, color = GrayText)
                                        
                                        Spacer(modifier = Modifier.height(12.dp))
                                        OutlinedTextField(
                                            value = signatureInput,
                                            onValueChange = { signatureInput = it },
                                            label = { Text("Your Authorizing Full Name") },
                                            placeholder = { Text("e.g. Sarah Jenkins") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                        )
                                        
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.3f))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.CreditCard, contentDescription = "Gateway", tint = MintAccent, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Secure Credit Card Checkout (Simulated Stripe)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                        }
                                        
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        // Detect Card Type Logo
                                        val firstChar = cardNumberInput.firstOrNull()
                                        val cardTypeLogo = when (firstChar) {
                                            '4' -> "💳 VISA"
                                            '5' -> "💳 MASTERCARD"
                                            '3' -> "💳 AMEX"
                                            else -> "💳 CARD"
                                        }

                                        OutlinedTextField(
                                            value = cardNumberInput,
                                            onValueChange = { if (it.length <= 19) cardNumberInput = it },
                                            label = { Text("Card Number") },
                                            placeholder = { Text("4111 2222 3333 4444") },
                                            trailingIcon = { Text(cardTypeLogo, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MintAccent, modifier = Modifier.padding(end = 8.dp)) },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                        )
                                        
                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = cardExpiryInput,
                                                onValueChange = { cardExpiryInput = it },
                                                label = { Text("Expiry (MM/YY)") },
                                                placeholder = { Text("12/28") },
                                                modifier = Modifier.weight(1.2f),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            OutlinedTextField(
                                                value = cardCvcInput,
                                                onValueChange = { if (it.length <= 4) cardCvcInput = it },
                                                label = { Text("CVC") },
                                                placeholder = { Text("123") },
                                                modifier = Modifier.weight(0.8f),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            OutlinedTextField(
                                                value = billingZipInput,
                                                onValueChange = { billingZipInput = it },
                                                label = { Text("Zip Code") },
                                                placeholder = { Text("98101") },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                            )
                                        }
                                        
                                        checkoutError?.let { err ->
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(err, fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))
                                        
                                        if (isProcessingPayment) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(20.dp))
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(paymentStepMsg, fontSize = 11.sp, color = WarmText, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    if (signatureInput.isBlank()) {
                                                        checkoutError = "Please sign the document before proceeding."
                                                        return@Button
                                                    }
                                                    if (cardNumberInput.length < 13) {
                                                        checkoutError = "Invalid Card Number."
                                                        return@Button
                                                    }
                                                    if (cardExpiryInput.isBlank() || cardCvcInput.isBlank()) {
                                                        checkoutError = "Please fill card expiry and security code."
                                                        return@Button
                                                    }
                                                    
                                                    // Trigger simulated loading stages
                                                    isProcessingPayment = true
                                                    checkoutError = null
                                                    
                                                    scope.launch {
                                                        paymentStepMsg = "Connecting with Secure Bank Vault..."
                                                        kotlinx.coroutines.delay(1000)
                                                        paymentStepMsg = "Verifying Pre-Authorized Escrow Hold..."
                                                        kotlinx.coroutines.delay(1000)
                                                        paymentStepMsg = "Signing Contract & Minting Receipt..."
                                                        kotlinx.coroutines.delay(800)
                                                        
                                                        viewModel.processEscrowPayment(collab, cardNumberInput, signatureInput, billingZipInput)
                                                        viewModel.signContract(collab, "BUSINESS", signatureInput)
                                                        isProcessingPayment = false
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Icon(Icons.Filled.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Sign Contract & Pay $${collab.paymentAmount.toInt()} to Escrow", color = Color.White)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("🔒 Secured with AES-256 Bit SSL Gateway Protection", fontSize = 9.sp, color = GrayText, modifier = Modifier.align(Alignment.CenterHorizontally))
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Awaiting Content Creator Signature", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B21A8))
                                        Text("You have signed and authorized funds hold. As soon as the content creator signs the matching contract, work begins.", fontSize = 11.sp, color = Color(0xFF7E22CE))
                                    }
                                }
                            }
                        }
                    } else if (userProfile?.role == "CREATOR") {
                        // CREATOR SIGNING WORKFLOW
                        if (collab.creatorSignature.isBlank()) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Authorize Collaboration Agreement", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                        Text("Sign below digitally to authorize the terms. Funds are pending business lock-in escrow.", fontSize = 11.sp, color = GrayText)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        OutlinedTextField(
                                            value = signatureInput,
                                            onValueChange = { signatureInput = it },
                                            label = { Text("Type Your Legal Signature") },
                                            placeholder = { Text("e.g. Sarah Jenkins") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                                        )
                                        
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = {
                                                if (signatureInput.isNotBlank()) {
                                                    viewModel.signContract(collab, "CREATOR", signatureInput)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = signatureInput.isNotBlank()
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Digitally Sign Contract Agreement", color = Color.White)
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Awaiting Business Authorized Escrow", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                                        Text("You have signed the agreement successfully. The business must sign and complete escrow deposit before work commences.", fontSize = 11.sp, color = Color(0xFF1D4ED8))
                                    }
                                }
                            }
                        }
                    }
                } else if (collab.contractStatus == "SIGNED" && userProfile?.role == "CREATOR") {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Creative Task Submission Center", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                Text("When you complete editing the final vertical video clip, submit the assets here to initiate escrow verification.", fontSize = 11.sp, color = GrayText)
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Button(
                                    onClick = { viewModel.updateContractStatus(collab, "DELIVERED") },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Submit Final Vertical Video Draft", color = Color.White)
                                }
                            }
                        }
                    }
                } else if (collab.contractStatus == "DELIVERED" && userProfile?.role == "BUSINESS") {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MintAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Ready", tint = MintAccent, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Creator Draft Delivered!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                }
                                Text("The content creator has submitted the final video deliverable. Release the escrow payment to finalize.", fontSize = 11.sp, color = GrayText)
                                Spacer(modifier = Modifier.height(14.dp))
                                
                                if (isProcessingPayment) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(paymentStepMsg, fontSize = 11.sp, color = WarmText, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            isProcessingPayment = true
                                            scope.launch {
                                                paymentStepMsg = "Releasing Funds from Secure Vault..."
                                                kotlinx.coroutines.delay(1000)
                                                paymentStepMsg = "Transferring to Creator Bank Gateway..."
                                                kotlinx.coroutines.delay(1000)
                                                paymentStepMsg = "Settling Blockchain Escrow Records..."
                                                kotlinx.coroutines.delay(500)
                                                
                                                viewModel.releaseEscrowPayment(collab)
                                                isProcessingPayment = false
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Handshake, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Approve Draft & Release Escrow Payment", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                } else if (collab.contractStatus == "DELIVERED" && userProfile?.role == "CREATOR") {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Asset Draft Verification Pending", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                                Text("Your final vertical video deliverable has been successfully uploaded. The business is reviewing details to release funds from escrow.", fontSize = 11.sp, color = Color(0xFF1D4ED8))
                            }
                        }
                    }
                } else if (collab.contractStatus == "PAID") {
                    // SECURED INVOICE AND TAX RECEIPT COMPONENT
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Paid", tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Campaign Successfully Settled & Paid", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                }
                                Text("The contract is fully executed. Funds have been securely released to the Content Creator's wallet.", fontSize = 11.sp, color = Color(0xFF047857))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Button(
                                    onClick = { showInvoiceDetails = !showInvoiceDetails },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (showInvoiceDetails) "Hide Settle Receipt" else "View Secure Settle Invoice Receipt", color = Color.White, fontSize = 11.sp)
                                }

                                if (showInvoiceDetails) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Divider(color = Color(0xFF10B981).copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    // Formal Tax Invoice Style Layout
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(6.dp))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text("VIDEOMATCH PAY INC", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                                    Text("Tax Invoice Receipt", fontSize = 9.sp, color = GrayText)
                                                }
                                                Text("PAID", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                                            }
                                            
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Divider(color = Color(0xFFF3F4F6))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            Text("Invoice Ref: " + collab.releaseTxId.ifEmpty { "TX-REL-239401" }, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = GrayText)
                                            Text("Escrow Lock: " + collab.escrowTxId.ifEmpty { "TX-ESC-192834" }, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = GrayText)
                                            
                                            Spacer(modifier = Modifier.height(10.dp))
                                            
                                            Row(modifier = Modifier.fillMaxWidth()) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Bill To:", fontSize = 8.sp, color = GrayText, fontWeight = FontWeight.Bold)
                                                    Text(collab.businessName, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Payee Creator:", fontSize = 8.sp, color = GrayText, fontWeight = FontWeight.Bold)
                                                    Text(collab.creatorName, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                                                }
                                            }
                                            
                                            Spacer(modifier = Modifier.height(14.dp))
                                            Divider(color = Color(0xFFF3F4F6))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            
                                            // Pricing Table
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Line Item Deliverable", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                                Text("Price (USD)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("1x Customized Vertical Cinematic Video Brief", fontSize = 9.sp, color = GrayText)
                                                Text("$" + String.format("%.2f", collab.paymentAmount), fontSize = 9.sp, color = WarmText)
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Secure Escrow Platform Handling Fee (3.0%)", fontSize = 9.sp, color = GrayText)
                                                Text("$" + String.format("%.2f", collab.paymentAmount * 0.03), fontSize = 9.sp, color = WarmText)
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Stripe Gateway Clearing Subsidy", fontSize = 9.sp, color = GrayText)
                                                Text("-$" + String.format("%.2f", collab.paymentAmount * 0.03), fontSize = 9.sp, color = Color(0xFF10B981))
                                            }
                                            
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = Color(0xFFE5E7EB))
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Total Paid Settle Balance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                                Text("$" + String.format("%.2f", collab.paymentAmount), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                            }
                                            
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text("🔒 Secure direct bank gateway cleared transaction successfully.", fontSize = 7.sp, color = GrayText, modifier = Modifier.align(Alignment.CenterHorizontally))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (workspaceSubTab == "script") {
                // SCRIPT EDITOR TAB LAYOUT
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("AI Script Workspace", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                    Text("Structured story flow powered by Gemini", fontSize = 11.sp, color = GrayText)
                                }
                                if (isGeneratingScript) {
                                    CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(20.dp))
                                } else {
                                    Button(
                                        onClick = {
                                            viewModel.generateScriptWithAI(collab, collab.briefTitle, "A highly viral, styled video")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                                        modifier = Modifier.testTag("generate_script_ai_btn")
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Generate Script", tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Regen", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = activeScriptText,
                                onValueChange = {
                                    activeScriptText = it
                                    viewModel.updateScript(collab, it)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MintAccent,
                                    unfocusedBorderColor = DarkSlate,
                                    focusedTextColor = WarmText,
                                    unfocusedTextColor = WarmText
                                ),
                                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            )
                        }
                    }
                }
            } else if (workspaceSubTab == "chat") {
                // CHAT & DISCUSS TAB LAYOUT
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Chat Room Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Direct Discussion Room",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmText
                                    )
                                    val partnerRoleName = if (userProfile?.role == "BUSINESS") "Creator (${collab.creatorName})" else "Brand (${collab.businessName})"
                                    Text(
                                        text = "Discussing details with $partnerRoleName",
                                        fontSize = 11.sp,
                                        color = GrayText
                                    )
                                }
                                // Online/Active Status Badge
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF4CAF50))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Active",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(12.dp))

                            // Chat Messages Viewport (scrollable viewport with specific height)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .background(Color(0xFFF9F6FC), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                if (collabMessages.isEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Chat,
                                            contentDescription = null,
                                            tint = GrayText.copy(alpha = 0.5f),
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No messages yet.",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmText
                                        )
                                        Text(
                                            text = "Type a message below to discuss terms, contract terms, or video scripts. Your partner will respond instantly!",
                                            fontSize = 11.sp,
                                            color = GrayText,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                } else {
                                    val listState = rememberLazyListState()
                                    // Auto-scroll to the bottom when a new message arrives
                                    LaunchedEffect(collabMessages.size) {
                                        if (collabMessages.isNotEmpty()) {
                                            listState.animateScrollToItem(collabMessages.size - 1)
                                        }
                                    }

                                    androidx.compose.foundation.lazy.LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(collabMessages) { message ->
                                            val isCurrentUser = message.senderId == (userProfile?.id ?: "current_user")
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
                                            ) {
                                                Card(
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isCurrentUser) MintAccent else Color.White
                                                    ),
                                                    shape = if (isCurrentUser) {
                                                        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
                                                    } else {
                                                        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
                                                    },
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                                    modifier = Modifier.widthIn(max = 240.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                                        if (!isCurrentUser) {
                                                            Text(
                                                                text = message.senderName,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MintAccent
                                                            )
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                        }
                                                        Text(
                                                            text = message.text,
                                                            fontSize = 12.sp,
                                                            color = if (isCurrentUser) Color.White else WarmText
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
                                                val timeString = sdf.format(java.util.Date(message.timestamp))
                                                Text(
                                                    text = timeString,
                                                    fontSize = 8.sp,
                                                    color = GrayText,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Message Input Area
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = chatInputText,
                                    onValueChange = { chatInputText = it },
                                    placeholder = { Text("Ask about script, contract, or deliverables...", fontSize = 12.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("collab_chat_input_field"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MintAccent,
                                        unfocusedBorderColor = Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                        focusedTextColor = WarmText,
                                        unfocusedTextColor = WarmText
                                    ),
                                    textStyle = TextStyle(fontSize = 12.sp),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        if (chatInputText.isNotBlank()) {
                                            viewModel.sendCollaborationMessage(
                                                collab = collab,
                                                senderId = userProfile?.id ?: "current_user",
                                                senderName = userProfile?.name ?: "You",
                                                text = chatInputText
                                            )
                                            chatInputText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (chatInputText.isNotBlank()) MintAccent else Color(0xFFF3EDF7))
                                        .testTag("collab_chat_send_button"),
                                    enabled = chatInputText.isNotBlank()
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = if (chatInputText.isNotBlank()) Color.White else GrayText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "💬 Type details or script feedback. Your business partner or content creator will respond using VideoMatch AI Simulation.",
                                fontSize = 9.sp,
                                color = GrayText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else if (workspaceSubTab == "schedule") {
                item {
                    MeetingSchedulingTabContent(
                        viewModel = viewModel,
                        collab = collab
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Collaborations & Contracts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Text("Track script status, milestones, and secure payments", fontSize = 12.sp, color = GrayText)
                }
            }

            if (collaborations.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.Handshake,
                            contentDescription = "No Collabs",
                            tint = GrayText,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Active Partnerships", fontWeight = FontWeight.SemiBold, color = WarmText)
                        Text(
                            text = "When you propose a partnership on a brief, or a business invites you to collaborate, contracts and vertical script drafts will appear here.",
                            color = GrayText,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                items(collaborations) { collab ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.selectCollaboration(collab.id) },
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(collab.briefTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                Text("$${collab.paymentAmount.toInt()}", fontSize = 14.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Partner: ${if (userProfile?.role == "BUSINESS") collab.creatorName else collab.businessName}", fontSize = 12.sp, color = GrayText)
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = DarkSlate, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Contract Status:", fontSize = 11.sp, color = GrayText)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (collab.contractStatus == "PAID") MintAccent.copy(alpha = 0.2f) else IndigoAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(collab.contractStatus, fontSize = 10.sp, color = if (collab.contractStatus == "PAID") MintAccent else IndigoAccent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- TAB 5: PROFILE & AUTH ---
@Composable
fun ProfileTab(viewModel: VideoMatchViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    val context = LocalContext.current

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            val byteArray = outputStream.toByteArray()
            val base64String = "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.NO_WRAP)
            viewModel.updateProfilePicture(base64String)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            cameraLauncher.launch(null)
        }
    }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("BUSINESS") }
    var industry by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var styles by remember { mutableStateOf("") }
    var pricing by remember { mutableStateOf("") }
    var portfolioUrls by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("") }

    var isEditing by remember { mutableStateOf(false) }
    var showPreviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            name = it.name
            email = it.email
            role = it.role
            industry = it.industry
            location = it.location
            bio = it.bio
            styles = it.videoStyles
            pricing = if (it.role == "BUSINESS") it.budgetRange else it.pricing
            portfolioUrls = it.portfolioUrls
            equipment = it.equipment
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text("User Profile & Role Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Text("Select your role as Content Creator or Brand Owner", fontSize = 12.sp, color = GrayText)
            }
        }

        userProfile?.let { profile ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            AsyncImage(
                                model = profile.avatarUrl,
                                contentDescription = profile.name,
                                modifier = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MintAccent, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPermission) {
                                        cameraLauncher.launch(null)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MintAccent)
                                    .border(1.dp, Color.White, CircleShape)
                                    .testTag("capture_avatar_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoCamera,
                                    contentDescription = "Take Profile Picture",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(profile.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Text(profile.email, fontSize = 13.sp, color = GrayText)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (profile.role == "BUSINESS") MintAccent.copy(alpha = 0.2f) else IndigoAccent.copy(alpha = 0.2f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = profile.role,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (profile.role == "BUSINESS") MintAccent else IndigoAccent
                            )
                        }
                    }
                }
            }
        }

        if (!isEditing) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Professional Details", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            Text(
                                "Edit",
                                color = MintAccent,
                                modifier = Modifier
                                    .clickable { isEditing = true }
                                    .testTag("edit_profile_btn"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Divider(color = DarkSlate, thickness = 1.dp)

                        Column {
                            Text("Location", fontSize = 11.sp, color = GrayText)
                            Text(location, fontSize = 13.sp, color = WarmText)
                        }

                        Column {
                            Text(if (role == "BUSINESS") "Industry" else "Primary Niche", fontSize = 11.sp, color = GrayText)
                            Text(industry, fontSize = 13.sp, color = WarmText)
                        }

                        Column {
                            Text("Bio", fontSize = 11.sp, color = GrayText)
                            Text(bio, fontSize = 13.sp, color = WarmText)
                        }

                        Column {
                            Text(if (role == "BUSINESS") "Budget Range" else "Creator Fee (per video)", fontSize = 11.sp, color = GrayText)
                            Text(pricing, fontSize = 13.sp, color = WarmText)
                        }

                        Column {
                            Text("Preferred Video Styles", fontSize = 11.sp, color = GrayText)
                            Text(styles, fontSize = 13.sp, color = WarmText)
                        }

                        if (role == "CREATOR") {
                            Column {
                                Text("Production Equipment (Camera, Mic, Lights)", fontSize = 11.sp, color = GrayText)
                                Text(equipment.ifBlank { "No equipment details listed" }, fontSize = 13.sp, color = WarmText)
                            }

                            Column {
                                Text("Portfolio Links", fontSize = 11.sp, color = GrayText)
                                Text(portfolioUrls.ifBlank { "No portfolio links added" }, fontSize = 13.sp, color = WarmText)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Edit Professional Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Divider(color = DarkSlate, thickness = 1.dp)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { role = "BUSINESS" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (role == "BUSINESS") MintAccent else DarkSlate)
                            ) {
                                Text("I am a Business", color = Color.White)
                            }
                            Button(
                                onClick = { role = "CREATOR" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = if (role == "CREATOR") IndigoAccent else DarkSlate)
                            ) {
                                Text("I am a Creator", color = Color.White)
                            }
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Display Name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Public Contact Email") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("City, State") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = industry,
                            onValueChange = { industry = it },
                            label = { Text(if (role == "BUSINESS") "Business Industry" else "Primary Creator Niche") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Short Bio") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = pricing,
                            onValueChange = { pricing = it },
                            label = { Text(if (role == "BUSINESS") "Budget Range" else "Price per Video ($)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        OutlinedTextField(
                            value = styles,
                            onValueChange = { styles = it },
                            label = { Text("Compatible Video Styles (comma separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                        )

                        if (role == "CREATOR") {
                            OutlinedTextField(
                                value = equipment,
                                onValueChange = { equipment = it },
                                label = { Text("Production Equipment (Camera, Mic, Lights, etc.)") },
                                modifier = Modifier.fillMaxWidth().testTag("profile_edit_equipment_input"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                            )

                            OutlinedTextField(
                                value = portfolioUrls,
                                onValueChange = { portfolioUrls = it },
                                label = { Text("Portfolio/Social Links (comma separated)") },
                                modifier = Modifier.fillMaxWidth().testTag("profile_edit_portfolio_input"),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                            )
                        }

                        if (role == "CREATOR") {
                            Button(
                                onClick = { showPreviewDialog = true },
                                modifier = Modifier.fillMaxWidth().testTag("preview_profile_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = "Preview", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview Profile", color = Color.White)
                            }

                            if (showPreviewDialog) {
                                AlertDialog(
                                    onDismissRequest = { showPreviewDialog = false },
                                    title = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Visibility,
                                                contentDescription = "Preview",
                                                tint = MintAccent
                                            )
                                            Text("Business View Preview", color = WarmText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    text = {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                "This is exactly how business managers will see your creator profile when matching with briefs.",
                                                fontSize = 11.sp,
                                                color = GrayText
                                            )
                                            Divider(color = DarkSlate)
                                            
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                AsyncImage(
                                                    model = userProfile?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200",
                                                    contentDescription = name,
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(CircleShape)
                                                        .border(1.5.dp, IndigoAccent, CircleShape),
                                                    contentScale = ContentScale.Crop
                                                )
                                                Column {
                                                    Text(name.ifBlank { "Anonymous Creator" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                                    Text(email.ifBlank { "no-email@example.com" }, fontSize = 12.sp, color = GrayText)
                                                    Text("📍 ${location.ifBlank { "Not Specified" }}", fontSize = 11.sp, color = MintAccent)
                                                }
                                            }
                                            
                                            Column {
                                                Text("Creator Niche", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                Text(industry.ifBlank { "General Creative" }, fontSize = 13.sp, color = WarmText)
                                            }

                                            Column {
                                                Text("Bio", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                Text(bio.ifBlank { "No bio provided yet." }, fontSize = 13.sp, color = WarmText)
                                            }

                                            Column {
                                                Text("Creator Fee (per video)", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                Text(pricing.ifBlank { "Negotiable" }, fontSize = 13.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                                            }

                                            Column {
                                                Text("Video Styles", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                Text(styles.ifBlank { "Not Specified" }, fontSize = 13.sp, color = WarmText)
                                            }

                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = GrayText, modifier = Modifier.size(14.dp))
                                                    Text("Production Equipment", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                }
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                                ) {
                                                    Text(
                                                        text = equipment.ifBlank { "No equipment details listed yet." },
                                                        fontSize = 12.sp,
                                                        color = WarmText,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                            }

                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.Link, contentDescription = null, tint = GrayText, modifier = Modifier.size(14.dp))
                                                    Text("Portfolio & Social Links", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                                                }
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = DarkSlate),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        if (portfolioUrls.isBlank()) {
                                                            Text("No portfolio links listed yet.", fontSize = 12.sp, color = GrayText)
                                                        } else {
                                                            portfolioUrls.split(",").forEach { url ->
                                                                Text("🌐 ${url.trim()}", fontSize = 12.sp, color = IndigoAccent, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    confirmButton = {
                                        Button(
                                            onClick = { showPreviewDialog = false },
                                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
                                        ) {
                                            Text("Got It", color = Color.White)
                                        }
                                    },
                                    containerColor = CardSlate
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { isEditing = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmText),
                                border = BorderStroke(1.dp, CardSlate)
                            ) {
                                Text("Cancel")
                            }

                            Button(
                                onClick = {
                                    viewModel.saveUserProfile(
                                        name = name,
                                        email = email,
                                        role = role,
                                        industry = industry,
                                        location = location,
                                        bio = bio,
                                        styles = styles,
                                        pricing = pricing,
                                        portfolioUrls = portfolioUrls,
                                        equipment = equipment
                                    )
                                    isEditing = false
                                },
                                modifier = Modifier.weight(1f).testTag("save_profile_details"),
                                colors = ButtonDefaults.buttonColors(containerColor = MintAccent)
                            ) {
                                Text("Save Profile", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Developer Sandbox Settings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Because this is an AI Studio prototype, you are securely logged into dev_user_123. If google-services.json is configured, your account automatically links to Firebase Auth and Firestore.",
                        fontSize = 11.sp,
                        color = GrayText
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- AI MATCHMAKER DASHBOARD COMPONENT ---
data class MatchmakerResultData(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String,
    val matchScore: Int,
    val reasoning: String,
    val keySynergies: List<String>,
    val visualStyleReview: String
)

fun cleanJsonString(raw: String): String {
    var cleaned = raw.trim()
    if (cleaned.startsWith("```json")) {
        cleaned = cleaned.substring(7)
    } else if (cleaned.startsWith("```")) {
        cleaned = cleaned.substring(3)
    }
    if (cleaned.endsWith("```")) {
        cleaned = cleaned.substring(0, cleaned.length - 3)
    }
    return cleaned.trim()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchmakerDashboardView(
    viewModel: VideoMatchViewModel,
    creators: List<UserProfile>,
    businesses: List<UserProfile>,
    userProfile: UserProfile?,
    apiKey: String
) {
    val scope = rememberCoroutineScope()
    
    // Auto-detect target role to look for (if user is creator, look for businesses, and vice-versa)
    var targetRole by remember { mutableStateOf(if (userProfile?.role == "CREATOR") "BUSINESS" else "CREATOR") }
    
    var industryInput by remember { mutableStateOf(userProfile?.industry ?: "Food & Hospitality") }
    var budgetInput by remember { mutableStateOf(if (userProfile?.role == "BUSINESS") userProfile.budgetRange.ifEmpty { "300" } else "300") }
    var locationInput by remember { mutableStateOf(userProfile?.location ?: "Seattle, WA") }
    
    var userSkillsInput by remember { mutableStateOf(if (userProfile?.role == "CREATOR") (userProfile?.videoStyles?.ifEmpty { "Cinematic Cuts, ASMR Voiceover, UGC Content" } ?: "Cinematic Cuts, ASMR Voiceover, UGC Content") else "Brand Campaign Management, Organic TikTok, Influencer Relations") }
    var projectGoalsInput by remember { mutableStateOf(if (userProfile?.role == "BUSINESS") "Build organic social brand awareness, drive traffic, launch new seasonal product catalog" else "Find stable brand sponsorship, test niche creative directions, grow community followers") }

    var isMatching by remember { mutableStateOf(false) }
    var matchResults by remember { mutableStateOf<List<MatchmakerResultData>>(emptyList()) }
    var matchError by remember { mutableStateOf<String?>(null) }
    var successNotification by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text("AI Matchmaker Dashboard", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Text("Find ideal cross-niche collaborators based on precision criteria using Gemini", fontSize = 12.sp, color = GrayText)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Matchmaking Criteria", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Target Role Selection
                    Text("Search For:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent, letterSpacing = 1.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (targetRole == "CREATOR") Color.White else Color.Transparent)
                                .clickable { targetRole = "CREATOR" }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Content Creators", fontWeight = FontWeight.Bold, color = if (targetRole == "CREATOR") Color(0xFF1D192B) else GrayText, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (targetRole == "BUSINESS") Color.White else Color.Transparent)
                                .clickable { targetRole = "BUSINESS" }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Brand Businesses", fontWeight = FontWeight.Bold, color = if (targetRole == "BUSINESS") Color(0xFF1D192B) else GrayText, fontSize = 11.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Industry Input
                    OutlinedTextField(
                        value = industryInput,
                        onValueChange = { industryInput = it },
                        label = { Text("Target Industry / Niche") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Budget Input
                    OutlinedTextField(
                        value = budgetInput,
                        onValueChange = { budgetInput = it },
                        label = { Text(if (targetRole == "CREATOR") "Target Budget Range or Limit" else "Available Budget / Pricing ($)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Location Input
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text("Target Location / City") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // User Skills / Expertise Input
                    OutlinedTextField(
                        value = userSkillsInput,
                        onValueChange = { userSkillsInput = it },
                        label = { Text(if (userProfile?.role == "CREATOR") "Your Video Skills & Expertise" else "Your Business / Product Focus") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_matchmaker_skills_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Project Goals Input
                    OutlinedTextField(
                        value = projectGoalsInput,
                        onValueChange = { projectGoalsInput = it },
                        label = { Text("Your Project / Campaign Goals") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_matchmaker_goals_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MintAccent, focusedTextColor = WarmText, unfocusedTextColor = WarmText)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            scope.launch {
                                isMatching = true
                                matchError = null
                                successNotification = null
                                try {
                                    // Gather candidate list to filter
                                    val candidateList = if (targetRole == "CREATOR") creators else businesses
                                    val candidateString = candidateList.joinToString("\n\n") { c ->
                                        "ID: ${c.id}\nName: ${c.name}\nEmail: ${c.email}\nBio: ${c.bio}\nStyles: ${c.videoStyles}\nPricing/Budget: ${if (targetRole == "CREATOR") c.pricing else c.budgetRange}\nIndustry: ${c.industry}\nLocation: ${c.location}"
                                    }
                                    
                                    val prompt = """
                                        You are VideoMatch AI, an expert matchmaker agency tool.
                                        Find matches of type "$targetRole" for a user based on their skills and project goals:
                                        
                                        User Details:
                                        - User's Role: "${userProfile?.role ?: "CREATOR"}"
                                        - User's Skills & Core Expertise: "$userSkillsInput"
                                        - User's Project Goals & Objectives: "$projectGoalsInput"
                                        
                                        Precision Filter Criteria:
                                        - Target Industry / Niche: "$industryInput"
                                        - Target Budget / Price Range: "$budgetInput"
                                        - Target Location / City: "$locationInput"

                                        Here are the potential candidates currently in our database:
                                        $candidateString

                                        Match and rank these candidates based on the criteria. Synthesize the compatibility of their profiles with the user's skills and project goals!
                                        If there are fewer than 3 candidates in the database, you MUST also creatively generate 1 or 2 new, highly tailored matching synthetic profiles (give them unique IDs starting with "synthetic_") that would be absolute dream matches for these criteria, skills, and goals!

                                        Return a strict JSON array of objects. Do not write any explanations before or after the JSON.
                                        Each object in the array MUST contain exactly these keys:
                                        - "id": String (the candidate's ID, or "synthetic_xxxx" for generated ones)
                                        - "name": String (the candidate's Name)
                                        - "email": String (the candidate's Email)
                                        - "avatarUrl": String (candidate's avatar, use a nice Unsplash portrait URL if synthetic, e.g. https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80)
                                        - "matchScore": Int (from 0 to 100 representing compatibility)
                                        - "reasoning": String (why this is a strong match, mentioning specific industry/niche overlap and how they help achieve the specified project goals with their skills)
                                        - "keySynergies": Array of Strings (2-3 short bullets describing specific synergies, e.g. ["Shared Seattle base", "Budget perfectly aligned", "ASMR aesthetic synergy"])
                                        - "visualStyleReview": String (a short 1-sentence creative critique of how their style fits the brand)

                                        Ensure the output is valid, parsable JSON. No markdown wrappers. Just a raw JSON array.
                                    """.trimIndent()
                                    
                                    val request = com.example.data.remote.GenerateContentRequest(
                                        contents = listOf(com.example.data.remote.Content(parts = listOf(com.example.data.remote.Part(text = prompt)))),
                                        generationConfig = com.example.data.remote.GenerationConfig(
                                            responseType = "application/json" // Force JSON output format
                                        )
                                    )
                                    
                                    val response = com.example.data.remote.RetrofitClient.service.generateContent(
                                        model = "gemini-3.5-flash",
                                        apiKey = apiKey,
                                        request = request
                                    )
                                    
                                    val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                                    if (rawText != null) {
                                        val cleanedJson = cleanJsonString(rawText)
                                        val jsonArray = org.json.JSONArray(cleanedJson)
                                        val parsed = mutableListOf<MatchmakerResultData>()
                                        for (i in 0 until jsonArray.length()) {
                                            val obj = jsonArray.getJSONObject(i)
                                            val synergies = mutableListOf<String>()
                                            val synArray = obj.optJSONArray("keySynergies")
                                            if (synArray != null) {
                                                for (j in 0 until synArray.length()) {
                                                    synergies.add(synArray.getString(j))
                                                }
                                            }
                                            parsed.add(
                                                MatchmakerResultData(
                                                    id = obj.optString("id", "synthetic_${UUID.randomUUID().toString().take(6)}"),
                                                    name = obj.optString("name", "Dream Match"),
                                                    email = obj.optString("email", "collab@videomatch.ai"),
                                                    avatarUrl = obj.optString("avatarUrl", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80"),
                                                    matchScore = obj.optInt("matchScore", 90),
                                                    reasoning = obj.optString("reasoning", "A fantastic match for your creative requirements."),
                                                    keySynergies = synergies,
                                                    visualStyleReview = obj.optString("visualStyleReview", "The aesthetic style perfectly mirrors the desired pacing.")
                                                )
                                            )
                                        }
                                        // Sort by score descending
                                        matchResults = parsed.sortedByDescending { it.matchScore }
                                        if (matchResults.isEmpty()) {
                                            matchError = "No matches returned. Please try tweaking your criteria."
                                        }
                                    } else {
                                        matchError = "Received empty response from Gemini API."
                                    }
                                } catch (e: Exception) {
                                    matchError = "Matchmaking failed: ${e.message}"
                                    Log.e("MatchmakerDashboard", "Matchmaking error", e)
                                } finally {
                                    isMatching = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_matchmaker_search_button"),
                        enabled = !isMatching
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search and Match with Gemini AI", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isMatching) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MintAccent, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Gemini is cross-referencing video portfolios, style aesthetics, locations, and budget margins...",
                            fontSize = 13.sp,
                            color = WarmText,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        matchError?.let { err ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Error, contentDescription = "Error", tint = Color.Red)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(err, fontSize = 12.sp, color = Color.Red)
                    }
                }
            }
        }

        successNotification?.let { msg ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Success", tint = Color(0xFF10B981))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(msg, fontSize = 13.sp, color = Color(0xFF065F46), fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Proposals are legally stored under the 'Contracts' tab. Navigating there allows script creation or signature setup.",
                            fontSize = 11.sp,
                            color = Color(0xFF047857)
                        )
                    }
                }
            }
        }

        if (matchResults.isNotEmpty() && !isMatching) {
            item {
                Text(
                    text = "AI Match Recommendations (${matchResults.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmText,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(matchResults) { result ->
                var isExpanded by remember { mutableStateOf(false) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Avatar
                            AsyncImage(
                                model = result.avatarUrl.ifEmpty { "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80" },
                                contentDescription = result.name,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(result.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                Text(result.email, fontSize = 11.sp, color = GrayText)
                                Spacer(modifier = Modifier.height(4.dp))
                                if (result.id.startsWith("synthetic_")) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFEADDFF), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("AI SYNTHETIC PREVIEW", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                                    }
                                }
                            }
                            
                            // Match Score Circle
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFF3EDF7), CircleShape)
                                    .border(2.dp, if (result.matchScore >= 90) Color(0xFF10B981) else Color(0xFF6750A4), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${result.matchScore}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (result.matchScore >= 90) Color(0xFF047857) else Color(0xFF6750A4)
                                    )
                                    Text(
                                        text = "match",
                                        fontSize = 7.sp,
                                        color = GrayText
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Reasoning
                        Text(
                            text = result.reasoning,
                            fontSize = 12.sp,
                            color = WarmText,
                            lineHeight = 17.sp,
                            maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = if (isExpanded) "Read Less" else "Read Full Review",
                            fontSize = 11.sp,
                            color = MintAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { isExpanded = !isExpanded }
                        )

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            // Visual Style Review
                            Text("Aesthetic & Visual Style Fit:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                            Text(result.visualStyleReview, fontSize = 11.sp, color = WarmText, modifier = Modifier.padding(top = 2.dp))
                            
                            if (result.keySynergies.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Key Collaboration Synergies:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                                result.keySynergies.forEach { syn ->
                                    Row(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(4.dp).background(MintAccent, CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(syn, fontSize = 11.sp, color = WarmText)
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Action Button
                        Button(
                            onClick = {
                                // Create partnership collaboration
                                val cleanBudget = budgetInput.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 250.0
                                val clientName = userProfile?.name ?: "Sarah Jenkins (EcoBites)"
                                val clientBizName = if (userProfile?.role == "BUSINESS") clientName else result.name
                                val clientCreatorName = if (userProfile?.role == "CREATOR") clientName else result.name
                                val clientBizId = if (userProfile?.role == "BUSINESS") (userProfile?.id ?: "dev_user_123") else result.id
                                val clientCreatorId = if (userProfile?.role == "CREATOR") (userProfile?.id ?: "dev_user_123") else result.id

                                viewModel.proposeCustomCollaboration(
                                    briefTitle = "AI Match Campaign: $industryInput",
                                    businessId = clientBizId,
                                    businessName = clientBizName,
                                    creatorId = clientCreatorId,
                                    creatorName = clientCreatorName,
                                    paymentAmount = cleanBudget
                                )
                                successNotification = "Successfully initiated proposed collaboration with ${result.name}!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Propose Collaboration Partnership", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- CREATOR PROFILE SHOWCASE & VIDEO PORTFOLIO SIMULATOR ---

data class MockPortfolioItem(
    val title: String,
    val views: String,
    val engagementRate: String,
    val platform: String,
    val description: String,
    val mockThumbnailGradient: Brush
)

@Composable
fun CreatorProfileDetailView(
    creator: UserProfile,
    onBack: () -> Unit,
    viewModel: VideoMatchViewModel
) {
    var selectedVideoForSimulation by remember { mutableStateOf<MockPortfolioItem?>(null) }
    
    // Determine the detailed mock metrics based on creator ID
    val followersText = when (creator.id) {
        "creator_1" -> "150K TikTok • 85K Instagram"
        "creator_2" -> "210K Instagram • 65K TikTok"
        "creator_3" -> "320K YouTube • 120K Instagram"
        else -> "45K Followers"
    }
    
    val avgViews = when (creator.id) {
        "creator_1" -> "45K"
        "creator_2" -> "62K"
        "creator_3" -> "85K"
        else -> "12K"
    }
    
    val engagementRate = when (creator.id) {
        "creator_1" -> "8.2%"
        "creator_2" -> "11.4%"
        "creator_3" -> "6.9%"
        else -> "5.4%"
    }
    
    val ageDemographics = when (creator.id) {
        "creator_1" -> "18-24 (Gen Z) - 65%"
        "creator_2" -> "18-34 (Millennials & Gen Z) - 78%"
        "creator_3" -> "18-30 (Active Adults) - 72%"
        else -> "18-34 - 60%"
    }
    
    val pastWorks = when (creator.id) {
        "creator_1" -> listOf(
            MockPortfolioItem("Urban Techwear Unboxing", "254K", "9.4%", "TikTok", "Unboxing the latest techwear collection with dynamic cuts, custom street beats, and high contrast lighting transitions.", Brush.linearGradient(listOf(Color(0xFF8A2387), Color(0xFFE94057)))),
            MockPortfolioItem("Neon Street Transitions Vlog", "182K", "8.1%", "Instagram Reels", "Late night city walk styled as a premium cinematic transition vlog highlighting streetwear accessories.", Brush.linearGradient(listOf(Color(0xFFF27121), Color(0xFFE94057)))),
            MockPortfolioItem("Sleek Phone Stand Review", "94K", "7.2%", "TikTok", "Short unboxing of an aluminum mechanical phone stand showcasing functionality under macro lenses.", Brush.linearGradient(listOf(Color(0xFF3F2B96), Color(0xFFA8C0FF))))
        )
        "creator_2" -> listOf(
            MockPortfolioItem("ASMR Matcha Espresso Pour", "452K", "14.2%", "Instagram Reels", "Extremely cozy ASMR coffee setup, satisfying slow motion pours, and soft focus visual lighting.", Brush.linearGradient(listOf(Color(0xFFFF5F6D), Color(0xFFFFC371)))),
            MockPortfolioItem("Cozy Bakery Morning Routine", "194K", "10.8%", "TikTok", "Day-in-the-life filming of fresh morning pastries and specialty coffees with soothing voiceovers.", Brush.linearGradient(listOf(Color(0xFF11998E), Color(0xFF38EF7D)))),
            MockPortfolioItem("Seattle Coffee Shop Tour", "235K", "9.5%", "Instagram Reels", "Curated visual tour of Seattle's best hidden boutique specialty cafes, styled with local indie beats.", Brush.linearGradient(listOf(Color(0xFFFC5C7D), Color(0xFF6A82FB))))
        )
        "creator_3" -> listOf(
            MockPortfolioItem("Epic Mountain Run Promo", "1.2M", "8.5%", "YouTube Shorts", "Drone cinematics and epic workout montage promoting outdoor activewear with raw motivational audio.", Brush.linearGradient(listOf(Color(0xFF1F1C2C), Color(0xFF928DAB)))),
            MockPortfolioItem("Pre-Workout Motivation", "342K", "7.1%", "Instagram Reels", "High tempo gym montage using heavy sound design, dynamic speed ramping, and sharp contrast focus.", Brush.linearGradient(listOf(Color(0xFFFF007F), Color(0xFF7F00FF)))),
            MockPortfolioItem("Dumbbell Set Drone Cine-Shot", "518K", "6.0%", "YouTube Shorts", "Macro tracking of premium matte black dumbbell sets under moody studio lighting grids.", Brush.linearGradient(listOf(Color(0xFF00C9FF), Color(0xFF92FE9D))))
        )
        else -> listOf(
            MockPortfolioItem("Vertical Product Ad", "45K", "6.1%", "TikTok", "Generic local brand vertical product showcase.", Brush.linearGradient(listOf(Color(0xFF00C9FF), Color(0xFF92FE9D))))
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlate)
    ) {
        // Top app bar / Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = WarmText)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Creator Showcase Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
        }
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Bio & Profile Info
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = creator.avatarUrl,
                                contentDescription = creator.name,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MintAccent, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(creator.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                                Text(creator.location, fontSize = 12.sp, color = GrayText)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.People, contentDescription = "Followers", tint = MintAccent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(followersText, fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("About Creator", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(creator.bio, fontSize = 13.sp, color = WarmText, lineHeight = 18.sp)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Niche / Industry", fontSize = 11.sp, color = GrayText)
                                Text(creator.industry, fontSize = 13.sp, color = WarmText, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Starting Price", fontSize = 11.sp, color = GrayText)
                                Text(creator.pricing, fontSize = 14.sp, color = MintAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            
            // Performance Metrics Dashboard
            item {
                Text("Performance Metrics", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Avg Views
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Avg Views", fontSize = 11.sp, color = GrayText)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(avgViews, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            }
                            
                            // Engagement Rate
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Engagement", fontSize = 11.sp, color = GrayText)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(engagementRate, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmText)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Group, contentDescription = null, tint = MintAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Audience Demographics Fit", fontSize = 11.sp, color = GrayText)
                                Text(ageDemographics, fontSize = 13.sp, color = WarmText, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            
            // Creator Expertise & Skills Component
            item {
                Text("Creator Expertise & Skills", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("creator_expertise_section")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Primary Niche: ${creator.industry}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Split videoStyles into nice stylish tags
                        val stylesList = creator.videoStyles.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(stylesList) { style ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(IndigoAccent.copy(alpha = 0.15f))
                                        .border(1.dp, IndigoAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = MintAccent, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(style, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MintAccent)
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Let's add some default nice tags for tech/creative tools to match style requirements
                        val tools = listOf("Sony FX3 Cinema", "Premiere Pro", "CapCut Pro", "Wireless GO II Mic")
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(tools) { tool ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(WarmText.copy(alpha = 0.05f))
                                        .border(1.dp, GrayText.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Handyman, contentDescription = null, tint = GrayText, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(tool, fontSize = 11.sp, color = WarmText)
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Additional Expertise Bullet points
                        Text("Creative Specialties:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WarmText)
                        Spacer(modifier = Modifier.height(6.dp))
                        val specialties = listOf(
                            "Hook Strategy: Leverages first 3-seconds with high-contrast macro cuts & satisfying ASMR transitions.",
                            "Voiceover & Narrative: Writes conversational, high-converting voiceover scripts tailored to target audience demographics.",
                            "Native Lighting: Professional multi-point studio grid and cinematic neon grading for premium product showcases."
                        )
                        specialties.forEach { spec ->
                            Row(
                                modifier = Modifier.padding(bottom = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MintAccent, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(spec, fontSize = 11.sp, color = WarmText, lineHeight = 15.sp)
                            }
                        }
                    }
                }
            }
            
            // Collaboration Preferences Component
            item {
                Text("Collaboration Preferences", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("creator_collab_preferences_section")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Preferred Engagement Guidelines:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintAccent
                        )
                        
                        // Item 1: Platforms
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Preferred Platforms", fontSize = 10.sp, color = GrayText)
                                Text("TikTok, Instagram Reels, YouTube Shorts", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                            }
                        }
                        
                        // Item 2: Budget Preference
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Ideal Project Budget Range", fontSize = 10.sp, color = GrayText)
                                val startingAt = creator.pricing
                                Text("Starting from $startingAt up to $1,500/campaign", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                            }
                        }

                        // Item 3: Content Format Preference
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Category, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Preferred Content Formats", fontSize = 10.sp, color = GrayText)
                                Text("Unboxings, Aesthetic Vlogs, Voiceovers, Local Tours", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                            }
                        }

                        // Item 4: Workflow Style / Response Speed
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Communication & Typical Turnaround", fontSize = 10.sp, color = GrayText)
                                Text("Replies within 24 hours. Turnaround in 3-5 business days.", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                            }
                        }

                        // Item 5: Shipping/Travel Preference
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = MintAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Shipment & Remote Setup", fontSize = 10.sp, color = GrayText)
                                Text("Accepts physical product shipments. Remote friendly.", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WarmText)
                            }
                        }
                    }
                }
            }
            
            // Portfolio & Past Video Work Showcase
            item {
                Text("Past Video Work Portfolio", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WarmText)
                Text("Tap any item to launch the vertical video player simulator", fontSize = 11.sp, color = GrayText)
            }
            
            items(pastWorks) { work ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .clickable { selectedVideoForSimulation = work }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Custom visual thumbnail gradient to represent a polished video cover
                        Box(
                            modifier = Modifier
                                .size(70.dp, 100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(work.mockThumbnailGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play Icon", tint = Color.White, modifier = Modifier.size(28.dp))
                                Text("PLAY", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when (work.platform) {
                                                "TikTok" -> Color(0xFF1D1B20)
                                                "Instagram Reels" -> Color(0xFFE1306C)
                                                else -> Color(0xFFFF0000)
                                            }
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(work.platform, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(work.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = WarmText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(work.description, fontSize = 11.sp, color = GrayText, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Visibility, contentDescription = "Views", tint = GrayText, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(work.views, fontSize = 11.sp, color = GrayText)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Engagement", tint = GrayText, modifier = Modifier.size(11.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(work.engagementRate, fontSize = 11.sp, color = GrayText)
                                }
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
    
    // Show vertical video player simulation dialog when selected
    selectedVideoForSimulation?.let { video ->
        VideoPlayerSimulatorDialog(
            video = video,
            creatorName = creator.name,
            creatorAvatarUrl = creator.avatarUrl,
            onDismiss = { selectedVideoForSimulation = null }
        )
    }
}

@Composable
fun VideoPlayerSimulatorDialog(
    video: MockPortfolioItem,
    creatorName: String,
    creatorAvatarUrl: String,
    onDismiss: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0f) }
    var likeCount by remember { mutableStateOf(1420) }
    var isLiked by remember { mutableStateOf(false) }
    
    // Simulate playback progress
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying) {
                kotlinx.coroutines.delay(100)
                progress += 0.01f
                if (progress >= 1f) {
                    progress = 0f // Loop
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss
    ) {
        Surface(
            modifier = Modifier
                .width(320.dp)
                .height(560.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background video placeholder gradient simulating motion
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(video.mockThumbnailGradient)
                        .clickable { isPlaying = !isPlaying }
                ) {
                    // Play icon overlay when paused
                    if (!isPlaying) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .align(Alignment.Center)
                                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White, modifier = Modifier.size(36.dp))
                        }
                    }
                }

                // Close Button at top-right
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Player", tint = Color.White)
                }

                // Top Platform Label
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (video.platform == "TikTok") Icons.Filled.Movie else Icons.Filled.PhotoCamera,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Evaluating ${video.platform} Campaign Work",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Bottom Left Overlay (Creator Info & Video Info)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 24.dp, start = 16.dp, end = 64.dp)
                        .fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = creatorAvatarUrl,
                            contentDescription = creatorName,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color.White, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "@${creatorName.substringBefore(" ").lowercase()}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = video.title,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = video.description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    // Music tag
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, contentDescription = "Sound", tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Original Sound - @${creatorName.substringBefore(" ").lowercase()}",
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right Hand Side Overlay Actions (Like, Comment, Share, Sound Disc)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 32.dp, end = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Like Action
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                if (isLiked) {
                                    isLiked = false
                                    likeCount--
                                } else {
                                    isLiked = true
                                    likeCount++
                                }
                            },
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) Color.Red else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "$likeCount",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Comments Icon & Counter
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Comment, contentDescription = "Comments", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Text(
                            text = "142",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Share Icon
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {},
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Text(
                            text = "Share",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Audio Disc spinning animation mockup
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Black, CircleShape)
                            .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(MintAccent, CircleShape)
                        )
                    }
                }

                // Playback timeline progress bar at the very bottom
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter),
                    color = MintAccent,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
fun CollaborationMetricsDashboard(requests: List<CollaborationRequest>) {
    val total = requests.size
    val pending = requests.count { it.status == "PENDING" }
    val accepted = requests.count { it.status == "ACCEPTED" }
    val declined = requests.count { it.status == "DECLINED" }
    
    val responseRate = if (total > 0) {
        ((accepted + declined).toFloat() / total * 100).toInt()
    } else {
        100
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("metrics_dashboard_card"),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Collaboration Dashboard",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmText
                    )
                    Text(
                        text = "Real-time proposal response rates & metrics",
                        fontSize = 11.sp,
                        color = GrayText
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MintAccent.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Active",
                        fontSize = 11.sp,
                        color = MintAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(90.dp)
                            .drawBehind {
                                val canvasSize = this.size
                                val strokeWidth = 10.dp.toPx()
                                drawCircle(
                                    color = Color(0xFFCAC4D0).copy(alpha = 0.2f),
                                    radius = minOf(canvasSize.width, canvasSize.height) / 2f,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = strokeWidth,
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                                val sweepAngle = (responseRate.toFloat() / 100f) * 360f
                                drawArc(
                                    color = MintAccent,
                                    startAngle = -90f,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = strokeWidth,
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                            }
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$responseRate%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmText
                        )
                        Text(
                            text = "Response Rate",
                            fontSize = 8.sp,
                            color = GrayText,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBar(label = "Accepted", count = accepted, total = total, color = MintAccent)
                    MetricBar(label = "Declined", count = declined, total = total, color = Color(0xFFE57373))
                    MetricBar(label = "Pending", count = pending, total = total, color = Color(0xFFFFB74D))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCounter(modifier = Modifier.weight(1f), label = "Total", count = total, subtext = "Proposals")
                StatCounter(modifier = Modifier.weight(1f), label = "Accepted", count = accepted, subtext = "Agreed")
                StatCounter(modifier = Modifier.weight(1f), label = "Pending", count = pending, subtext = "Awaiting")
            }
        }
    }
}

@Composable
fun MetricBar(label: String, count: Int, total: Int, color: Color) {
    val fraction = if (total > 0) count.toFloat() / total else 0f
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = WarmText)
            Text("$count/$total", fontSize = 11.sp, color = GrayText)
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFCAC4D0).copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun StatCounter(modifier: Modifier = Modifier, label: String, count: Int, subtext: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkSlate.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = count.toString(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtext, fontSize = 8.sp, color = GrayText)
        }
    }
}

@Composable
fun TrendsDiscoveryView(apiKey: String, location: String?) {
    var searchQuery by remember { mutableStateOf("") }
    var searchResponse by remember { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var webQueries by remember { mutableStateOf<List<String>>(emptyList()) }
    var webSources by remember { mutableStateOf<List<com.example.data.remote.WebSource>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val localCity = location ?: "your area"

    val suggestions = listOf(
        "Trending UGC TikTok topics right now",
        "Local business collaboration opportunities in $localCity",
        "Viral vertical video styles and sounds this week",
        "Content marketing ideas for local cafes & restaurants"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.TrendingUp,
                        contentDescription = "Trending Search",
                        tint = MintAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Google-Grounded Trends Explorer",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmText
                        )
                        Text(
                            text = "Discover real-time viral trends & brand collabs via Google Search",
                            fontSize = 11.sp,
                            color = GrayText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search local collabs, viral niches, trending video topics...", fontSize = 13.sp, color = GrayText) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_trends_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WarmText,
                        unfocusedTextColor = WarmText,
                        focusedBorderColor = MintAccent,
                        unfocusedBorderColor = Color(0xFFCAC4D0).copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            scope.launch {
                                isSearching = true
                                searchResponse = null
                                webQueries = emptyList()
                                webSources = emptyList()
                                try {
                                    val prompt = """
                                        You are TrendsMatch AI, a live trend research agent powered by real-time Google Search grounding.
                                        Provide highly actionable content topic suggestions or localized collaboration opportunities for creators and businesses based on this user query: "$searchQuery"
                                        Include specific recent trends, platform analysis, and concrete ideas.
                                    """.trimIndent()
                                    
                                    val request = com.example.data.remote.GenerateContentRequest(
                                        contents = listOf(com.example.data.remote.Content(parts = listOf(com.example.data.remote.Part(text = prompt)))),
                                        tools = listOf(com.example.data.remote.Tool(googleSearch = com.example.data.remote.GoogleSearch())) // Enable Google search grounding
                                    )
                                    
                                    val response = com.example.data.remote.RetrofitClient.service.generateContent(
                                        model = "gemini-3.5-flash",
                                        apiKey = apiKey,
                                        request = request
                                    )
                                    
                                    val resultText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                                    searchResponse = resultText ?: "No search grounding results returned."
                                    
                                    val metadata = response.candidates?.firstOrNull()?.groundingMetadata
                                    webQueries = metadata?.webSearchQueries ?: emptyList()
                                    webSources = metadata?.groundingChunks?.mapNotNull { it.web } ?: emptyList()
                                    
                                } catch (e: Exception) {
                                    searchResponse = "Failed to run Google Grounded Search: ${e.message}"
                                } finally {
                                    isSearching = false
                                }
                            }
                        }
                    },
                    enabled = searchQuery.isNotBlank() && !isSearching,
                    colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("google_trends_search_button")
                ) {
                    if (isSearching) {
                        CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Grounding with Google Search...", color = Color.Black, fontSize = 13.sp)
                    } else {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = "Search", tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search Live Trends", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Suggestions Box
        if (!isSearching && searchResponse == null) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Suggested Trend & Collab Queries:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = WarmText,
                    modifier = Modifier.padding(start = 4.dp)
                )
                
                suggestions.forEach { suggestion ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { searchQuery = suggestion }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Suggestion",
                                tint = MintAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = suggestion,
                                fontSize = 12.sp,
                                color = WarmText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Results Box
        searchResponse?.let { response ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSlate)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Queries grounded
                if (webQueries.isNotEmpty()) {
                    item {
                        Column {
                            Text("Google Search Queries executed:", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                webQueries.forEach { q ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DarkSlate)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = q, fontSize = 10.sp, color = MintAccent)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = DarkSlate, thickness = 1.dp)
                    }
                }

                // Grounded text
                item {
                    Text(
                        text = response,
                        fontSize = 13.sp,
                        color = WarmText,
                        lineHeight = 19.sp
                    )
                }

                // Sources
                if (webSources.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = DarkSlate, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Live Google Search References:", fontSize = 11.sp, color = GrayText, fontWeight = FontWeight.Bold)
                    }
                    
                    items(webSources) { source ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSlate),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = source.title ?: "Untitled Web Source",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MintAccent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = source.uri ?: "",
                                    fontSize = 10.sp,
                                    color = GrayText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationPanel(
    notifications: List<CollabNotification>,
    onClose: () -> Unit,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .border(1.dp, MintAccent.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSlate),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = "Alerts",
                        tint = MintAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Collaboration Alerts",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D192B)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = onClear) {
                            Text("Clear All", color = GrayText, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF1D192B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.DoneAll,
                        contentDescription = "All Caught Up",
                        tint = GrayText,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "All caught up!",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1D192B)
                    )
                    Text(
                        text = "You will receive real-time alerts when collaboration status changes.",
                        fontSize = 11.sp,
                        color = GrayText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                Box(modifier = Modifier.heightIn(max = 220.dp)) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        notifications.forEach { notif ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DarkSlate.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notif.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MintAccent
                                    )
                                    val timeDiff = System.currentTimeMillis() - notif.timestamp
                                    val timeStr = when {
                                        timeDiff < 60000 -> "Just now"
                                        timeDiff < 3600000 -> "${timeDiff / 60000}m ago"
                                        else -> "${timeDiff / 3600000}h ago"
                                    }
                                    Text(
                                        text = timeStr,
                                        fontSize = 10.sp,
                                        color = GrayText
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = notif.message,
                                    fontSize = 12.sp,
                                    color = Color(0xFF1D192B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CollaborationFilterBar(
    selectedNiche: String,
    onNicheSelected: (String) -> Unit,
    selectedPlatform: String,
    onPlatformSelected: (String) -> Unit,
    selectedUrgency: String,
    onUrgencySelected: (String) -> Unit,
    sortByUrgency: Boolean,
    onSortByUrgencyChanged: (Boolean) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = "Filters",
                        tint = MintAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Filter & Sort Collaboration Feed",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D192B)
                    )
                    
                    // Show small badge count of active filters
                    var activeFilterCount = 0
                    if (selectedNiche != "All") activeFilterCount++
                    if (selectedPlatform != "All") activeFilterCount++
                    if (selectedUrgency != "All") activeFilterCount++
                    if (sortByUrgency) activeFilterCount++
                    
                    if (activeFilterCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MintAccent)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = activeFilterCount.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = Color(0xFF1D192B),
                    modifier = Modifier.size(18.dp)
                )
            }
            
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    // NICHE FILTER
                    Text("Niche / Style", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GrayText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "TikTok UGC", "Aesthetic Vlogs", "Epic Promos", "Talking Head", "ASMR/Cinematic").forEach { niche ->
                            FilterChip(
                                selected = selectedNiche == niche,
                                onClick = { onNicheSelected(niche) },
                                label = { Text(niche, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MintAccent,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSlate,
                                    labelColor = Color(0xFF1D192B)
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // PLATFORM FILTER
                    Text("Project Type / Platform", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GrayText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "TikTok", "Instagram Reels", "YouTube Shorts").forEach { platform ->
                            FilterChip(
                                selected = selectedPlatform == platform,
                                onClick = { onPlatformSelected(platform) },
                                label = { Text(platform, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MintAccent,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSlate,
                                    labelColor = Color(0xFF1D192B)
                                )
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // URGENCY FILTER & SORT ROW
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Urgency Level", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GrayText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("All", "High", "Medium", "Low").forEach { urgency ->
                                    val color = when (urgency) {
                                        "High" -> Color(0xFFE57373)
                                        "Medium" -> Color(0xFFFFB74D)
                                        "Low" -> Color(0xFF81C784)
                                        else -> Color(0xFF1D192B)
                                    }
                                    FilterChip(
                                        selected = selectedUrgency == urgency,
                                        onClick = { onUrgencySelected(urgency) },
                                        label = { 
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (urgency != "All") {
                                                    Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
                                                }
                                                Text(urgency, fontSize = 11.sp)
                                            }
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MintAccent,
                                            selectedLabelColor = Color.White,
                                            containerColor = DarkSlate,
                                            labelColor = Color(0xFF1D192B)
                                        )
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        // Sort by Urgency Toggle Button!
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Sorting", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GrayText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { onSortByUrgencyChanged(!sortByUrgency) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sortByUrgency) MintAccent else DarkSlate,
                                    contentColor = if (sortByUrgency) Color.White else Color(0xFF1D192B)
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.height(32.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (sortByUrgency) Icons.Filled.TrendingUp else Icons.Filled.CalendarToday,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (sortByUrgency) "Urgent First" else "Date Sorted",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatIcsDateTime(dateStr: String, timeStr: String, offsetMinutes: Int = 0): String {
    val fullStr = "$dateStr $timeStr"
    val sdfIn = java.text.SimpleDateFormat("MMM dd, yyyy h:mm a", java.util.Locale.US)
    val calendar = java.util.Calendar.getInstance()
    try {
        val date = sdfIn.parse(fullStr)
        if (date != null) {
            calendar.time = date
        }
    } catch (e: Exception) {
        // Fallback
    }
    if (offsetMinutes != 0) {
        calendar.add(java.util.Calendar.MINUTE, offsetMinutes)
    }
    val sdfOut = java.text.SimpleDateFormat("yyyyMMdd'T'HHmmss", java.util.Locale.US)
    return sdfOut.format(calendar.time)
}

fun exportMeetingToIcs(context: android.content.Context, slot: MeetingSlot) {
    val startStr = formatIcsDateTime(slot.dateStr, slot.timeStr)
    val endStr = formatIcsDateTime(slot.dateStr, slot.timeStr, slot.durationMinutes)
    val stampStr = java.text.SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", java.util.Locale.US).format(java.util.Date())
    val icsString = """
        BEGIN:VCALENDAR
        VERSION:2.0
        PRODID:-//VideoMatch//MeetingScheduler//EN
        CALSCALE:GREGORIAN
        METHOD:PUBLISH
        BEGIN:VEVENT
        UID:${slot.id}
        DTSTAMP:$stampStr
        DTSTART:$startStr
        DTEND:$endStr
        SUMMARY:${slot.title}
        DESCRIPTION:Proposed by: ${slot.hostName}\nAttendee: ${slot.attendeeName}\nNotes: ${slot.notes}
        STATUS:CONFIRMED
        END:VEVENT
        END:VCALENDAR
    """.trimIndent()

    try {
        val file = java.io.File(context.cacheDir, "meeting_${slot.id}.ics")
        file.writeText(icsString)
        
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/calendar"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Calendar Invite: ${slot.title}")
            putExtra(android.content.Intent.EXTRA_TEXT, "Here is the calendar invite for our meeting: ${slot.title}")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share Calendar Invite"))
    } catch (e: Exception) {
        // Fallback: Share as plain text
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, icsString)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share Calendar Invite"))
    }
}

@Composable
fun MeetingSchedulingTabContent(
    viewModel: VideoMatchViewModel,
    collab: Collaboration
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val meetingSlots by viewModel.selectedCollabMeetingSlots.collectAsState()
    val currentProfile = userProfile ?: return

    var showProposeForm by remember { mutableStateOf(false) }

    // Form inputs
    var title by remember { mutableStateOf("Campaign Alignment Meeting") }
    var dateStr by remember { mutableStateOf("Jul 16, 2026") }
    var timeStr by remember { mutableStateOf("10:00 AM") }
    var durationMinutes by remember { mutableStateOf(30) }
    var notes by remember { mutableStateOf("Let's align on target platform aesthetic and script flow.") }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Scheduler Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MintAccent.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MintAccent,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Meeting Scheduler",
                        fontWeight = FontWeight.Bold,
                        color = WarmText,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Schedule aligning calls, video reviews, or creative brainstorming directly.",
                        color = GrayText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Action Buttons: Propose a Slot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Proposed Availability Slots",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = WarmText
            )
            
            Button(
                onClick = { showProposeForm = !showProposeForm },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showProposeForm) GrayText else MintAccent,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(36.dp).testTag("toggle_propose_form_button")
            ) {
                Icon(
                    imageVector = if (showProposeForm) Icons.Filled.Close else Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (showProposeForm) "Close Form" else "Propose Slot",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Success / Feedback Message Banner
        feedbackMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        color = Color(0xFF2E7D32),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { feedbackMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Propose Form Card
        if (showProposeForm) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MintAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Propose a Meeting Slot",
                        fontWeight = FontWeight.Bold,
                        color = WarmText,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Meeting Title") },
                        modifier = Modifier.fillMaxWidth().testTag("propose_title_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintAccent,
                            unfocusedBorderColor = Color(0xFFCAC4D0)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = dateStr,
                            onValueChange = { dateStr = it },
                            label = { Text("Date") },
                            modifier = Modifier.weight(1f).testTag("propose_date_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintAccent,
                                unfocusedBorderColor = Color(0xFFCAC4D0)
                            )
                        )
                        OutlinedTextField(
                            value = timeStr,
                            onValueChange = { timeStr = it },
                            label = { Text("Time") },
                            modifier = Modifier.weight(1f).testTag("propose_time_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintAccent,
                                unfocusedBorderColor = Color(0xFFCAC4D0)
                            )
                        )
                    }

                    // Date Helper Quick-Click Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Today", "Tomorrow", "Next Monday").forEach { helper ->
                            Button(
                                onClick = {
                                    dateStr = when(helper) {
                                        "Today" -> "Jul 15, 2026"
                                        "Tomorrow" -> "Jul 16, 2026"
                                        else -> "Jul 20, 2026"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF3EDF7),
                                    contentColor = WarmText
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(helper, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    // Duration Selection
                    Column {
                        Text("Duration (Minutes)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GrayText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(15, 30, 45, 60).forEach { dur ->
                                val isSelected = durationMinutes == dur
                                Button(
                                    onClick = { durationMinutes = dur },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) MintAccent else Color(0xFFF3EDF7),
                                        contentColor = if (isSelected) Color.White else WarmText
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("${dur}m", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Agenda / Notes") },
                        modifier = Modifier.fillMaxWidth().testTag("propose_notes_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintAccent,
                            unfocusedBorderColor = Color(0xFFCAC4D0)
                        )
                    )

                    Button(
                        onClick = {
                            viewModel.proposeMeetingSlot(
                                collabId = collab.id,
                                title = title,
                                dateStr = dateStr,
                                timeStr = timeStr,
                                duration = durationMinutes,
                                notes = notes
                            )
                            feedbackMessage = "Successfully proposed slot: '$title' on $dateStr at $timeStr!"
                            showProposeForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_proposal_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Propose Availability Slot", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Slots List
        if (meetingSlots.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null,
                        tint = GrayText.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No proposed slots found",
                        fontWeight = FontWeight.Medium,
                        color = GrayText,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Click 'Propose Slot' above to create meeting choices.",
                        color = GrayText.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                meetingSlots.forEach { slot ->
                    val isHost = slot.hostId == currentProfile.id
                    val isBooked = slot.status == "BOOKED"

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBooked) Color(0xFFF3EDF7) else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isBooked) 1.5.dp else 1.dp,
                                color = if (isBooked) MintAccent.copy(alpha = 0.5f) else Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Slot Header: Status Badge & Title
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isBooked) MintAccent.copy(alpha = 0.15f) else Color(0xFFE8F5E9)
                                    ),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isBooked) "CONFIRMED MEETING" else "AVAILABLE SLOT",
                                        color = if (isBooked) MintAccent else Color(0xFF2E7D32),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                if (isHost || isBooked) {
                                    IconButton(
                                        onClick = {
                                            viewModel.deleteMeetingSlot(slot.id, collab.id)
                                            feedbackMessage = "Removed slot: '${slot.title}'"
                                        },
                                        modifier = Modifier.size(28.dp).testTag("delete_slot_button_${slot.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Remove Slot",
                                            tint = Color.Red.copy(alpha = 0.8f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = slot.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = WarmText
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Date / Time info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarToday,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(slot.dateStr, fontSize = 12.sp, color = WarmText, fontWeight = FontWeight.Medium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        tint = MintAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${slot.timeStr} (${slot.durationMinutes} mins)", fontSize = 12.sp, color = WarmText, fontWeight = FontWeight.Medium)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Participants & Notes
                            Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Proposed by: ${slot.hostName}",
                                        fontSize = 11.sp,
                                        color = GrayText
                                    )
                                    if (isBooked) {
                                        Text(
                                            text = "Attendee: ${slot.attendeeName}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MintAccent
                                        )
                                    }
                                }
                            }

                            if (slot.notes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Notes: ${slot.notes}",
                                    fontSize = 11.sp,
                                    color = GrayText,
                                    style = TextStyle(fontFamily = FontFamily.SansSerif)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Conditional Interaction Buttons (48dp target standard)
                            if (!isBooked) {
                                if (!isHost) {
                                    Button(
                                        onClick = {
                                            viewModel.bookMeetingSlot(slot)
                                            feedbackMessage = "Booked slot: '${slot.title}' for ${slot.dateStr} at ${slot.timeStr}!"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("book_slot_button_${slot.id}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.Check, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Book Slot", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Text(
                                        text = "Awaiting bookings from partner.",
                                        fontSize = 11.sp,
                                        color = GrayText,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                // Real-world simulation: Join Meeting button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            feedbackMessage = "Simulating call client setup... Initializing secured video channel for ${slot.title}."
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D1B20)),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("join_call_button_${slot.id}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.VideoCall, contentDescription = null, tint = Color.Green)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Join Call", fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    val context = androidx.compose.ui.platform.LocalContext.current
                                    Button(
                                        onClick = {
                                            exportMeetingToIcs(context, slot)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MintAccent),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("export_ics_button_${slot.id}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Filled.CalendarToday, contentDescription = null, tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Export ICS", fontWeight = FontWeight.Bold, color = Color.White)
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

