package ojeda.carlos.calculadora_indice_masa_corporal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ojeda.carlos.calculadora_indice_masa_corporal.components.CardParaAltura
import ojeda.carlos.calculadora_indice_masa_corporal.components.CardParaPeso
import ojeda.carlos.calculadora_indice_masa_corporal.ui.theme.Calculadora_Indice_Masa_CorporalTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Calculadora_Indice_Masa_CorporalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    IMC(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun IMC(modifier: Modifier = Modifier) {
    // Estado
    var pesoTexto by remember { mutableStateOf("") }
    var alturaTexto by remember { mutableStateOf("") }

    var imc by remember { mutableDoubleStateOf(0.0) }
    var clasificacion by remember { mutableStateOf("") }
    var mostrarResultado by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    // Cambio de Texto
    val onPesoChange: (String) -> Unit = { pesoTexto = it }
    val onAlturaChange: (String) -> Unit = { alturaTexto = it }

    // Calcular
    val onCalcular: () -> Unit = {
        // Reemplazamos comas por puntos y limpiamos espacios
        val pesoLimpio = pesoTexto.replace(',', '.').trim()
        val alturaLimpia = alturaTexto.replace(',', '.').trim()

        val peso = pesoLimpio.toDoubleOrNull()
        val altura = alturaLimpia.toDoubleOrNull()

        if (peso != null && altura != null && peso > 0 && altura > 0) {
            imc = calcularIMC(peso, altura)
            clasificacion = clasificarIMC(imc)
            mensajeError = null
            mostrarResultado = true
        } else {
            mensajeError = "Por favor, ingresa números válidos mayores a cero."
            clasificacion = ""
            mostrarResultado = true
        }
    }

    // Limpiar
    val onLimpiar: () -> Unit = {
        pesoTexto = ""
        alturaTexto = ""
        imc = 0.0
        clasificacion = ""
        mostrarResultado = false
        mensajeError = null
    }

    IMCComposable(
        modifier = modifier.padding(16.dp),
        pesoTexto = pesoTexto,
        alturaTexto = alturaTexto,
        onPesoChange = onPesoChange,
        onAlturaChange = onAlturaChange,
        onCalcular = onCalcular,
        onLimpiar = onLimpiar
    )

    if (mostrarResultado) {
        val titulo = if (mensajeError != null) "Error" else "Resultado"
        val texto = if (mensajeError != null) mensajeError!! else String.format(Locale.US, "Tu IMC es: %.2f\n%s", imc, clasificacion)

        AlertDialog(
            onDismissRequest = { mostrarResultado = false },
            title = { Text(titulo) },
            text = { Text(texto) },
            confirmButton = {
                Button(onClick = { mostrarResultado = false }) { Text("Aceptar") }
            }
        )
    }
}

fun calcularIMC(pesoKg: Double, alturaCm: Double): Double {
    val alturaM = alturaCm / 100.0
    val resultado = pesoKg / (alturaM * alturaM)
    return String.format(Locale.US, "%.2f", resultado).toDouble()
}

fun clasificarIMC(imc: Double): String {
    return when {
        imc < 18.5 -> "Bajo Peso"
        imc < 25.0 -> "Peso Normal"
        else -> "Peso Alto"
    }
}

@Composable
fun IMCComposable(
    modifier: Modifier = Modifier,
    pesoTexto: String,
    alturaTexto: String,
    onPesoChange: (String) -> Unit,
    onAlturaChange: (String) -> Unit,
    onCalcular: () -> Unit,
    onLimpiar: () -> Unit
){
    Column(modifier = modifier.fillMaxSize()){
        Spacer(modifier = Modifier.height(30.dp))

        Box(modifier = Modifier.fillMaxSize().weight(0.1f), contentAlignment = Alignment.Center) {
            Text(text = "Calculadora IMC", fontSize = 24.sp)
        }

        Row(
            modifier = Modifier.fillMaxSize().weight(0.4f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ){
            CardParaPeso(pesoTexto = pesoTexto, onPesoChange = onPesoChange)
            CardParaAltura(alturaTexto = alturaTexto, onAlturaChange = onAlturaChange)
        }

        Box(modifier = Modifier.fillMaxSize().weight(0.2f), contentAlignment = Alignment.Center){
            Button(onClick = onCalcular) { Text(text = "Calcular", fontSize = 20.sp) }
        }

        Box(modifier = Modifier.fillMaxSize().weight(0.2f), contentAlignment = Alignment.TopCenter){
            Button(onClick = onLimpiar) { Text(text = "Limpiar", fontSize = 20.sp) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    Calculadora_Indice_Masa_CorporalTheme {
        // Nombres explícitos para los argumentos
        IMCComposable(
            modifier = Modifier,
            pesoTexto = "",
            alturaTexto = "",
            onPesoChange = {},
            onAlturaChange = {},
            onCalcular = {},
            onLimpiar = {}
        )
    }
}