package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FormScreen()
                }
            }
        }
    }
}

@Composable
fun FormScreen() {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var grande by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var grandeError by remember { mutableStateOf(false) }

    // ✅ Instancia de Firestore
    val db = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Formulario Firebase",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                if (nameError && it.isNotBlank()) nameError = false
            },
            label = { Text("Name") },
            isError = nameError,
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        if (nameError) {
            Text(
                text = "El nombre es obligatorio",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = grande,
            onValueChange = {
                grande = it
                if (grandeError && it.isNotBlank()) grandeError = false
            },
            label = { Text("Grande") },
            singleLine = true,
            isError = grandeError,
            textStyle = LocalTextStyle.current.copy(fontSize = 24.sp),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
        )

        if (grandeError) {
            Text(
                text = "Este campo es obligatorio",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                nameError = name.isBlank()
                grandeError = grande.isBlank()

                if (!nameError && !grandeError) {
                    // ✅ Guardar datos en Firestore
                    val data = hashMapOf(
                        "nombre" to name,
                        "grande" to grande
                    )

                    db.collection("usuarios") // Nombre de la colección en Firebase
                        .add(data)
                        .addOnSuccessListener {
                            Toast.makeText(
                                context,
                                "Datos enviados correctamente ✅",
                                Toast.LENGTH_LONG
                            ).show()
                            Log.d("Firebase", "Datos guardados correctamente")
                            name = ""
                            grande = ""
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(
                                context,
                                "Error al enviar datos ❌",
                                Toast.LENGTH_LONG
                            ).show()
                            Log.w("Firebase", "Error al guardar datos", e)
                        }
                }
            },
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("Submit")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FormScreenPreview() {
    MyApplicationTheme {
        FormScreen()
    }
}
