package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import cafe.adriel.voyager.navigator.LocalNavigator

@Composable
fun StudentDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            Text("Active Pass Ticket", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            ActivePassTicketWidget()
            Spacer(modifier = Modifier.height(32.dp))
        }
        item {
            Text("Quick Actions", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallActionCard(Modifier.weight(1f), "Regular Pass", Icons.Outlined.Send) {
                    navigator.push(ApplyPassScreenNode("Regular Gate Pass"))
                }
                SmallActionCard(Modifier.weight(1f), "Inter-Campus", Icons.Outlined.Refresh) {
                    navigator.push(ApplyPassScreenNode("Inter-Campus Pass"))
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Passes", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    "View All →",
                    color = ThemeLogoBlue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { navigator.push(GatePassListScreenNode("self")) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            // Placeholder items — will be replaced with real data in Phase 5
            ActionListItem("Home Visit Pass", Icons.Outlined.Home, ThemeLogoBlue)
            ActionListItem("Medical Leave", Icons.Outlined.CheckCircle, ThemeLogoBlue)
        }
    }
}

@Composable
fun FacultyDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    var selectedTab by remember { mutableStateOf("Gate Pass") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            SegmentedToggle(
                options = listOf("Gate Pass", "Visitors"),
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            // Stats Row
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedTab == "Gate Pass") {
                    StatBox(Modifier.weight(1f), "12", "Pending Passes", ThemeGoldenOrange)
                    StatBox(Modifier.weight(1f), "45", "Approved", ThemeLightGreen)
                } else {
                    StatBox(Modifier.weight(1f), "5", "Expected Visitors", ThemeDarkBlue)
                    StatBox(Modifier.weight(1f), "2", "Checked-in", ThemeLightGreen)
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (selectedTab == "Gate Pass") "Pending Pass Approvals" else "Visitor Appointments", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (selectedTab == "Gate Pass") {
                    Text(
                        "View All →",
                        color = ThemeLogoBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { navigator.push(GatePassListScreenNode("recent")) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (selectedTab == "Gate Pass") {
                PendingApprovalCard("Ravi Kumar", "Home Visit", "Going home for diwali")
                PendingApprovalCard("Anjali Singh", "Medical", "Fever and cold")
                PendingApprovalCard("Rahul Verma", "Local", "Market visit")
            } else {
                ActionListItem("Mr. Rakesh (Meeting with you)", Icons.Outlined.Person, ThemeLogoBlue)
                ActionListItem("Parent of Amit (Sem 3)", Icons.Outlined.AccountCircle, ThemeLogoBlue)
            }
        }
    }
}

@Composable
fun HodDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    var selectedTab by remember { mutableStateOf("Gate Pass") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            SegmentedToggle(
                options = listOf("Gate Pass", "Visitors"),
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedTab == "Gate Pass") {
                    StatBox(Modifier.weight(1f), "24", "Pending Passes", ThemeGoldenOrange)
                    StatBox(Modifier.weight(1f), "130", "Total Passes", ThemeLogoBlue)
                } else {
                    StatBox(Modifier.weight(1f), "8", "Expected Visitors", ThemeDarkBlue)
                    StatBox(Modifier.weight(1f), "2", "Checked-in", ThemeLightGreen)
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (selectedTab == "Gate Pass") "Department Approvals" else "Visitor Appointments", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (selectedTab == "Gate Pass") {
                    Text(
                        "View All →",
                        color = ThemeLogoBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { navigator.push(GatePassListScreenNode("recent")) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (selectedTab == "Gate Pass") {
                PendingApprovalCard("Sumit Patel", "Home Visit", "Family function")
                PendingApprovalCard("Neha Sharma", "Medical", "Doctor appointment")
            } else {
                ActionListItem("Mr. Rakesh (Meeting with HOD)", Icons.Outlined.Person, ThemeLogoBlue)
                ActionListItem("Parent of Amit (Sem 3)", Icons.Outlined.AccountCircle, ThemeLogoBlue)
            }
        }
    }
}

@Composable
fun SecurityDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    var selectedTab by remember { mutableStateOf("Gate Pass") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            SegmentedToggle(
                options = listOf("Gate Pass", "Visitors"),
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            if (selectedTab == "Gate Pass") {
                // Big Scanner Button for Gate Pass
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clickable { navigator.push(ScannerScreenNode()) },
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = ThemeLogoBlue,
                    elevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = "Scan", tint = Color.White, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("SCAN GATE PASS QR", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            } else {
                // Big Button for Visitor Entry
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clickable { navigator.push(VisitorEntryScreenNode()) },
                    shape = RoundedCornerShape(24.dp),
                    backgroundColor = ThemeLightGreen,
                    elevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = "Visitor", tint = Color.White, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("NEW VISITOR ENTRY", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedTab == "Gate Pass") {
                    StatBox(Modifier.weight(1f), "142", "Inside", ThemeDarkBlue)
                    StatBox(Modifier.weight(1f), "5", "Alerts", ThemeGoldenOrange)
                } else {
                    StatBox(Modifier.weight(1f), "30", "Visitors", ThemeLightGreen)
                    StatBox(Modifier.weight(1f), "12", "Exited", ThemeDarkBlue)
                }
            }
        }
        item {
            Text(if (selectedTab == "Gate Pass") "Gate Pass Live Feed" else "Visitor Live Feed", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            if (selectedTab == "Gate Pass") {
                LiveFeedItem("Amit Kumar", "Student - Out", "10:45 AM")
                LiveFeedItem("Ritu Yadav", "Student - In", "10:15 AM")
            } else {
                LiveFeedItem("Mr. Sharma", "Visitor - In", "10:30 AM")
                LiveFeedItem("Amazon Delivery", "Visitor - Out", "09:45 AM")
            }
        }
    }
}

@Composable
fun ReceptionDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox(Modifier.weight(1f), "45", "Visitors", ThemeDarkBlue)
                StatBox(Modifier.weight(1f), "10", "Hosts", ThemeLightGreen)
            }
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clickable { navigator.push(VisitorEntryScreenNode()) },
                shape = RoundedCornerShape(16.dp),
                backgroundColor = ThemeLightGreen,
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.AddCircle, contentDescription = "New", tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("New Walk-in Visitor", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
        item {
            Text("Today's Appointments", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            ActionListItem("Mr. Rakesh (Meeting with HR)", Icons.Outlined.Person, ThemeLogoBlue)
            ActionListItem("Amazon Delivery", Icons.Outlined.ShoppingCart, ThemeLogoBlue)
        }
    }
}

@Composable
fun PrincipalDashboardBody() {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    var selectedTab by remember { mutableStateOf("Gate Pass") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            SegmentedToggle(
                options = listOf("Gate Pass", "Visitors"),
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedTab == "Gate Pass") {
                    StatBox(Modifier.weight(1f), "240", "Total Out", ThemeLogoBlue)
                    StatBox(Modifier.weight(1f), "12", "Pending", ThemeGoldenOrange)
                } else {
                    StatBox(Modifier.weight(1f), "18", "Expected Visitors", ThemeDarkBlue)
                    StatBox(Modifier.weight(1f), "3", "Pending Approval", ThemeGoldenOrange)
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (selectedTab == "Gate Pass") "System Alerts & Pending Passes" else "Visitor Appointments & Alerts", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (selectedTab == "Gate Pass") {
                    Text(
                        "View All →",
                        color = ThemeLogoBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { navigator.push(GatePassListScreenNode("recent")) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (selectedTab == "Gate Pass") {
                AlertCard("Overstay Alert", "3 students have not returned on time.")
                Spacer(modifier = Modifier.height(12.dp))
                PendingApprovalCard("Sumit Patel", "Home Visit", "Urgent family matter")
            } else {
                AlertCard("High Volume", "Gate 1 is experiencing high visitor volume.")
                Spacer(modifier = Modifier.height(12.dp))
                ActionListItem("Mr. Rakesh (Meeting with Principal)", Icons.Outlined.Person, ThemeLogoBlue)
            }
        }
    }
}

@Composable
fun AdminDashboardBody() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 120.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatBox(Modifier.weight(1f), "124", "Users", ThemeDarkBlue)
                StatBox(Modifier.weight(1f), "99%", "Uptime", ThemeLightGreen)
                StatBox(Modifier.weight(1f), "12", "Batches", ThemeGoldenOrange)
            }
        }
        item {
            Text("Quick Actions", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallActionCard(Modifier.weight(1f), "User Mgmt", Icons.Outlined.Person)
                SmallActionCard(Modifier.weight(1f), "Batches", Icons.Outlined.DateRange)
                SmallActionCard(Modifier.weight(1f), "Campus", Icons.Outlined.LocationOn)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
        item {
            Text("System Logs", color = Color(0xFF1C1F2E), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            LiveFeedItem("System", "Database backup completed", "2 mins ago")
            LiveFeedItem("Admin", "Added new faculty account", "1 hour ago")
        }
    }
}

// --- WIDGETS ---

@Composable
fun SegmentedToggle(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(8.dp),
        backgroundColor = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, ThemeLogoBlue),
        elevation = 0.dp
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                val bgColor = if (isSelected) ThemeLogoBlue else Color.White
                val textColor = if (isSelected) Color.White else ThemeLogoBlue
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(bgColor)
                        .clickable { onSelect(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(option, color = textColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun ActivePassTicketWidget() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = Color.White,
        elevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, ThemeLightGreen.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ThemeLightGreen.copy(alpha = 0.1f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ACTIVE PASS", color = ThemeLightGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = ThemeLightGreen)
            }
            // Body
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                // Dummy QR Code placeholder using a built-in icon or box
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFFF0F4F8), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.AccountBox, contentDescription = "QR Code", tint = Color.Gray, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Home Visit Pass", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Valid till: 12 Nov, 6:00 PM", color = Color.Gray, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Approved by HOD", color = ThemeLogoBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun PendingApprovalCard(name: String, type: String, reason: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color.White,
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                Text(type, color = ThemeGoldenOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Reason: $reason", color = Color.Gray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLightGreen, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Approve", fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = {},
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    modifier = Modifier.weight(1f).height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Reject", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun LiveFeedItem(title: String, subtitle: String, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).background(Color(0xFFF0F4F8), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Notifications, contentDescription = null, tint = ThemeLogoBlue, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Text(time, color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
fun AlertCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color(0xFFFFF4F4), // Light red
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD6D6)),
        elevation = 0.dp
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.Warning, contentDescription = "Alert", tint = Color.Red)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Red)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, color = Color(0xFF555555), fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun SmallActionCard(modifier: Modifier, title: String, icon: ImageVector, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier.height(80.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F4F8)),
        elevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = ThemeLogoBlue, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}
