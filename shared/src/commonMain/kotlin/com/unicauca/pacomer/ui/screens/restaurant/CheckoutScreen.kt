package com.unicauca.pacomer.ui.screens.restaurant

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.Restaurant
import com.unicauca.pacomer.domain.model.UserProfile
import com.unicauca.pacomer.ui.components.formatCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    restaurant: Restaurant,
    cartItems: List<CartItem>,
    cartTotalPrice: Double,
    userProfile: UserProfile?,
    onBackClick: () -> Unit,
    onConfirmOrder: (String) -> Unit,
    onEditDeliveryClick: () -> Unit
) {
    val groupedItems = remember(cartItems) { cartItems.groupBy { it.product } }

    var expandedPaymentMenu by remember { mutableStateOf(false) }
    val paymentOptions = listOf("Efectivo", "Nequi", "Bre-B")
    var selectedPayment by remember { mutableStateOf(paymentOptions[0]) }

    var showConfirmDialog by remember { mutableStateOf(false) }
    var countdown by remember { mutableStateOf(5) }

    LaunchedEffect(showConfirmDialog) {
        if (showConfirmDialog) {
            countdown = 5
            while (countdown > 0) {
                kotlinx.coroutines.delay(1000L)
                countdown--
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                title = { Text("Confirmar Pedido", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Atrás") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp).windowInsetsPadding(WindowInsets.navigationBars)) {
                    Button(
                        onClick = { showConfirmDialog = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Confirmar Pedido: ${formatCurrency(cartTotalPrice)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Datos de entrega", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                Text(
                    text = "Editar",
                    color = Color(0xFFF97316),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onEditDeliveryClick() }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp)) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Nombre completo", fontSize = 12.sp, color = Color.Gray)
                        Text(userProfile?.name?.takeIf { it.isNotBlank() } ?: "Toca 'Editar'", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF111827))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(Color(0xFFDCFCE7), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Phone, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp)) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Número de WhatsApp", fontSize = 12.sp, color = Color.Gray)
                        Text(userProfile?.whatsapp?.takeIf { it.isNotBlank() } ?: "Sin número", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF111827))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(Color(0xFFFFF7ED), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFF97316), modifier = Modifier.size(20.dp)) }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Dirección", fontSize = 12.sp, color = Color.Gray)
                        val fullAddress = if (userProfile != null && userProfile.address.isNotBlank()) {
                            "${userProfile.address}, ${userProfile.neighborhood}" + if (userProfile.details.isNotBlank()) " (${userProfile.details})" else ""
                        } else "Sin dirección de entrega"
                        Text(fullAddress, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF111827))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Método de pago", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827), modifier = Modifier.padding(bottom = 8.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).clickable { expandedPaymentMenu = true }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).background(Color(0xFF111827), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Payments, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(selectedPayment, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF111827))
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.Gray)
                }

                DropdownMenu(expanded = expandedPaymentMenu, onDismissRequest = { expandedPaymentMenu = false }, modifier = Modifier.background(Color.White)) {
                    paymentOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option, fontWeight = if (option == selectedPayment) FontWeight.Bold else FontWeight.Normal) },
                            onClick = { selectedPayment = option; expandedPaymentMenu = false }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val isTransfer = selectedPayment == "Nequi" || selectedPayment == "Bre-B"
            val transferAccount = if (selectedPayment == "Nequi") restaurant.accountNumberNequi else restaurant.accountNumberBreb
            val boxColor = if (isTransfer) Color(0xFFF3E8FF) else Color(0xFFDCFCE7)
            val borderColor = if (isTransfer) Color(0xFFD8B4FE) else Color(0xFF86EFAC)
            val iconColor = if (isTransfer) Color(0xFF9333EA) else Color(0xFF16A34A)
            val textColor = if (isTransfer) Color(0xFF581C87) else Color(0xFF14532D)

            Row(
                modifier = Modifier.fillMaxWidth().background(boxColor, RoundedCornerShape(16.dp)).border(1.dp, borderColor, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(imageVector = if (isTransfer) Icons.Rounded.AccountBalanceWallet else Icons.Rounded.Payments, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(if (isTransfer) "Transferencia a $selectedPayment" else "Pago Contra Entrega", fontWeight = FontWeight.Bold, color = textColor, fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
                    Text(if (isTransfer) "Transfiere al número $transferAccount.\nPor favor, envía el comprobante al restaurante cuando te contacten por WhatsApp." else "El valor de tu pedido será cobrado en efectivo al momento de la entrega.", color = textColor, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val totalItemsCount = cartItems.sumOf { it.quantity }
            Text("Resumen ($totalItemsCount items)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827), modifier = Modifier.padding(bottom = 8.dp))
            Column(
                modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(24.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                groupedItems.entries.forEach { (product, variations) ->
                    val groupQty = variations.sumOf { it.quantity }
                    val groupPrice = variations.sumOf { it.totalPrice }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.background(Color(0xFFF3F4F6), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) { Text("${groupQty}x", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.DarkGray) }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(product.name, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color(0xFF111827))
                        }
                        Text(formatCurrency(groupPrice), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFFEFF6FF), RoundedCornerShape(16.dp)).border(1.dp, Color(0xFFDBEAFE), RoundedCornerShape(16.dp)).padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("El costo de envío será cotizado por el restaurante. Te notificarán el valor total por WhatsApp. El pago se hará vía $selectedPayment.", color = Color(0xFF1E3A8A), fontSize = 12.sp, lineHeight = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Total productos", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFF111827))
                Text(formatCurrency(cartTotalPrice), fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFFF97316))
            }

            Spacer(modifier = Modifier.height(120.dp))
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            icon = { Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(32.dp)) },
            title = { Text("¿Estás seguro de tus datos?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF111827)) },
            text = { Text("Verifica especialmente que tu número de WhatsApp esté correcto, ya que el restaurante se comunicará exclusivamente por ese medio.", color = Color.DarkGray, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = { showConfirmDialog = false; onConfirmOrder(selectedPayment) },
                    enabled = countdown == 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF97316), disabledContainerColor = Color(0xFFFDBA74)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (countdown > 0) "Confirmar en $countdown" else "Sí, todo está correcto", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Revisar de nuevo", color = Color.Gray, fontWeight = FontWeight.Bold) }
            }
        )
    }
}