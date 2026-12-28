
package com.axiom.dark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF070B08)
private val Green = Color(0xFF39FF79)
private val Panel = Color(0xFF101A13)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AxiomDarkApp() }
    }
}

@Composable
fun AxiomDarkApp() {
    var selected by remember { mutableStateOf("DASHBOARD") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Black,
            surface = Panel,
            primary = Green
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Black)
                .padding(20.dp)
        ) {
            Text(
                "AXIOM DARK",
                color = Green,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "ANDROID CYBER DEFENSE",
                color = Green,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(28.dp))

            Text(
                selected,
                color = Green,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(18.dp))

            val modules = listOf(
                "NETWORK SCANNER",
                "PHONE SECURITY",
                "SYSTEM MONITOR",
                "PORT CHECKER",
                "AI ASSISTANT",
                "DARK TERMINAL"
            )

            modules.forEach { module ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { selected = module },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Panel
                    )
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            module,
                            color = Green,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "OPEN SECURITY MODULE",
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "STATUS: READY",
                color = Green,
                fontSize = 12.sp
            )
        }
    }
}
