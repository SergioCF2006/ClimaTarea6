package com.example.climatarea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.climatarea.model.ClimaResponse
import com.example.climatarea.network.RetrofitClient
import com.example.climatarea.location.obtenerUbicacionActual
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClimaApp(this)
        }
    }
}

@Composable
fun ClimaApp(activity: ComponentActivity) {
    var clima by remember { mutableStateOf<ClimaResponse?>(null) }
    var ciudadInput by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val apiKey = "eb1b84e899ab56f91f65a1f5061d3895"

    // Función para traducir descripciones o asignar iconos simples
    fun obtenerIcono(descripcion: String): String {
        return when {
            descripcion.contains("nube", true) -> "☁️"
            descripcion.contains("lluvia", true) -> "🌧️"
            descripcion.contains("sol", true) || descripcion.contains("claro", true) -> "☀️"
            else -> "🌤️"
        }
    }

    // Al iniciar, obtener clima de ubicación actual
    LaunchedEffect(Unit) {
        obtenerUbicacionActual(activity) { lat, lon ->
            scope.launch {
                try {
                    val respuesta = RetrofitClient.instancia.obtenerClimaPorCoordenadas(
                        lat = lat,
                        lon = lon,
                        apiKey = apiKey
                    )
                    clima = respuesta
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    // Usamos un Surface para el fondo
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF2F2F2) // Un gris claro y elegante
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            clima?.let {
                val desc = it.weather.firstOrNull()?.description ?: ""
                Text(text = it.name, style = MaterialTheme.typography.headlineLarge)
                Text(text = "${it.main.temp} °C", style = MaterialTheme.typography.displayMedium)
                Text(text = "${obtenerIcono(desc)} $desc", style = MaterialTheme.typography.headlineSmall)
                Text(text = "Humedad: ${it.main.humidity}%", style = MaterialTheme.typography.bodyLarge)
            } ?: Text("Buscando tu ubicación...")

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = ciudadInput,
                onValueChange = { ciudadInput = it },
                label = { Text("Nombre de la ciudad") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (ciudadInput.isNotEmpty()) {
                        scope.launch {
                            try {
                                val respuesta = RetrofitClient.instancia.obtenerClima(
                                    ciudad = ciudadInput,
                                    apiKey = apiKey
                                )
                                clima = respuesta
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buscar Clima")
            }
        }
    }
}
