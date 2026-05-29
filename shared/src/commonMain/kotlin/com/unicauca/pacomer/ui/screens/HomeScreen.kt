package com.unicauca.pacomer.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unicauca.pacomer.domain.model.Restaurant
import com.unicauca.pacomer.ui.components.RestaurantCard
import org.jetbrains.compose.resources.painterResource
import pacomer.shared.generated.resources.Res
import pacomer.shared.generated.resources.logo_pacomer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    restaurants: List<Restaurant>,
    onRestaurantClick: (Restaurant) -> Unit,
    showOrderSuccess: Boolean,
    onDismissSuccessModal: () -> Unit,
    onAboutClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredRestaurants = restaurants.filter { restaurant ->
        restaurant.name.contains(searchQuery, ignoreCase = true) ||
                restaurant.description.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        containerColor = Color(0xFFFAFAFA) // Fondo gris muy claro
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding() // 👈 ¡ESTA LÍNEA HACE LA MAGIA!
        ) {
            // 1. CABECERA (Logo y Perfil)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // TODO: Reemplazar por Res.drawable.logo_pacomer más adelante
                    Image(
                        painter = painterResource(Res.drawable.logo_pacomer),
                        contentDescription = "Logo Pa' Comer",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Pa' comer", fontWeight = FontWeight.Black, fontSize = 24.sp, color = Color(0xFF111827))
                }

                IconButton(onClick = onAboutClick) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .border(1.dp, Color(0xFFE5E7EB), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = "Acerca de", tint = Color(0xFFF97316))
                    }
                }
            }

            // 2. BARRA DE BÚSQUEDA
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar restaurantes...", color = Color.Gray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFFF97316),
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                )
            )

            // 3. LISTA DE RESTAURANTES
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredRestaurants) { restaurant ->
                    RestaurantCard(restaurant = restaurant, onClick = { onRestaurantClick(restaurant) })
                }
            }
        }
    }

    if (showOrderSuccess) {
        AlertDialog(
            onDismissRequest = onDismissSuccessModal,
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(48.dp)) },
            title = {
                Text("¡Pedido Confirmado!", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Color(0xFF111827))
            },
            text = {
                Text(
                    "Tu pedido ha sido registrado con éxito. El restaurante se pondrá en contacto contigo muy pronto para terminar el proceso de logística de entrega.",
                    color = Color.DarkGray, fontSize = 15.sp, textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissSuccessModal,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text("Aceptar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        )
    }
}