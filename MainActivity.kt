package com.axiom.dark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

private val bg = Color(0xFF070B08)
private val panel = Color(0xFF101A13)
private val neon = Color(0xFF39FF79)
private val muted = Color(0xFF9BB5A2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AxiomApp() }
    }
}

@Composable
private fun AxiomApp() {
    var page by remember { mutableStateOf("DASHBOARD") }
    var output by remember { mutableStateOf("AXIOM DARK initialized. Select a module.") }
    var host by remember { mutableStateOf("192.168.1.1") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    MaterialTheme(colorScheme = darkColorScheme(primary = neon, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("AXIOM DARK", color = neon, fontSize = 27.sp, fontWeight = FontWeight.Black); Text("ANDROID CYBER DEFENSE", color = muted, fontSize = 10.sp) }
                Text("● ONLINE", color = neon, fontSize = 11.sp)
            }
            Spacer(Modifier.height(22.dp))
            if (page == "DASHBOARD") {
                Text("SELECT MODULE", color = neon, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                listOf("NETWORK SNAPSHOT", "PORT CHECK", "PHONE SECURITY", "SYSTEM MONITOR", "AI ASSISTANT", "TERMINAL").chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { name ->
                            Card(Modifier.weight(1f).padding(bottom = 10.dp).clickable { page = name }, colors = CardDefaults.cardColors(containerColor = panel), shape = RoundedCornerShape(14.dp)) {
                                Column(Modifier.padding(15.dp)) { Text(name, color = neon, fontWeight = FontWeight.Bold, fontSize = 13.sp); Spacer(Modifier.height(6.dp)); Text("Open security module", color = muted, fontSize = 11.sp) }
                            }
                        }
                    }
                }
            } else {
                TextButton(onClick = { page = "DASHBOARD" }) { Text("← BACK", color = neon) }
                Text(page, color = neon, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                when (page) {
                    "NETWORK SNAPSHOT" -> Button(onClick = { output = "Network snapshot\nAndroid network access is restricted; use the port checker for a host you own.\nConnection permission: INTERNET" }) { Text("RUN SNAPSHOT") }
                    "PORT CHECK" -> {
                        OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Your own host / gateway") }, singleLine = true)
                        Button(enabled = !busy && host.isNotBlank(), onClick = { busy = true; scope.launch { output = withContext(Dispatchers.IO) { scanPorts(host.trim()) }; busy = false } }) { Text(if (busy) "CHECKING..." else "CHECK COMMON PORTS") }
                        Text("Only scan systems you own or have permission to test.", color = muted, fontSize = 11.sp)
                    }
                    "PHONE SECURITY" -> Button(onClick = { output = phoneAudit() }) { Text("RUN PHONE AUDIT") }
                    "SYSTEM MONITOR" -> Button(onClick = { output = systemSnapshot() }) { Text("REFRESH SNAPSHOT") }
                    "AI ASSISTANT" -> Text("AI connector is planned for a later version. No API key is required for this starter build.", color = muted)
                    else -> Text("Safe diagnostic mode. Arbitrary shell execution is intentionally disabled.", color = muted)
                }
            }
            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0B140E)), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(14.dp)) { Text("ACTIVITY / OUTPUT", color = neon, fontWeight = FontWeight.Bold, fontSize = 12.sp); Spacer(Modifier.height(8.dp)); Text(output, color = Color(0xFFC6E8D0), fontSize = 12.sp, lineHeight = 18.sp) }
            }
            Spacer(Modifier.height(16.dp))
            Text("AXIOM DARK v0.1.0 • Defensive use only", color = muted, fontSize = 10.sp)
        }
    }
}

private fun scanPorts(host: String): String {
    val ports = listOf(22, 53, 80, 443, 554, 8080)
    return buildString {
        append("PORT CHECK: $host\n")
        ports.forEach { port ->
            val state = try { Socket().use { it.connect(InetSocketAddress(host, port), 700) }; "OPEN" } catch (_: Exception) { "closed / filtered" }
            append("$port/tcp  $state\n")
        }
    }
}

private fun phoneAudit(): String {
    val rootCandidates = listOf("/system/bin/su", "/system/xbin/su", "/sbin/su")
    val rootHint = rootCandidates.any { java.io.File(it).exists() }
    return "PHONE SECURITY SNAPSHOT\nAndroid: ${android.os.Build.VERSION.RELEASE}\nDevice: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\nSDK: ${android.os.Build.VERSION.SDK_INT}\nRoot binary indicator: ${if (rootHint) "found (not proof of working root)" else "not found"}\n\nBasic non-invasive audit only."
}

private fun systemSnapshot(): String {
    val r = Runtime.getRuntime()
    val used = (r.totalMemory() - r.freeMemory()) / (1024 * 1024)
    return "APP PROCESS SNAPSHOT\nApp memory used: $used MB\nApp heap limit: ${r.maxMemory() / (1024 * 1024)} MB\nDevice: ${android.os.Build.MODEL}\nAndroid: ${android.os.Build.VERSION.RELEASE}\n\nAndroid restricts full system telemetry for ordinary apps."
}
