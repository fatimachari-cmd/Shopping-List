package com.fatimachari.listadecompra.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatimachari.listadecompra.R
import com.fatimachari.listadecompra.ui.theme.*

@Composable
fun LoginScreen(
    onLogin: (email: String, pass: String) -> Unit,
    onRegister: () -> Unit,
    onGoogleClick: (() -> Unit)? = null,
    cargando: Boolean = false,
    errorMsg: String? = null
) {

    val focusManager = LocalFocusManager.current
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var verContrasena by remember { mutableStateOf(false) }
    var errorLocal by remember { mutableStateOf<String?>(null) }

    val errorMostrar = errorMsg ?: errorLocal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        // Logo
        Image(
            painter = painterResource(R.drawable.login_header_logo),
            contentDescription = "Logo MiCesta",
            modifier = Modifier.size(90.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.app_name),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Principal
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "¡Hola de nuevo!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Organiza tu compra de forma sencilla.",
            fontSize = 14.sp,
            color = Gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Correo electrónico
        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                errorLocal = null
            },
            label = { Text("Correo electrónico") },
            placeholder = { Text("ejemplo@correo.com") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = Principal
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Principal,
                focusedLabelColor = Principal,
                cursorColor = Principal
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Contraseña
        OutlinedTextField(
            value = contrasena,
            onValueChange = {
                contrasena = it
                errorLocal = null
            },
            label = { Text("Contraseña") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Principal
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = { verContrasena = !verContrasena }
                ) {
                    Icon(
                        imageVector = if (verContrasena) {
                            Icons.Default.Visibility
                        } else {
                            Icons.Default.VisibilityOff
                        },
                        contentDescription = "Mostrar u ocultar contraseña",
                        tint = Gris
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Principal,
                focusedLabelColor = Principal,
                cursorColor = Principal
            ),
            visualTransformation = if (verContrasena) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()

                    if (correo.isBlank() || contrasena.isBlank()) {
                        errorLocal = "Por favor ingresa tu correo y contraseña."
                    } else {
                        onLogin(correo.trim(), contrasena)
                    }
                }
            )
        )

        // Mensaje de error
        if (errorMostrar != null) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = errorMostrar,
                color = Rojo,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Iniciar sesión
        Button(
            onClick = {
                focusManager.clearFocus()

                if (correo.isBlank() || contrasena.isBlank()) {
                    errorLocal = "Por favor ingresa tu correo y contraseña."
                } else {
                    onLogin(correo.trim(), contrasena)
                }
            },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Principal
            )
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Iniciar sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Acceso con Google
        OutlinedButton(
            onClick = {
                focusManager.clearFocus()
                onGoogleClick?.invoke()
            },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Borde)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_google_logo),
                    contentDescription = "Google Logo",
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Continuar con Google",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Texto
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Ir al registro
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "¿Todavía no tienes cuenta?",
                fontSize = 14.sp,
                color = Texto
            )

            TextButton(onClick = onRegister) {
                Text(
                    text = "Regístrate",
                    color = Principal,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}