package com.fatimachari.listadecompra.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatimachari.listadecompra.ui.theme.*

@Composable
fun WelcomeScreen(onEmpezar: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Fondo)
            .systemBarsPadding()
            .padding(24.dp)
    ) {

        // Logo y nombre de la aplicación
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(PrincipalClaro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ShoppingBasket,
                    contentDescription = null,
                    tint = Principal
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "MiCesta",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Texto
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Título y descripción
        Text(
            text = "Haz la compra en equipo",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Texto
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Organiza tus listas y compártelas con quien quieras.",
            fontSize = 16.sp,
            color = Gris
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Ventajas principales de la aplicación
        Ventaja(
            icono = Icons.Filled.Checklist,
            titulo = "Listas por categorías",
            descripcion = "Crea, edita y marca productos."
        )

        Ventaja(
            icono = Icons.Filled.Group,
            titulo = "Compártelas por correo",
            descripcion = "Invita a alguien y la editáis juntos."
        )

        Ventaja(
            icono = Icons.Filled.AutoAwesome,
            titulo = "Clasificación automática",
            descripcion = "\"Tomate\" va solo a Frutas y verduras."
        )

        Spacer(modifier = Modifier.weight(1f))

        // Botón para continuar
        Button(
            onClick = onEmpezar,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Principal
            )
        ) {
            Text(
                text = "Empezar",
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun Ventaja(
    icono: ImageVector,
    titulo: String,
    descripcion: String
) {
    Row(
        modifier = Modifier.padding(bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Icono de cada ventaja
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    PrincipalClaro,
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = Principal
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Texto de la ventaja
        Column {
            Text(
                text = titulo,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Texto
            )

            Text(
                text = descripcion,
                fontSize = 14.sp,
                color = Gris
            )
        }
    }
}