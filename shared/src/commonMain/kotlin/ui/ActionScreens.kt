package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import data.SessionManager
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.buildJsonObject
import network.ApiClient
import network.ApiRoutes

// ==================== APPLY GATE PASS SCREEN ====================

@Composable
fun ApplyPassScreenContent(initialType: String, onBack: () -> Unit) {
    var selectedType by remember { mutableStateOf(initialType) }
    var reason by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        // App Bar
        TopAppBar(
            title = { Text("Apply Pass", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )

        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Text("Select Pass Type", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C1F2E))
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                val regularColor = if (selectedType == "Regular Gate Pass") ThemeLogoBlue else Color.White
                val regularText = if (selectedType == "Regular Gate Pass") Color.White else ThemeLogoBlue
                
                Button(
                    onClick = { selectedType = "Regular Gate Pass" },
                    colors = ButtonDefaults.buttonColors(backgroundColor = regularColor, contentColor = regularText),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 0.dp, bottomEnd = 0.dp),
                    elevation = ButtonDefaults.elevation(0.dp)
                ) { Text("Regular Pass") }

                val interColor = if (selectedType == "Inter-Campus Pass") ThemeLogoBlue else Color.White
                val interText = if (selectedType == "Inter-Campus Pass") Color.White else ThemeLogoBlue
                
                Button(
                    onClick = { selectedType = "Inter-Campus Pass" },
                    colors = ButtonDefaults.buttonColors(backgroundColor = interColor, contentColor = interText),
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                    elevation = ButtonDefaults.elevation(0.dp)
                ) { Text("Inter-Campus") }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason for Pass") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                maxLines = 4,
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = ThemeLogoBlue,
                    unfocusedBorderColor = Color(0xFFE0E6F2)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Status/Error message
            if (statusMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    backgroundColor = if (isError) Color(0xFFFFF0F0) else Color(0xFFF0FFF4),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isError) Color(0xFFF44336) else Color(0xFF4CAF50),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            statusMessage ?: "",
                            fontSize = 13.sp,
                            color = if (isError) Color(0xFFC62828) else Color(0xFF2E7D32)
                        )
                    }
                }
            }
            
            Button(
                onClick = {
                    if (reason.isBlank()) {
                        statusMessage = "Please enter a reason"
                        isError = true
                        return@Button
                    }
                    isSubmitting = true
                    statusMessage = null
                    scope.launch {
                        try {
                            // Send apply gate pass request
                            // Note: Location is sent as "0" for now (Phase 2 location integration later)
                            val response = ApiClient.postMap(
                                ApiRoutes.APPLY_GATE_PASS,
                                mapOf(
                                    "reason" to reason,
                                    "token" to SessionManager.token,
                                    "latitude" to "0",
                                    "longitude" to "0",
                                    "passType" to selectedType
                                )
                            )
                            if (response.status == HttpStatusCode.OK) {
                                statusMessage = "Gate pass applied successfully!"
                                isError = false
                                reason = ""
                            } else {
                                val errBody = response.bodyAsText()
                                statusMessage = SessionManager.parseErrorMessage(errBody)
                                isError = true
                            }
                        } catch (e: Exception) {
                            statusMessage = "Connection error: ${e.message?.take(60)}"
                            isError = true
                        }
                        isSubmitting = false
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLogoBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Apply Gate Pass", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==================== GATE PASS LIST SCREEN ====================

@Composable
fun GatePassListScreenContent(
    listType: String = "self",  // "self" for own passes, "recent" for approval list
    onBack: () -> Unit,
    onPassClick: (Map<String, String>) -> Unit = {}
) {
    var gatePassList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // Fetch gate passes
    LaunchedEffect(Unit) {
        try {
            val endpoint = if (listType == "self") ApiRoutes.GET_SELF_GATE_PASS else ApiRoutes.GET_RECENT_GATE_PASS_LIST
            val response = ApiClient.postString(endpoint, SessionManager.token)
            if (response.status == HttpStatusCode.OK) {
                val body = response.bodyAsText()
                val jsonArray = Json.parseToJsonElement(body).jsonArray
                gatePassList = jsonArray.map { element ->
                    val obj = element.jsonObject
                    obj.entries.associate { (k, v) ->
                        k to (v.jsonPrimitive.contentOrNull ?: "")
                    }
                }
                // Add common data for self passes
                if (listType == "self") {
                    gatePassList = gatePassList.map { pass ->
                        val mutable = pass.toMutableMap()
                        mutable["img"] = SessionManager.userImg
                        mutable["name"] = SessionManager.userName
                        mutable["applyEmail"] = SessionManager.userEmail
                        mutable["department"] = SessionManager.userDepartment
                        mutable["campus"] = SessionManager.userCampus
                        mutable["role"] = SessionManager.userRole
                        mutable["phone"] = SessionManager.userPhone
                        mutable
                    }
                }
            } else {
                errorMessage = SessionManager.parseErrorMessage(response.bodyAsText())
            }
        } catch (e: Exception) {
            errorMessage = "Connection error: ${e.message?.take(60)}"
        }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        TopAppBar(
            title = {
                Text(
                    if (listType == "self") "My Gate Passes" else "Recent Gate Passes",
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ThemeLogoBlue)
                }
            }
            errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, null, tint = Color(0xFFF44336), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage ?: "", color = Color.Gray, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { /* TODO: Retry */ }) { Text("Retry") }
                    }
                }
            }
            gatePassList.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Info, null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No gate passes found", color = Color.Gray, fontSize = 16.sp)
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(gatePassList) { pass ->
                        GatePassCard(pass = pass, onClick = { onPassClick(pass) })
                    }
                }
            }
        }
    }
}

