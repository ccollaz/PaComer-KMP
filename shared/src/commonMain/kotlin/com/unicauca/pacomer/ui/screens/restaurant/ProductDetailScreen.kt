package com.unicauca.pacomer.ui.screens.restaurant

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.Extra
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.ui.components.formatCurrency
import com.unicauca.pacomer.ui.theme.DarkGray
import com.unicauca.pacomer.ui.theme.PrimaryOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    onBackClick: () -> Unit,
    onAddToCart: (CartItem) -> Unit
) {
    var quantity by remember { mutableStateOf(1) }
    var notes by remember { mutableStateOf("") }
    val selectedExtras = remember { mutableStateMapOf<String, Extra>() }

    val extrasPrice = selectedExtras.values.sumOf { it.price }
    val currentTotal = (product.price + extrasPrice) * quantity

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        // Capa 1: Imagen Placeholder (Hasta usar Kamel/Coil3)
        Box(
            modifier = Modifier.fillMaxWidth().height(280.dp).background(Color(0xFFE5E7EB)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent), 0f, 300f)
            ))
        }

        // Capa 2: Contenido
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Spacer(modifier = Modifier.height(250.dp))
            Surface(shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Text(text = product.name, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black), modifier = Modifier.weight(1f), lineHeight = 28.sp)
                        Text(text = formatCurrency(product.price), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black), color = PrimaryOrange, modifier = Modifier.padding(start = 16.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = product.description, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = Color(0xFFF3F4F6))

                    if (product.extras.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Text("Extras", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DarkGray)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("Opcional", color = Color.Gray, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        product.extras.forEach { extra ->
                            val isChecked = selectedExtras.containsKey(extra.id)
                            ExtraCheckboxOption(
                                name = extra.name, price = extra.price, isChecked = isChecked,
                                onCheckedChange = { checked -> if (checked) selectedExtras[extra.id] = extra else selectedExtras.remove(extra.id) }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text("Notas para la cocina", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    TextField(
                        value = notes, onValueChange = { notes = it },
                        placeholder = { Text("Ej. Sin cebolla...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().height(100.dp).border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(16.dp)),
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(120.dp))
                }
            }
        }

        // Capa 3: Botones Superiores
        Row(modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, end = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBackClick, modifier = Modifier.size(40.dp).background(Color.White.copy(alpha = 0.9f), CircleShape)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás", tint = Color.Black)
            }
        }

        // Capa 4: Barra Inferior
        Surface(modifier = Modifier.align(Alignment.BottomCenter), color = Color.White, shadowElevation = 16.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp).windowInsetsPadding(WindowInsets.navigationBars), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.height(56.dp).background(Color(0xFFF3F4F6), RoundedCornerShape(16.dp)).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.size(40.dp)) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.Gray) }
                    Text(text = quantity.toString(), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                    IconButton(onClick = { quantity++ }, modifier = Modifier.size(40.dp).background(Color.White, RoundedCornerShape(12.dp))) { Icon(Icons.Rounded.Add, contentDescription = null) }
                }
                Button(
                    onClick = { onAddToCart(CartItem(product, quantity, notes.ifBlank { "" }, selectedExtras.values.toList())) },
                    modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = DarkGray), shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Agregar • ${formatCurrency(currentTotal)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ExtraCheckboxOption(name: String, price: Double, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val bgColor = if (isChecked) Color(0xFFFFF7ED) else Color.Transparent
    val bdColor = if (isChecked) PrimaryOrange.copy(alpha = 0.3f) else Color(0xFFF3F4F6)

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).border(1.dp, bdColor, RoundedCornerShape(16.dp)).background(bgColor).clickable { onCheckedChange(!isChecked) }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(20.dp).border(2.dp, if (isChecked) PrimaryOrange else Color(0xFFD1D5DB), RoundedCornerShape(4.dp)).background(if (isChecked) PrimaryOrange else Color.Transparent, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) { if (isChecked) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp)) }
            Spacer(modifier = Modifier.width(12.dp))
            Text(name, fontWeight = FontWeight.Medium, color = DarkGray, fontSize = 14.sp)
        }
        Text("+${formatCurrency(price)}", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
    }
}