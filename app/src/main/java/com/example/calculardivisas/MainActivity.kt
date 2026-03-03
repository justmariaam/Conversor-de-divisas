package com.example.calculardivisas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculardivisas.ui.theme.CalcularDivisasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalcularDivisasTheme {
                CalculadoraDivisasApp()
            }
        }
    }
}

@Composable
fun CalculadoraDivisasApp() {

    var cantidad by remember { mutableStateOf("") }
    var monedaOrigen by remember { mutableStateOf("MXN") }
    var monedaDestino by remember { mutableStateOf("USD") }
    var resultado by remember { mutableStateOf("") }

    val monedas = listOf("MXN", "USD", "EUR")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(id = R.drawable.moneda),
            contentDescription = "Moneda",
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Calculador",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE85D75)
        )

        Text(
            text = "de divisas",
            fontSize = 22.sp,
            color = Color(0xFFE85D75)
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Ingresa cantidad") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        DropdownMoneda(
            label = "Moneda origen",
            monedaSeleccionada = monedaOrigen,
            monedas = monedas,
            onMonedaSelected = { monedaOrigen = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        DropdownMoneda(
            label = "Moneda destino",
            monedaSeleccionada = monedaDestino,
            monedas = monedas,
            onMonedaSelected = { monedaDestino = it }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val valor = cantidad.toDoubleOrNull()
                if (valor != null) {
                    val convertido = convertir(valor, monedaOrigen, monedaDestino)
                    resultado = "Resultado: %.2f $monedaDestino".format(convertido)
                } else {
                    resultado = "Ingresa una cantidad válida"
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF2B8A0)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Convertir",
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = resultado,
            fontSize = 20.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownMoneda(
    label: String,
    monedaSeleccionada: String,
    monedas: List<String>,
    onMonedaSelected: (String) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(text = label)

        Spacer(modifier = Modifier.height(4.dp))

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {

            OutlinedTextField(
                value = monedaSeleccionada,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                monedas.forEach { moneda ->
                    DropdownMenuItem(
                        text = { Text(moneda) },
                        onClick = {
                            onMonedaSelected(moneda)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

fun convertir(cantidad: Double, origen: String, destino: String): Double {

    val tasas = mapOf(
        "MXN" to 1.0,
        "USD" to 17.0,
        "EUR" to 18.5
    )

    val enPesos = cantidad * (tasas[origen] ?: 1.0)
    return enPesos / (tasas[destino] ?: 1.0)
}