@Composable
fun GatePassCard(pass: Map<String, String>, onClick: () -> Unit) {
    val status = pass["status"] ?: "unknown"
    val statusColor = when (status.lowercase()) {
        "pending" -> Color(0xFFFFA726)
        "approving" -> Color(0xFF42A5F5)
        "approved" -> Color(0xFF66BB6A)
        "rejected" -> Color(0xFFEF5350)
        "exit" -> Color(0xFF78909C)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = 2.dp,
        backgroundColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status indicator dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pass["name"] ?: "Unknown",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color(0xFF1C1F2E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pass["reason"] ?: "",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${pass["department"] ?: ""} • ${pass["applyDate"] ?: ""}",
                    fontSize = 11.sp,
                    color = Color(0xFFB0B0B0)
                )
            }

            // Status chip
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = status.replaceFirstChar { it.uppercase() },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// ==================== GATE PASS DETAIL SCREEN ====================

@Composable
fun GatePassDetailScreenContent(
    gatePass: Map<String, String>,
    operationType: String = "self",  // "self", "member", "security"
    onBack: () -> Unit
) {
    val status = gatePass["status"] ?: "unknown"
    val scope = rememberCoroutineScope()
    var reason by remember { mutableStateOf(gatePass["reason"] ?: "") }
    var tgRemark by remember { mutableStateOf(gatePass["tgRemark"] ?: "") }
    var isEditing by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var showRemarkDialog by remember { mutableStateOf(false) }

    val statusColor = when (status.lowercase()) {
        "pending" -> Color(0xFFFFA726)
        "approving" -> Color(0xFF42A5F5)
        "approved" -> Color(0xFF66BB6A)
        "rejected" -> Color(0xFFEF5350)
        "exit" -> Color(0xFF78909C)
        else -> Color.Gray
    }

    // Remark dialog for approving without existing tgRemark
    if (showRemarkDialog) {
        var dialogRemark by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRemarkDialog = false },
            title = { Text("Enter Remark", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = dialogRemark,
                    onValueChange = { dialogRemark = it },
                    label = { Text("Remark") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (dialogRemark.isBlank()) return@Button
                    showRemarkDialog = false
                    isLoading = true
                    scope.launch {
                        try {
                            val body = mutableMapOf(
                                "token" to SessionManager.token,
                                "gatePassId" to (gatePass["gatePassId"] ?: ""),
                                "tgRemark" to dialogRemark
                            )
                            val response = ApiClient.postMap(ApiRoutes.APPROVE_GATE_PASS, body)
                            if (response.status == HttpStatusCode.OK) {
                                statusMessage = "Gate Pass Approved!"
                                isError = false
                            } else {
                                statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                isError = true
                            }
                        } catch (e: Exception) {
                            statusMessage = "Error: ${e.message?.take(50)}"
                            isError = true
                        }
                        isLoading = false
                    }
                }) { Text("Approve") }
            },
            dismissButton = {
                TextButton(onClick = { showRemarkDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        TopAppBar(
            title = { Text("Gate Pass Detail", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            actions = {
                // Edit button (conditionally shown)
                if (!isEditing && (status == "pending" || status == "approving")) {
                    IconButton(onClick = { isEditing = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp)
        ) {
            // User info header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    elevation = 2.dp,
                    backgroundColor = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Avatar placeholder
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(ThemeLogoBlue, Color(0xFF7E57FF)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    (gatePass["name"] ?: "?").take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    gatePass["name"] ?: "Unknown",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color(0xFF1C1F2E)
                                )
                                Text(
                                    "${gatePass["department"] ?: ""} • ${gatePass["role"] ?: ""}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    gatePass["phone"] ?: "",
                                    fontSize = 12.sp,
                                    color = Color(0xFFB0B0B0)
                                )
                            }
                            // Status badge
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = statusColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = status.replaceFirstChar { it.uppercase() },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Gate Pass ID
            item {
                Text("Gate Pass ID", fontSize = 12.sp, color = Color.Gray)
                Text(gatePass["gatePassId"] ?: "N/A", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Reason
            item {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { if (isEditing) reason = it },
                    label = { Text("Reason") },
                    enabled = isEditing,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedBorderColor = ThemeLogoBlue,
                        disabledBorderColor = Color(0xFFE0E6F2),
                        disabledTextColor = Color(0xFF1C1F2E)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // TG Remark (if exists)
            if (gatePass.containsKey("tgRemark")) {
                item {
                    OutlinedTextField(
                        value = tgRemark,
                        onValueChange = { if (isEditing && operationType == "member") tgRemark = it },
                        label = { Text("TG Remark") },
                        enabled = isEditing && operationType == "member",
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = ThemeLogoBlue,
                            disabledBorderColor = Color(0xFFE0E6F2),
                            disabledTextColor = Color(0xFF1C1F2E)
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Other info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    backgroundColor = Color(0xFFF0F4FF)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Additional Info", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ThemeDarkBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Campus: ${gatePass["campus"] ?: "N/A"}", fontSize = 12.sp, color = Color.Gray)
                        Text("Apply Date: ${gatePass["applyDate"] ?: "N/A"}", fontSize = 12.sp, color = Color.Gray)
                        if (gatePass["remark"]?.isNotBlank() == true) {
                            Text("Remark: ${gatePass["remark"]}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Status/Error message
            if (statusMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = if (isError) Color(0xFFFFF0F0) else Color(0xFFF0FFF4),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            statusMessage ?: "",
                            modifier = Modifier.padding(12.dp),
                            color = if (isError) Color(0xFFC62828) else Color(0xFF2E7D32),
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Action Buttons
            item {
                when (operationType) {
                    "self" -> {
                        if (status == "pending") {
                            if (isEditing) {
                                // Done editing
                                Button(
                                    onClick = {
                                        if (reason.isBlank()) return@Button
                                        isLoading = true
                                        scope.launch {
                                            try {
                                                val body = mapOf(
                                                    "token" to SessionManager.token,
                                                    "reason" to reason,
                                                    "gatePassId" to (gatePass["gatePassId"] ?: "")
                                                )
                                                val response = ApiClient.postMap(ApiRoutes.EDIT_SELF_GATE_PASS, body)
                                                if (response.status == HttpStatusCode.OK) {
                                                    statusMessage = "Gate Pass Edited!"
                                                    isError = false
                                                } else {
                                                    statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                                    isError = true
                                                }
                                            } catch (e: Exception) {
                                                statusMessage = "Error: ${e.message?.take(50)}"
                                                isError = true
                                            }
                                            isLoading = false
                                            isEditing = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLogoBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    else Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                // Remove button
                                Button(
                                    onClick = {
                                        isLoading = true
                                        scope.launch {
                                            try {
                                                val body = mapOf(
                                                    "token" to SessionManager.token,
                                                    "gatePassId" to (gatePass["gatePassId"] ?: "")
                                                )
                                                val response = ApiClient.postMap(ApiRoutes.REMOVE_SELF_GATE_PASS, body)
                                                if (response.status == HttpStatusCode.OK) {
                                                    statusMessage = "Gate Pass Removed!"
                                                    isError = false
                                                } else {
                                                    statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                                    isError = true
                                                }
                                            } catch (e: Exception) {
                                                statusMessage = "Error: ${e.message?.take(50)}"
                                                isError = true
                                            }
                                            isLoading = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFEF5350)),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    else Text("Remove", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    "member" -> {
                        if (status == "pending" || status == "approving") {
                            if (isEditing) {
                                // Done editing (member edit)
                                Button(
                                    onClick = {
                                        isLoading = true
                                        scope.launch {
                                            try {
                                                val body = mutableMapOf(
                                                    "token" to SessionManager.token,
                                                    "gatePassId" to (gatePass["gatePassId"] ?: "")
                                                )
                                                if (reason != gatePass["reason"]) body["reason"] = reason
                                                if (tgRemark != (gatePass["tgRemark"] ?: "")) body["tgRemark"] = tgRemark
                                                val response = ApiClient.postMap(ApiRoutes.EDIT_GATE_PASS, body)
                                                if (response.status == HttpStatusCode.OK) {
                                                    statusMessage = "Gate Pass Edited!"
                                                    isError = false
                                                } else {
                                                    statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                                    isError = true
                                                }
                                            } catch (e: Exception) {
                                                statusMessage = "Error: ${e.message?.take(50)}"
                                                isError = true
                                            }
                                            isLoading = false
                                            isEditing = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLogoBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    enabled = !isLoading
                                ) {
                                    if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    else Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Reject
                                    Button(
                                        onClick = {
                                            isLoading = true
                                            scope.launch {
                                                try {
                                                    val body = mapOf(
                                                        "token" to SessionManager.token,
                                                        "gatePassId" to (gatePass["gatePassId"] ?: "")
                                                    )
                                                    val response = ApiClient.postMap(ApiRoutes.REJECT_GATE_PASS, body)
                                                    if (response.status == HttpStatusCode.OK) {
                                                        statusMessage = "Gate Pass Rejected!"
                                                        isError = false
                                                    } else {
                                                        statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                                        isError = true
                                                    }
                                                } catch (e: Exception) {
                                                    statusMessage = "Error: ${e.message?.take(50)}"
                                                    isError = true
                                                }
                                                isLoading = false
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFEF5350)),
                                        shape = RoundedCornerShape(10.dp),
                                        enabled = !isLoading
                                    ) { Text("Reject", color = Color.White, fontWeight = FontWeight.Bold) }

                                    // Approve
                                    Button(
                                        onClick = {
                                            if (gatePass.containsKey("tgRemark")) {
                                                // Already has tgRemark, approve directly
                                                isLoading = true
                                                scope.launch {
                                                    try {
                                                        val body = mapOf(
                                                            "token" to SessionManager.token,
                                                            "gatePassId" to (gatePass["gatePassId"] ?: "")
                                                        )
                                                        val response = ApiClient.postMap(ApiRoutes.APPROVE_GATE_PASS, body)
                                                        if (response.status == HttpStatusCode.OK) {
                                                            statusMessage = "Gate Pass Approved!"
                                                            isError = false
                                                        } else {
                                                            statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                                            isError = true
                                                        }
                                                    } catch (e: Exception) {
                                                        statusMessage = "Error: ${e.message?.take(50)}"
                                                        isError = true
                                                    }
                                                    isLoading = false
                                                }
                                            } else {
                                                showRemarkDialog = true
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF66BB6A)),
                                        shape = RoundedCornerShape(10.dp),
                                        enabled = !isLoading
                                    ) { Text("Approve", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                    "security" -> {
                        // Security guard: Exit button
                        Button(
                            onClick = {
                                isLoading = true
                                scope.launch {
                                    try {
                                        val body = mapOf(
                                            "token" to SessionManager.token,
                                            "gatePassId" to (gatePass["gatePassId"] ?: "")
                                        )
                                        val response = ApiClient.postMap(ApiRoutes.APPROVE_GATE_PASS, body)
                                        if (response.status == HttpStatusCode.OK) {
                                            statusMessage = "Exited Successfully!"
                                            isError = false
                                        } else {
                                            statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                            isError = true
                                        }
                                    } catch (e: Exception) {
                                        statusMessage = "Error: ${e.message?.take(50)}"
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
                            else Text("Exit", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==================== SCANNER SCREEN ====================

@Composable
fun ScannerScreenContent(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        TopAppBar(
            title = { Text("Scan QR", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White) }
            },
            backgroundColor = Color.Transparent,
            elevation = 0.dp
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Camera View Placeholder", color = Color.White)
        }
    }
}

// ==================== VISITOR ENTRY SCREEN ====================

@Composable
fun VisitorEntryScreenContent(onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var numberOfVisitor by remember { mutableStateOf("1") }
    var reason by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    
    // Member selection
    var membersList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var selectedMember by remember { mutableStateOf<Map<String, String>?>(null) }
    var memberDropdownExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            val response = ApiClient.postString(ApiRoutes.GET_ALL_MEMBER_FOR_VISITOR, SessionManager.token)
            if (response.status == HttpStatusCode.OK) {
                val list = Json.decodeFromString<List<Map<String, String>>>(response.bodyAsText())
                membersList = list
            }
        } catch (e: Exception) {
            // Ignore for now
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF6F9FF))) {
        TopAppBar(
            title = { Text("New Visitor Entry", fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            },
            backgroundColor = Color.White,
            elevation = 0.dp
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Visitor Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = ThemeLogoBlue)
                )
            }
            item {
                OutlinedTextField(
                    value = phone, onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = ThemeLogoBlue)
                )
            }
            item {
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = ThemeLogoBlue)
                )
            }
            item {
                OutlinedTextField(
                    value = numberOfVisitor, onValueChange = { numberOfVisitor = it },
                    label = { Text("Number of Visitors") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = ThemeLogoBlue)
                )
            }
            item {
                OutlinedTextField(
                    value = reason, onValueChange = { reason = it },
                    label = { Text("Reason for Visit") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    maxLines = 3,
                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedBorderColor = ThemeLogoBlue)
                )
            }
            item {
                Box {
                    OutlinedTextField(
                        value = selectedMember?.let { "${it["name"]} (${it["department"]})" } ?: "Select Member to Meet",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { memberDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, "Select")
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = memberDropdownExpanded,
                        onDismissRequest = { memberDropdownExpanded = false }
                    ) {
                        membersList.forEach { member ->
                            DropdownMenuItem(onClick = {
                                selectedMember = member
                                memberDropdownExpanded = false
                            }) {
                                Text("${member["name"]} (${member["department"]})")
                            }
                        }
                    }
                }
            }
            if (statusMessage != null) {
                item {
                    Text(
                        statusMessage ?: "",
                        color = if (isError) Color(0xFFC62828) else Color(0xFF2E7D32),
                        fontSize = 13.sp
                    )
                }
            }
            item {
                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || reason.isBlank() || selectedMember == null) {
                            statusMessage = "Please fill all fields and select a member."
                            isError = true
                            return@Button
                        }
                        isSubmitting = true
                        scope.launch {
                            try {
                                val visitorJson = buildJsonObject {
                                    put("name", name)
                                    put("phone", phone)
                                    put("visitorEmail", email)
                                    put("numberOfVisitor", numberOfVisitor)
                                    put("reason", reason)
                                    put("meetDepartment", selectedMember?.get("department") ?: "")
                                    put("meetEmail", selectedMember?.get("email") ?: "")
                                }.toString()

                                val jsonParts = mapOf(
                                    "token" to SessionManager.token,
                                    "visitor" to visitorJson
                                )

                                // Pass empty byte array for photo for now
                                val response = ApiClient.postMultipart(ApiRoutes.ENTER_VISITOR, jsonParts, ByteArray(0))
                                
                                if (response.status == HttpStatusCode.OK) {
                                    statusMessage = "Visitor entered successfully!"
                                    isError = false
                                    // Clear fields
                                    name = ""; phone = ""; email = ""; reason = ""; selectedMember = null
                                } else {
                                    statusMessage = SessionManager.parseErrorMessage(response.bodyAsText())
                                    isError = true
                                }
                            } catch (e: Exception) {
                                statusMessage = "Error: ${e.message}"
                                isError = true
                            }
                            isSubmitting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 16.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = ThemeLogoBlue),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text("Submit Entry", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            item {
                Text(
                    "Note: Native photo capture will be implemented in a future update. Submitting without photo for now.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}
