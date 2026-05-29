package com.unicauca.pacomer.ui.screens.restaurant

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.ui.components.formatCurrency
import com.unicauca.pacomer.ui.theme.DarkGray
import com.unicauca.pacomer.ui.theme.PrimaryOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    cartTotalPrice: Double,
    onBackClick: () -> Unit,
    onRemoveItem: (CartItem) -> Unit,
    onRemoveProductGroup: (String) -> Unit,
    onPlaceOrder: () -> Unit
) {
    val groupedItems = remember(cartItems) { cartItems.groupBy { it.product } }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                title = { Text("Tu Pedido", fontWeight = FontWeight.Black) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp).windowInsetsPadding(WindowInsets.navigationBars),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total a pagar", color = Color.Gray, fontSize = 12.sp)
                            Text(formatCurrency(cartTotalPrice), color = DarkGray, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                        Button(
                            onClick = onPlaceOrder, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                        ) { Text("Hacer pedido", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                    }
                }
            }
        }
    ) { paddingValues ->
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Tu carrito está vacío", color = Color.Gray, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues), contentPadding = PaddingValues(bottom = 80.dp)) {
                items(groupedItems.entries.toList()) { (product, variations) ->
                    GroupedCartItemCard(
                        product = product, variations = variations,
                        onRemoveGroup = { productToDelete = product }, onRemoveItem = onRemoveItem
                    )
                }
            }
        }
    }

    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null }, containerColor = Color.White, shape = RoundedCornerShape(24.dp),
            title = { Text("Eliminar producto", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DarkGray) },
            text = { Text("¿Estás seguro de que deseas eliminar todas las variaciones de ${productToDelete?.name} del carrito?", color = Color.DarkGray, fontSize = 16.sp) },
            confirmButton = {
                Button(onClick = { productToDelete?.let { onRemoveProductGroup(it.id) }; productToDelete = null }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)), shape = RoundedCornerShape(12.dp)) {
                    Text("Sí, eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { productToDelete = null }) { Text("Cancelar", color = Color.Gray, fontWeight = FontWeight.Bold) } }
        )
    }
}

@Composable
fun GroupedCartItemCard(product: Product, variations: List<CartItem>, onRemoveGroup: () -> Unit, onRemoveItem: (CartItem) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val groupTotalQty = variations.sumOf { it.quantity }
    val groupTotalPrice = variations.sumOf { it.totalPrice }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFEEEEEE))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, fontWeight = FontWeight.Bold, color = DarkGray, fontSize = 16.sp)
                    Text("$groupTotalQty items • ${formatCurrency(groupTotalPrice)}", color = PrimaryOrange, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                IconButton(onClick = onRemoveGroup) { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Color.Red.copy(alpha = 0.7f)) }
                Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color.Gray)
            }
            AnimatedVisibility(visible = expanded, enter = expandVertically(), exit = shrinkVertically()) {
                Column(modifier = Modifier.fillMaxWidth().background(Color(0xFFF9FAFB)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    HorizontalDivider(color = Color(0xFFE5E7EB), modifier = Modifier.padding(bottom = 8.dp))
                    variations.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
                            Text("${item.quantity}x", fontWeight = FontWeight.Bold, color = DarkGray, modifier = Modifier.width(32.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                if (item.selectedExtras.isNotEmpty()) Text("Extras: " + item.selectedExtras.joinToString { it.name }, fontSize = 12.sp, color = Color.DarkGray) else Text("Sin extras", fontSize = 12.sp, color = Color.Gray)
                                if (item.notes.isNotBlank()) Text("Nota: ${item.notes}", fontSize = 12.sp, color = PrimaryOrange)
                                Text(formatCurrency(item.totalPrice), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkGray, modifier = Modifier.padding(top = 4.dp))
                            }
                            IconButton(onClick = { onRemoveItem(item) }, modifier = Modifier.size(32.dp)) { Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }
            }
        }
    }
}