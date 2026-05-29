package com.unicauca.pacomer.ui.screens.restaurant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unicauca.pacomer.domain.model.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDeliveryInfoScreen(
    userProfile: UserProfile?,
    onBackClick: () -> Unit,
    onSaveClick: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(userProfile?.name ?: "") }
    var whatsapp by remember { mutableStateOf(userProfile?.whatsapp ?: "") }
    var address by remember { mutableStateOf(userProfile?.address ?: "") }
    var neighborhood by remember { mutableStateOf(userProfile?.neighborhood ?: "") }
    var details by remember { mutableStateOf(userProfile?.details ?: "") }

    val isFormValid = name.isNotBlank() && whatsapp.isNotBlank() && address.isNotBlank() && neighborhood.isNotBlank()

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                title = { Text("Datos de Entrega", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                        onClick = {
                            if (isFormValid) {
                                onSaveClick(name, whatsapp, address, neighborhood, details)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111827),
                            disabledContainerColor = Color(0xFFE5E7EB)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        enabled = isFormValid
                    ) {
                        Text(
                            text = "Guardar cambios",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isFormValid) Color.White else Color.Gray
                        )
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Text(
                text = "Ingresa tus datos reales para evitar contratiempos con la entrega de tu pedido.",
                color = Color.Gray,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            CustomInputField(
                value = name,
                onValueChange = { newValue -> name = newValue.filter { it.isLetter() || it.isWhitespace() } },
                label = "Nombre completo",
                placeholder = "Ej. María Gómez",
                icon = Icons.Rounded.Person,
                iconTint = Color.Gray
            )

            CustomInputField(
                value = whatsapp,
                onValueChange = { newValue -> if (newValue.length <= 10) { whatsapp = newValue.filter { it.isDigit() } } },
                label = "Número de WhatsApp",
                placeholder = "Ej. 3001234567",
                icon = Icons.Rounded.Phone,
                iconTint = Color(0xFF16A34A),
                keyboardType = KeyboardType.Number
            )

            HorizontalDivider(color = Color(0xFFF3F4F6), modifier = Modifier.padding(vertical = 8.dp))

            CustomInputField(
                value = address,
                onValueChange = { address = it },
                label = "Dirección",
                placeholder = "Ej. Calle 5 # 10-20",
                icon = Icons.Rounded.LocationOn,
                iconTint = Color(0xFFF97316)
            )

            CustomInputField(
                value = neighborhood,
                onValueChange = { neighborhood = it },
                label = "Barrio",
                placeholder = "Ej. Centro Histórico",
                icon = Icons.Rounded.Signpost,
                iconTint = Color(0xFFF97316)
            )

            CustomInputField(
                value = details,
                onValueChange = { details = it },
                label = "Detalles de entrega (Opcional)",
                placeholder = "Ej. Casa blanca rejas negras...",
                icon = Icons.Rounded.Info,
                iconTint = Color.Gray
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF111827), modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFF97316),
                unfocusedBorderColor = Color(0xFFE5E7EB),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color(0xFFF9FAFB)
            )
        )
    }
}