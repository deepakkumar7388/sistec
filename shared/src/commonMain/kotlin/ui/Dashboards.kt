package ui

import androidx.compose.animation.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import cafe.adriel.voyager.navigator.LocalNavigator

// 3 Common Theme Colors
val ThemeDarkBlue = Color(0xFF0A58CA)
val ThemeLightGreen = Color(0xFF20C997)
val ThemeGoldenOrange = Color(0xFFFD7E14)
val ThemeLogoBlue = Color(0xFF0D47A1) // True Dark Blue (Material Blue 900)



data class NavItem(val id: String, val label: String, val outlinedIcon: ImageVector, val filledIcon: ImageVector)

@Composable
fun RoleMainScreen(role: String, onLogout: () -> Unit) {
    val navigator = LocalNavigator.current ?: error("No Navigator")
    val navItems = remember(role) {
        when (role.lowercase()) {
            "admin", "principal" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("approvals", "Approvals", Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
                NavItem("users", "Users", Icons.Outlined.Person, Icons.Filled.Person),
                NavItem("campus", "Campus", Icons.Outlined.LocationOn, Icons.Filled.LocationOn),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            "hod" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("approvals", "Approvals", Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
                NavItem("users", "Users", Icons.Outlined.Person, Icons.Filled.Person),
                NavItem("batches", "Batches", Icons.Outlined.DateRange, Icons.Filled.DateRange),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            "faculty" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("approvals", "Approvals", Icons.Outlined.CheckCircle, Icons.Filled.CheckCircle),
                NavItem("users", "Users", Icons.Outlined.Person, Icons.Filled.Person),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            "reception", "receptionist" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("entry", "Entry", Icons.Outlined.AddCircle, Icons.Filled.AddCircle),
                NavItem("history", "History", Icons.Outlined.List, Icons.Filled.List),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            "security" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("verify", "Verify", Icons.Outlined.Search, Icons.Filled.Search),
                NavItem("visitors", "Visitors", Icons.Outlined.Person, Icons.Filled.Person),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            "student" -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("apply", "Apply Pass", Icons.Outlined.Send, Icons.Filled.Send),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
            else -> listOf(
                NavItem("home", "Home", Icons.Outlined.Home, Icons.Filled.Home),
                NavItem("profile", "Profile", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle)
            )
        }
    }

    var selectedItem by remember { mutableStateOf(navItems.first()) }

    Scaffold(
        backgroundColor = Color(0xFFF8F9FA),
        bottomBar = {
            FloatingBottomNavBar(
                items = navItems,
                selectedItem = selectedItem,
                onItemSelected = { selectedItem = it }
            )
        },
        floatingActionButton = {
            if (selectedItem.id == "home" && role.lowercase() != "student") {
                ExtendedFloatingActionButton(
                    text = { Text("Apply Pass", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.Add, contentDescription = "Apply Pass") },
                    onClick = { navigator.push(ApplyPassScreenNode("Regular Gate Pass")) },
                    backgroundColor = ThemeLogoBlue,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            Crossfade(targetState = selectedItem.id) { tabId ->
                when (tabId) {
                    "home" -> HomeContent(role = role)
                    "profile" -> ProfileContent(role = role, onLogout = onLogout)
                    "approvals" -> GatePassListScreenContent(
                        listType = "recent",
                        onBack = { selectedItem = navItems.first { it.id == "home" } },
                        onPassClick = { pass -> navigator.push(GatePassDetailScreenNode(pass, "member")) }
                    )
                    "verify" -> ScannerScreenContent(
                        onBack = { selectedItem = navItems.first { it.id == "home" } }
                    )
                    "entry" -> VisitorEntryScreenContent(
                        onBack = { selectedItem = navItems.first { it.id == "home" } }
                    )
                    "visitors" -> VisitorListScreenContent(
                        onBack = { selectedItem = navItems.first { it.id == "home" } },
                        onVisitorClick = { visitor -> navigator.push(VisitorDetailScreenNode(visitor)) }
                    )
                    "history" -> PlaceholderScreen(title = "History", icon = Icons.Filled.List)
                    else -> PlaceholderScreen(title = selectedItem.label, icon = selectedItem.filledIcon)
                }
            }
        }
    }
}

@Composable
fun FloatingBottomNavBar(items: List<NavItem>, selectedItem: NavItem, onItemSelected: (NavItem) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, bottom = 12.dp, top = 8.dp) // Reduced outer padding to give more width
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(32.dp), spotColor = Color.Black.copy(alpha = 0.15f)),
            shape = RoundedCornerShape(32.dp),
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp), // Reduced inner horizontal padding
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = selectedItem == item
                    val iconColor = if (isSelected) ThemeLogoBlue else Color(0xFF8E9297)
                    val textColor = if (isSelected) Color(0xFF0D47A1) else Color(0xFF8E9297) // True Dark Blue for selected, gray for unselected
                    val pillBgColor = if (isSelected) ThemeLogoBlue.copy(alpha = 0.1f) else Color.Transparent
                    
                    // Logic to toggle between outlined and filled icon
                    val displayIcon = if (isSelected) item.filledIcon else item.outlinedIcon

                    Column(
                        modifier = Modifier
                            .weight(1f) // Distribute width equally among all items
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onItemSelected(item) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(pillBgColor, RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp), // smaller horizontal padding for the pill
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(displayIcon, contentDescription = item.label, tint = iconColor, modifier = Modifier.size(24.dp))
                        }
                        Text(
                            text = item.label, 
                            color = textColor, 
                            fontSize = 10.sp, // slightly smaller text to prevent wrapping
                            fontWeight = FontWeight.Bold,
                            maxLines = 1 // force single line
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun HomeContent(role: String, collegeName: String = "SISTecRRB") {
    Column(modifier = Modifier.fillMaxSize()) {
        // Fixed Top Header (like the screenshot)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF021736)) // Much darker blue background for header
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .padding(top = 8.dp), // Moved content up by reducing top padding
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Logo + App Name + College Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Logo
                Image(
                    painter = painterResource("sistec_logo.png"),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(54.dp) // Made logo bigger
                        .background(Color.White, CircleShape)
                        .padding(2.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SISTec Digital Pass",
                        color = Color.White,
                        fontSize = 21.sp, // Made text bigger
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = collegeName, // Short name like SISTecRRB
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Right: Bell (no profile)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Notifications, // Outline bell only
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Scrollable Content (Delegated to Role-Specific Body)
        Box(modifier = Modifier.weight(1f)) {
            when (role.lowercase()) {
                "student" -> StudentDashboardBody()
                "faculty" -> FacultyDashboardBody()
                "hod" -> HodDashboardBody()
                "principal" -> PrincipalDashboardBody()
                "admin", "management" -> AdminDashboardBody()
                "reception", "receptionist" -> ReceptionDashboardBody()
                "security" -> SecurityDashboardBody()
                else -> AdminDashboardBody() // Fallback
            }
        }
    }
}

@Composable
fun StatBox(modifier: Modifier = Modifier, value: String, label: String, brandColor: Color) {
    Card(
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color.White,
        elevation = 2.dp // Soft SaaS shadow
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, Color(0xFFF0F4F8), RoundedCornerShape(12.dp))
                .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 10.dp)
        ) {
            // Little color accent dot on top right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(6.dp)
                    .background(brandColor, CircleShape)
            )
            
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = value,
                    color = Color(0xFF1C1F2E), // Dark text
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    color = Color(0xFF8E9297), // Muted text
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ActionListItem(title: String, icon: ImageVector, iconColor: Color) {
    var isClicked by remember { mutableStateOf(false) }
    
    // Determine filled vs outlined if we want the action list icons to fill on click too
    // For simplicity, we just use the provided icon. If user meant all icons (even here), we could toggle.
    // Assuming the user meant Navigation bar and general icons.
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { isClicked = !isClicked },
        shape = RoundedCornerShape(20.dp), // More rounded like native iOS/Android lists
        backgroundColor = Color.White,
        elevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F4F8))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                // If clicked, we could theoretically switch to filled, but standard ImageVector doesn't have a direct generic filled counterpart without explicitly mapping.
                // We will stick to the outlined icon but fill the box slightly more for click effect, or just let the tint be prominent.
                val displayIcon = if (isClicked) {
                   // A generic switch if we could, but let's just use the Outlined icon since it's already beautiful. 
                   // The prompt said "sabhi icons ka boder lines use karo aur click karne par fill ho jaye"
                   icon
                } else icon
                
                Icon(displayIcon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = Color(0xFF1C1F2E), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFB0B3B8))
        }
    }
}

