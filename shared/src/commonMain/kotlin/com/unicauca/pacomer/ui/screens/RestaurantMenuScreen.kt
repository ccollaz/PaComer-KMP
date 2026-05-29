package com.unicauca.pacomer.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.domain.model.Restaurant
import com.unicauca.pacomer.ui.components.*
import com.unicauca.pacomer.ui.viewmodel.SortOrder
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantMenuScreen(
    restaurant: Restaurant,
    filteredMenu: List<Product>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    sortOrder: SortOrder,
    priceRange: ClosedFloatingPointRange<Float>,
    onSortOrderChange: (SortOrder) -> Unit,
    onPriceRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    onClearFilters: () -> Unit,
    onBackClick: () -> Unit,
    onProductClick: (Product) -> Unit,
    onQuickAddClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    availableCategories: List<String>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    cartItems: List<CartItem>,
    cartTotalItems: Int,
    cartTotalPrice: Double,
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showPriceInfo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (cartItems.isEmpty()) {
            showPriceInfo = true
        }
    }

    LaunchedEffect(showPriceInfo) {
        if (showPriceInfo) {
            delay(5000L)
            showPriceInfo = false
        }
    }

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        topBar = {
            TopAppBar(
                title = { Text(text = restaurant.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { showPriceInfo = true }) {
                        Icon(imageVector = Icons.Rounded.Info, contentDescription = "Info", tint = Color(0xFFF97316))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = cartTotalItems > 0,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    CartBottomBar(
                        totalItems = cartTotalItems,
                        totalPrice = cartTotalPrice,
                        onCheckoutClick = onCartClick
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Reutilizando el SearchBar de FilterComponents.kt
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onFilterClick = { showFilterSheet = true }
            )

            // Reutilizando el CategoryList de FilterComponents.kt
            CategoryList(
                categories = availableCategories,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelect
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredMenu) { product ->
                    val quantity = cartItems
                        .filter { it.product.id == product.id }
                        .sumOf { it.quantity }

                    ProductCard(
                        product = product,
                        quantity = quantity,
                        onCardClick = { onProductClick(it) },
                        onAddClick = { onQuickAddClick(it) }
                    )
                }
            }
        }
    }

    if (showPriceInfo) {
        PriceInfoTooltip(onDismiss = { showPriceInfo = false })
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            currentSort = sortOrder,
            currentRange = priceRange,
            onSortChange = onSortOrderChange,
            onRangeChange = onPriceRangeChange,
            onClearFilters = onClearFilters,
            onDismiss = { showFilterSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    currentSort: SortOrder,
    currentRange: ClosedFloatingPointRange<Float>,
    onSortChange: (SortOrder) -> Unit,
    onRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filtros", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onClearFilters) {
                    Text("Limpiar", color = Color(0xFFF97316))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Ordenar por", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    title = "Menor precio",
                    isSelected = currentSort == SortOrder.PRICE_ASC,
                    onClick = { onSortChange(SortOrder.PRICE_ASC) }
                )
                FilterChip(
                    title = "Mayor precio",
                    isSelected = currentSort == SortOrder.PRICE_DESC,
                    onClick = { onSortChange(SortOrder.PRICE_DESC) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Rango de precios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatCurrency(currentRange.start.toDouble()), color = Color.Gray, fontSize = 14.sp)
                Text(formatCurrency(currentRange.endInclusive.toDouble()), color = Color.Gray, fontSize = 14.sp)
            }

            RangeSlider(
                value = currentRange,
                onValueChange = onRangeChange,
                valueRange = 0f..100000f,
                steps = 10,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFF97316),
                    activeTrackColor = Color(0xFFF97316)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text("Aplicar filtros", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PriceInfoTooltip(onDismiss: () -> Unit) {
    Popup(
        alignment = Alignment.TopEnd,
        offset = IntOffset(-20, 140),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = false)
    ) {
        Card(
            shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF374151)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.width(220.dp).padding(16.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Los precios que se visualizan son los mismos que ofrece el restaurante en su puesto físico.",
                    color = Color.White, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium
                )
            }
        }
    }
}