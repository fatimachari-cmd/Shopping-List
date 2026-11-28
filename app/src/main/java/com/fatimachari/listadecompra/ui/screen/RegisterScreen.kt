package com.fatimachari.listadecompra.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatimachari.listadecompra.R
import com.fatimachari.listadecompra.ui.theme.*

@Composable
fun RegisterScreen(
    onRegister: (nombre: String, email: String, pass: String) -> Unit,
    onLogin: () -> Unit,
    cargando: Boolean = false,
    errorMsg: String? = null
) {

    // Datos que escribe el usuario
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var repetirContrasena by remember { mutableStateOf("") }

    // Mensaje de error del formulario
    var error by remember { mutableStateOf("") }

    val redondo = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
    ) {

        // Logo y nombre de la aplicación
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 24.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Blanco, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.login_header_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "MiCesta",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Principal
            )
        }

        // Formulario de registro
        Column(
            modifier = Modifier.padding(24.dp)
        ) {

            Text(
                text = "Crea tu cuenta",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Texto
            )

            Text(
                text = "Organiza tus compras y compártelas",
                fontSize = 14.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Nombre
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = Principal
                    )
                },
                shape = redondo,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Correo electrónico
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null,
                        tint = Principal
                    )
                },
                shape = redondo,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Contraseña
            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Principal
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                shape = redondo,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Repetir contraseña
            OutlinedTextField(
                value = repetirContrasena,
                onValueChange = { repetirContrasena = it },
                label = { Text("Repite la contraseña") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Principal
                    )
                },
                visualTransformation = PasswordVisualTransformation(),
                shape = redondo,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Mostrar errores
            val mensajeError = if (error.isNotEmpty()) error else errorMsg

            if (mensajeError != null) {
                Text(
                    text = mensajeError,
                    color = Rojo,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Crear cuenta
            Button(
                onClick = {

                    if (nombre == "" || correo == "" ||
                        contrasena == "" || repetirContrasena == ""
                    ) {
                        error = "Rellena todos los campos."

                    } else if (contrasena != repetirContrasena) {
                        error = "Las contraseñas no coinciden."

                    } else if (contrasena.length < 6) {
                        error = "La contraseña debe tener al menos 6 caracteres."

                    } else {
                        error = ""
                        onRegister(
                            nombre.trim(),
                            correo.trim(),
                            contrasena
                        )
                    }
                },
                shape = redondo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (cargando) {
                    Text("Cargando...", fontSize = 16.sp)
                } else {
                    Text(
                        text = "Crear cuenta",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Volver al inicio de sesión
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    color = Gris
                )

                TextButton(onClick = onLogin) {
                    Text(
                        text = "Inicia sesión",
                        color = Principal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}