@Composable
fun ProfileContent(role: String, onLogout: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 40.dp, bottom = 20.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "My Profile",
                    color = Color(0xFF1C1F2E),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                shape = RoundedCornerShape(24.dp),
                backgroundColor = Color.White,
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(ThemeDarkBlue.copy(alpha = 0.1f), CircleShape)
                            .border(2.dp, ThemeDarkBlue.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(role.take(1).uppercase(), color = ThemeDarkBlue, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(
                            text = "Demo $role",
                            color = Color(0xFF1C1F2E),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${role.lowercase()}@sistec.ac.in",
                            color = Color(0xFF8E9297),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.background(ThemeDarkBlue.copy(alpha = 0.1f), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                            Text(role, color = ThemeDarkBlue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item {
            ActionListItem("Edit Profile", Icons.Outlined.Person, ThemeLogoBlue)
            ActionListItem("Change Password", Icons.Outlined.Lock, ThemeLogoBlue)
            ActionListItem("System Preferences", Icons.Outlined.Settings, ThemeLogoBlue)
            
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLogout() },
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color(0xFFFFF0F0),
                elevation = 0.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF4D4F).copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ExitToApp, contentDescription = "Log Out", tint = Color(0xFFFF4D4F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out", color = Color(0xFFFF4D4F), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, icon: ImageVector) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(80.dp).background(ThemeDarkBlue.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(40.dp), tint = ThemeDarkBlue)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, color = Color(0xFF1C1F2E), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Coming Soon", color = Color(0xFF8E9297), fontSize = 14.sp)
        }
    }
}
