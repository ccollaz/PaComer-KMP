package com.unicauca.pacomer.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.ui.theme.*

@Composable
fun ProductCard(
    product: Product,
    quantity: Int,
    onCardClick: (Product) -> Unit,
    onAddClick: (Product) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onCardClick(product) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // TODO: Cambiaremos esto por Kamel/Coil3 Image después
            AsyncImage(

                model = product.imageUrl,
                contentDescription = "Imagen de ${product.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEEEEEE)),
                onError = { state ->
                    println("❌ ERROR en el producto '${product.name}'")
                    println("🔗 URL que intentó leer: '${product.imageUrl}'")
                    println("💥 Motivo del fallo: ${state.result.throwable.message}")
                    state.result.throwable.printStackTrace()
                }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatCurrency(product.price),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Black),
                        color = DarkGray
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(
                            visible = quantity > 0,
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .border(1.dp, PrimaryOrange, RoundedCornerShape(50))
                                    .background(Color.White, RoundedCornerShape(50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = quantity.toString(), color = PrimaryOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        IconButton(
                            onClick = { onAddClick(product) },
                            modifier = Modifier.size(32.dp).background(Color(0xFFFFF7ED), shape = RoundedCornerShape(50))
                        ) {
                            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Agregar", tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}