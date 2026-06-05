package com.unicauca.pacomer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unicauca.pacomer.data.local.DatabaseManager
import com.unicauca.pacomer.data.repository.MockRestaurantRepository
import com.unicauca.pacomer.domain.model.CartItem
import com.unicauca.pacomer.domain.model.Product
import com.unicauca.pacomer.domain.model.Restaurant
import com.unicauca.pacomer.domain.model.UserProfile
import com.unicauca.pacomer.ui.components.formatCurrency
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import com.unicauca.pacomer.data.repository.RestaurantRepository
import com.unicauca.pacomer.data.repository.provideRestaurantRepository
import kotlinx.coroutines.launch

enum class SortOrder { NONE, PRICE_ASC, PRICE_DESC }

class RestaurantMenuViewModel : ViewModel() {

    // --- REPOSITORIOS ---
    // Temporalmente usamos el Mock para no depender de Firebase en esta primera etapa
    private val repository: RestaurantRepository = provideRestaurantRepository()

    // --- ESTADOS DE DATOS ---
    private val _restaurantsList = MutableStateFlow<List<Restaurant>>(emptyList())
    val restaurantsList = _restaurantsList.asStateFlow()

    private val _currentMenu = MutableStateFlow<List<Product>>(emptyList())
    private var currentRestaurantId: String = ""

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    // --- ESTADOS DEL CARRITO ---
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems = _cartItems.asStateFlow()

    val cartTotalItems: StateFlow<Int> = _cartItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartTotalPrice: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // --- ESTADOS DE FILTROS Y BÚSQUEDA ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NONE)
    val sortOrder = _sortOrder.asStateFlow()

    private val _priceRange = MutableStateFlow(0f..100000f)
    val priceRange = _priceRange.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Todo")
    val selectedCategory = _selectedCategory.asStateFlow()

    // --- ESTADOS DE UI (MODALES) ---
    private val _showOrderSuccessModal = MutableStateFlow(false)
    val showOrderSuccessModal = _showOrderSuccessModal.asStateFlow()

    // --- LÓGICA REACTIVA ---
    val availableCategories: StateFlow<List<String>> = _currentMenu.map { menu ->
        if (menu.isEmpty()) listOf("Todo")
        else listOf("Todo") + menu.map { it.category }.distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Todo"))

    @OptIn(FlowPreview::class)
    val filteredMenu: StateFlow<List<Product>> = combine(
        _currentMenu,
        _searchQuery.debounce(300L),
        _sortOrder,
        _priceRange,
        _selectedCategory
    ) { menu, query, sort, range, category ->
        var result = menu.filter { product ->
            val matchesText = product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesPrice = product.price.toFloat() in range
            val matchesCategory = if (category == "Todo") true else product.category == category
            matchesText && matchesPrice && matchesCategory
        }

        when (sort) {
            SortOrder.PRICE_ASC -> result.sortedBy { it.price }
            SortOrder.PRICE_DESC -> result.sortedByDescending { it.price }
            else -> result
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        fetchRestaurants()
    }

    private fun fetchRestaurants() {
        // Ejecutamos la consulta en segundo plano para no congelar la pantalla
        viewModelScope.launch {
            // Escuchamos el Flow en tiempo real desde Firestore
            repository.getRestaurantsFlow().collect { listaDesdeFirestore ->
                // Actualizamos el estado de la UI con los datos reales
                _restaurantsList.value = listaDesdeFirestore
            }
        }
    }

    fun loadRestaurantData(restaurantId: String) {
        currentRestaurantId = restaurantId
        val menu = _restaurantsList.value.find { it.id == restaurantId }?.menu ?: emptyList()
        _currentMenu.value = menu

        // Cargamos el carrito guardado
        _cartItems.value = DatabaseManager.getCart()

        // Cargamos el perfil guardado
        _userProfile.value = DatabaseManager.getUserProfile()
    }

    fun saveUserProfile(name: String, whatsapp: String, address: String, neighborhood: String, details: String) {
        val newProfile = UserProfile(name, whatsapp, address, neighborhood, details)
        _userProfile.value = newProfile
        // Guardamos en persistencia local KMP
        DatabaseManager.saveUserProfile(newProfile)
    }

    fun addToCart(product: Product) {
        addCartItemFull(CartItem(product, 1, "", emptyList()))
    }

    fun addCartItemFull(item: CartItem) {
        val currentCart = _cartItems.value.toMutableList()
        val existingIndex = currentCart.indexOfFirst {
            it.product.id == item.product.id &&
                    it.notes == item.notes &&
                    it.selectedExtras.map { e -> e.id }.toSet() == item.selectedExtras.map { e -> e.id }.toSet()
        }

        if (existingIndex != -1) {
            val existing = currentCart[existingIndex]
            currentCart[existingIndex] = existing.copy(
                quantity = existing.quantity + item.quantity,
                notes = if (item.notes.isNotBlank()) item.notes else existing.notes
            )
        } else {
            currentCart.add(item)
        }
        _cartItems.value = currentCart

        DatabaseManager.saveCart(currentCart)
    }

    fun removeCartItem(itemToRemove: CartItem) {
        val currentList = _cartItems.value.toMutableList()
        currentList.remove(itemToRemove)
        _cartItems.value = currentList

        DatabaseManager.saveCart(currentList)
    }

    fun removeAllOfProduct(productId: String) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.product.id == productId }
        _cartItems.value = currentList

        DatabaseManager.saveCart(currentList)
    }

