import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import ui.*
import data.SessionManager
import network.ApiClient
import network.ApiRoutes
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition

class SplashScreenNode : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        LaunchedEffect(Unit) {
            delay(3200)
            // Check for saved session (auto-login)
            if (SessionManager.loadState()) {
                val role = SessionManager.userRole
                navigator.replace(DashboardScreenNode(role))
            } else {
                navigator.replace(LoginScreenNode())
            }
        }
        SplashScreenContent()
    }
}

class LoginScreenNode : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        LoginScreenContent(
            onLogin = { role ->
                navigator.replace(DashboardScreenNode(role))
            }
        )
    }
}

data class DashboardScreenNode(val role: String) : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        val scope = rememberCoroutineScope()
        RoleMainScreen(
            role = role,
            onLogout = {
                scope.launch {
                    try {
                        ApiClient.postString(ApiRoutes.LOGOUT, SessionManager.token)
                    } catch (_: Exception) { }
                    SessionManager.clearSession()
                    navigator.replaceAll(LoginScreenNode())
                }
            }
        )
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun App() {
    MaterialTheme {
        Navigator(SplashScreenNode()) { navigator ->
            SlideTransition(navigator)
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun SplashScreenContent() {
    // 1. Initial States
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.3f) }
    
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(100f) }

    var isWhite by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        targetValue = if (isWhite) Color.White else Color(0xFF6750A4),
        animationSpec = tween(durationMillis = 2200)
    )

    LaunchedEffect(Unit) {
        isWhite = true
    }

    LaunchedEffect(Unit) {
        // Logo animation - 1300ms
        logoAlpha.animateTo(1f, animationSpec = tween(1300))
    }
    
    LaunchedEffect(Unit) {
        // Overshoot animation equivalent using spring for scale
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.5f,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    LaunchedEffect(Unit) {
        // Text animation - 1000ms with 800ms delay
        delay(800)
        textAlpha.animateTo(1f, animationSpec = tween(1000))
    }
    
    LaunchedEffect(Unit) {
        delay(800)
        textOffsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = 0.5f,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource("mainapplogo.png"),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(150.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Digital Pass",
                color = Color.Black,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .offset(y = textOffsetY.value.dp)
                    .alpha(textAlpha.value)
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
fun LoginScreenContent(onLogin: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF6F9FF), Color(0xFFE3EDFB))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().height(320.dp)
            ) {
                Image(
                    painter = painterResource("login_header_bg.jpg"),
                    contentDescription = "Header Illustration",
                    modifier = Modifier.fillMaxSize().offset(y = (-24).dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
        
        // Card overlapping the image
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(260.dp))
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(32.dp),
                backgroundColor = Color.White,
                elevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Logo and Title Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource("logofornotification2.png"),
                            contentDescription = "Small Logo",
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DIGITAL",
                                color = Color(0xFF4B72FA),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "PASS",
                                color = Color(0xFF7E57FF),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Seamless Access. Anytime. Anywhere.",
                        color = Color(0xFF8F9CAE),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 28.dp)
                    )
                    
                    // Input Fields
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        label = { Text("Enter Username", color = Color(0xFF7E57FF)) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8F9CAE)) },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            unfocusedBorderColor = Color(0xFFE0E6F2),
                            focusedBorderColor = Color(0xFF7E57FF),
                            textColor = Color(0xFF333333)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Password", color = Color(0xFF7E57FF)) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8F9CAE)) },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            unfocusedBorderColor = Color(0xFFE0E6F2),
                            focusedBorderColor = Color(0xFF7E57FF),
                            textColor = Color(0xFF333333)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                    
                    Text(
                        text = "Forgot Password?",
                        color = Color(0xFF4B72FA),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 8.dp, bottom = 24.dp)
                            .clickable { }
                    )
                    
                    // Login Button Gradient
                    val btnGradient = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF4B72FA), Color(0xFF7E57FF))
                    )
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(btnGradient)
                            .clickable {
                                if (!isLoading && email.isNotBlank() && password.isNotBlank()) {
                                    isLoading = true
                                    errorMessage = null
                                    scope.launch {
                                        try {
                                            val response = ApiClient.postMap(
                                                ApiRoutes.LOGIN,
                                                mapOf("email" to email, "password" to password)
                                            )
                                            if (response.status == HttpStatusCode.OK) {
                                                val body = response.bodyAsText()
                                                val jsonMap = Json.parseToJsonElement(body).jsonObject
                                                val resultMap = mutableMapOf<String, String>()
                                                for ((k, v) in jsonMap) {
                                                    resultMap[k] = v.jsonPrimitive.content
                                                }
                                                SessionManager.onLoginSuccess(resultMap)
                                                onLogin(SessionManager.userRole)
                                            } else {
                                                val errBody = response.bodyAsText()
                                                errorMessage = SessionManager.parseErrorMessage(errBody)
                                            }
                                        } catch (e: Exception) {
                                            errorMessage = "Connection error: ${e.message?.take(60)}"
                                        }
                                        isLoading = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = "Login",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Error message
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = Color(0xFFF52A55),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            
            // Footer Section & Demo Accounts
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(modifier = Modifier.weight(1f), color = Color(0xFFE0E6F2))
                Text(
                    text = "TEST DEMO ACCOUNTS",
                    color = Color(0xFF8F9CAE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Divider(modifier = Modifier.weight(1f), color = Color(0xFFE0E6F2))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Demo Accounts
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Person,
                        iconTint = Color(0xFF7E57FF),
                        role = "STUDENT",
                        title = "Student",
                        onClick = { onLogin("student") }
                    )
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Lock,
                        iconTint = Color(0xFFF52A55),
                        role = "SECURITY",
                        title = "Security",
                        onClick = { onLogin("security") }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Build,
                        iconTint = Color(0xFF4B72FA),
                        role = "ADMIN",
                        title = "Admin",
                        onClick = { onLogin("admin") }
                    )
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Home,
                        iconTint = Color(0xFF2AF598),
                        role = "RECEPTION",
                        title = "Reception",
                        onClick = { onLogin("reception") }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Star,
                        iconTint = Color(0xFFFD7E14),
                        role = "PRINCIPAL",
                        title = "Principal",
                        onClick = { onLogin("principal") }
                    )
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Info,
                        iconTint = Color(0xFF0A58CA),
                        role = "HOD",
                        title = "HOD",
                        onClick = { onLogin("hod") }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DemoAccountCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Create,
                        iconTint = Color(0xFF9C27B0),
                        role = "FACULTY",
                        title = "Faculty",
                        onClick = { onLogin("faculty") }
                    )
                    Spacer(modifier = Modifier.weight(1f)) // Empty space for alignment
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DemoAccountCard(modifier: Modifier = Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color, role: String, title: String, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, iconTint.copy(alpha = 0.3f)),
        backgroundColor = Color.White,
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconTint.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = role, color = iconTint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = title, color = Color(0xFF333333), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}