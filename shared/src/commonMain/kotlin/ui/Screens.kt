package ui

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.core.screen.Screen

class ApplyPassScreenNode(val initialType: String = "Regular Gate Pass") : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        ApplyPassScreenContent(
            initialType = initialType,
            onBack = { navigator.pop() }
        )
    }
}

class GatePassListScreenNode(val listType: String = "self") : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        GatePassListScreenContent(
            listType = listType,
            onBack = { navigator.pop() },
            onPassClick = { pass ->
                val opType = when {
                    listType == "self" -> "self"
                    data.SessionManager.userRole.lowercase() == "security guard" -> "security"
                    else -> "member"
                }
                navigator.push(GatePassDetailScreenNode(pass, opType))
            }
        )
    }
}

class GatePassDetailScreenNode(
    val gatePass: Map<String, String>,
    val operationType: String = "self"
) : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        GatePassDetailScreenContent(
            gatePass = gatePass,
            operationType = operationType,
            onBack = { navigator.pop() }
        )
    }
}

class ScannerScreenNode : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        ScannerScreenContent(onBack = { navigator.pop() })
    }
}

class VisitorEntryScreenNode : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        VisitorEntryScreenContent(onBack = { navigator.pop() })
    }
}

class VisitorListScreenNode : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        VisitorListScreenContent(
            onBack = { navigator.pop() },
            onVisitorClick = { visitor ->
                navigator.push(VisitorDetailScreenNode(visitor))
            }
        )
    }
}

class VisitorDetailScreenNode(val visitor: Map<String, String>) : Screen {
    @Composable
    override fun Content() {
        val navigator = cafe.adriel.voyager.navigator.LocalNavigator.current ?: error("No Navigator")
        VisitorDetailScreenContent(
            visitor = visitor,
            role = data.SessionManager.userRole,
            onBack = { navigator.pop() }
        )
    }
}
