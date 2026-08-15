package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import network.ApiClient
import network.ApiRoutes
import data.SessionManager

// ==================== VISITOR LIST SCREEN ====================

@Composable
fun VisitorListScreenContent(onBack: () -> Unit, onVisitorClick: (Map<String, String>) -> Unit) {
    var visitors by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val response = ApiClient.postString(ApiRoutes.GET_RECENT_VISITOR_LIST, SessionManager.token)
            if (response.status == HttpStatusCode.OK) {
                val list = Json.decodeFromString<List<Map<String, String>>>(response.bodyAsText())
                visitors = list
            } else {
                errorMessage = SessionManager.parseErrorMessage(response.bodyAsText())
            }
        } catch (e: Exception) {
            errorMessage = "Failed to load visitors: ${e.message}"
        } finally {
            isLoading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        TopAppBar(
            title = { Text("Recent Visitors", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ThemeLogoBlue)
            }
        } else if (errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(errorMessage!!, color = Color.Red, modifier = Modifier.padding(16.dp))
            }
        } else if (visitors.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No visitors found", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visitors) { visitor ->
                    VisitorCard(visitor, onClick = { onVisitorClick(visitor) })
                }
            }
        }
    }
}

@Composable
fun VisitorCard(visitor: Map<String, String>, onClick: () -> Unit) {
    val status = visitor["status"] ?: "pending"
    val statusColor = when (status.lowercase()) {
        "pending" -> Color(0xFFFD7E14)
        "meet" -> Color(0xFF20C997)
        "exit" -> Color.Gray
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        backgroundColor = Color.White,
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(visitor["name"] ?: "Unknown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Box(modifier = Modifier.background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(status.uppercase(), color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("To Meet: ${visitor["meetEmail"]}", color = Color.Gray, fontSize = 13.sp)
            Text("Date: ${visitor["entryDate"]}", color = Color.Gray, fontSize = 13.sp)
            Text("Reason: ${visitor["reason"]}", color = Color.DarkGray, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

// ==================== VISITOR DETAIL SCREEN ====================

@Composable
fun VisitorDetailScreenContent(visitor: Map<String, String>, role: String, onBack: () -> Unit) {
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val status = visitor["status"] ?: "pending"

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        TopAppBar(
            title = { Text("Visitor Details", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), backgroundColor = Color.White, elevation = 2.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Visitor Info", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
                        DetailRow("Name", visitor["name"])
                        DetailRow("Phone", visitor["phone"])
                        DetailRow("Email", visitor["visitorEmail"])
                        DetailRow("Visitors Count", visitor["numberOfVisitor"])
                        DetailRow("Reason", visitor["reason"])
                        DetailRow("Campus", visitor["campus"])
                        DetailRow("Date", visitor["entryDate"])
                        DetailRow("Status", status.uppercase())
                    }
                }
            }

            if (statusMessage != null) {
                item {
                    Text(statusMessage!!, color = if (isError) Color.Red else Color.Green, modifier = Modifier.padding(8.dp))
                }
            }

            // Action Buttons
            item {
                if (status == "pending") {
                    if (role.lowercase() == "security guard") {
                        // Security doesn't interact until 'meet' is done
                        Text("Waiting for host to meet the visitor.", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        // Host (Faculty) can Meet
                        Button(
                            onClick = {
                                isLoading = true
                                scope.launch {
                                    try {
                                        val body = mapOf(
                                            "token" to SessionManager.token,
                                            "action" to "meet",
                                            "visitorId" to (visitor["visitorId"] ?: "")
                                        )
                                        val response = ApiClient.postMap(ApiRoutes.MEET_VISITOR, body)
                                        if (response.status == HttpStatusCode.OK) {
                                            statusMessage = "Visitor Marked as Meet!"
                                            isError = false
                                        } else {
                                            statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                            isError = true
                                        }
                                    } catch (e: Exception) {
                                        statusMessage = "Error: ${e.message}"
                                        isError = true
                                    }
                                    isLoading = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLightGreen),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Text("Mark as Meet", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (status == "meet") {
                    if (role.lowercase() == "security guard") {
                        // Security can Exit
                        Button(
                            onClick = {
                                isLoading = true
                                scope.launch {
                                    try {
                                        val body = mapOf(
                                            "token" to SessionManager.token,
                                            "action" to "exit",
                                            "visitorId" to (visitor["visitorId"] ?: "")
                                        )
                                        val response = ApiClient.postMap(ApiRoutes.MEET_VISITOR, body)
                                        if (response.status == HttpStatusCode.OK) {
                                            statusMessage = "Visitor Exited Successfully!"
                                            isError = false
                                        } else {
                                            statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                            isError = true
                                        }
                                    } catch (e: Exception) {
                                        statusMessage = "Error: ${e.message}"
                                        isError = true
                                    }
                                    isLoading = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLogoBlue),
                            shape = RoundedCornerShape(10.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            else Text("Exit Visitor", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("Visitor is currently in campus (Meeting).", color = Color.Gray, fontSize = 14.sp)
                    }
                } else {
                    Text("Visitor has already exited.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String?) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Text(value ?: "N/A", fontSize = 16.sp, color = Color.Black)
        Divider(color = Color(0xFFEEEEEE), modifier = Modifier.padding(top = 8.dp))
    }
}
