package com.masverr.proxy

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProxyScreen()
                }
            }
        }
    }
}

@Composable
fun ProxyScreen() {
    var ip by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var currentIp by remember { mutableStateOf("Cek IP...") }
    var status by remember { mutableStateOf("Terputus") }

    val context = androidx.compose.ui.platform.LocalContext.current

    fun fetchIp() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val url = URL("https://api.ipify.org")
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                val result = conn.inputStream.bufferedReader().readText()
                withContext(Dispatchers.Main) {
                    currentIp = result
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    currentIp = "Gagal ambil IP"
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchIp()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Mas Verr Proxy", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(text = "IP Saat Ini: $currentIp", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = ip,
            onValueChange = { ip = it },
            label = { Text("Proxy IP") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = port,
            onValueChange = { port = it },
            label = { Text("Port") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (status == "Terputus") {
                    val intent = VpnService.prepare(context)
                    if (intent != null) {
                        // Minta izin VPN
                    } else {
                        val serviceIntent = Intent(context, ProxyService::class.java).apply {
                            putExtra("PROXY_HOST", ip)
                            putExtra("PROXY_PORT", port.toIntOrNull() ?: 0)
                        }
                        context.startService(serviceIntent)
                        status = "Terhubung"
                    }
                } else {
                    val serviceIntent = Intent(context, ProxyService::class.java).apply {
                        action = "STOP"
                    }
                    context.startService(serviceIntent)
                    status = "Terputus"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (status == "Terputus") "Sambungkan" else "Putuskan")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Status: $status", style = MaterialTheme.typography.bodyMedium)
    }
}