    fun clearCart() {
        _cartItems.value = emptyList()

        DatabaseManager.clearCart()
    }

    fun generateWhatsAppMessage(restaurantName: String): String {
        val profile = _userProfile.value
        val items = _cartItems.value
        val total = cartTotalPrice.value

        return buildString {
            append("*¡Nuevo Pedido - Pa' Comer! 🍔*\n\n")
            append("📍 *Restaurante:* $restaurantName\n")
            append("👤 *Cliente:* ${profile?.name ?: "Sin nombre"}\n")
            append("📍 *Dirección:* ${profile?.address ?: ""}, ${profile?.neighborhood ?: ""}\n")
            if (!profile?.details.isNullOrBlank()) {
                append("🏠 *Detalles:* ${profile?.details}\n")
            }
            append("📱 *WhatsApp:* ${profile?.whatsapp ?: ""}\n\n")

            append("🛒 *Detalle del pedido:*\n")
            items.forEach { item ->
                append("• ${item.quantity}x ${item.product.name}")
                if (item.selectedExtras.isNotEmpty()) {
                    val extras = item.selectedExtras.joinToString { it.name }
                    append(" (Extras: $extras)")
                }
                if (item.notes.isNotBlank()) {
                    append("\n   _Nota: ${item.notes}_")
                }
                append("\n")
            }

            append("\n💰 *TOTAL A PAGAR: ${formatCurrency(total)}*")
            append("\n\nGenerado desde la App Pa' Comer ✨")
        }
    }

    // --- FUNCIONES DE INTERFAZ ---
    fun onSearchQueryChanged(newQuery: String) { _searchQuery.value = newQuery }
    fun onSortOrderChanged(newOrder: SortOrder) { _sortOrder.value = newOrder }
    fun onPriceRangeChanged(newRange: ClosedFloatingPointRange<Float>) { _priceRange.value = newRange }
    fun onCategorySelected(newCategory: String) { _selectedCategory.value = newCategory }

    fun clearFilters() {
        _sortOrder.value = SortOrder.NONE
        _priceRange.value = 0f..100000f
        _selectedCategory.value = "Todo"
    }

    fun getProductById(productId: String): Product? = _currentMenu.value.find { it.id == productId }
    fun triggerOrderSuccess() { _showOrderSuccessModal.value = true }
    fun dismissOrderSuccess() { _showOrderSuccessModal.value = false }
}