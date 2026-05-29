package com.unicauca.pacomer

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.unicauca.pacomer.domain.model.Restaurant
import com.unicauca.pacomer.ui.screens.AboutScreen
import com.unicauca.pacomer.ui.screens.HomeScreen
import com.unicauca.pacomer.ui.screens.RestaurantMenuScreen
import com.unicauca.pacomer.ui.screens.restaurant.*
import com.unicauca.pacomer.ui.theme.PaComerTheme
import com.unicauca.pacomer.ui.viewmodel.RestaurantMenuViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.request.crossfade
import coil3.network.ktor3.KtorNetworkFetcherFactory

@Serializable
data class DetailScreenRoute(val productId: String)

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { add(KtorNetworkFetcherFactory()) }
            .crossfade(true)
            .build()
    }

    PaComerTheme {
        val viewModel = remember { RestaurantMenuViewModel() }
        val navController = rememberNavController()

        // Manejo multiplataforma de enlaces (Para WhatsApp)
        val uriHandler = LocalUriHandler.current

        // Manejo multiplataforma de mensajes (Reemplaza al Toast de Android)
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        fun showMessage(msg: String) {
            coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
        }

        // Datos observados
        val allRestaurants by viewModel.restaurantsList.collectAsState()
        var selectedRestaurant by remember { mutableStateOf<Restaurant?>(null) }
        val availableCategories by viewModel.availableCategories.collectAsState()
        val searchQuery by viewModel.searchQuery.collectAsState()
        val sortOrder by viewModel.sortOrder.collectAsState()
        val priceRange by viewModel.priceRange.collectAsState()
        val selectedCategory by viewModel.selectedCategory.collectAsState()
        val filteredMenu by viewModel.filteredMenu.collectAsState()
        val cartItems by viewModel.cartItems.collectAsState()
        val cartTotalItems by viewModel.cartTotalItems.collectAsState()
        val cartTotalPrice by viewModel.cartTotalPrice.collectAsState()
        val userProfile by viewModel.userProfile.collectAsState()
        val showOrderSuccessModal by viewModel.showOrderSuccessModal.collectAsState()

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home_screen",
                modifier = Modifier.padding(innerPadding)
            ) {
                // --- 0. PANTALLA DE INICIO ---
                composable("home_screen") {
                    HomeScreen(
                        restaurants = allRestaurants,
                        onRestaurantClick = { clickedRestaurant ->
                            if (clickedRestaurant.menu.isEmpty()) {
                                showMessage("Lo sentimos, menú no disponible por ahora")
                            } else {
                                selectedRestaurant = clickedRestaurant
                                navController.navigate("menu_screen")
                            }
                        },
                        onDismissSuccessModal = { viewModel.dismissOrderSuccess() },
                        showOrderSuccess = showOrderSuccessModal,
                        onAboutClick = { navController.navigate("about_screen") }
                    )
                }

                // --- 1. PANTALLA DEL MENÚ ---
                composable("menu_screen") {
                    selectedRestaurant?.let { currentRest ->
                        LaunchedEffect(currentRest.id) { viewModel.loadRestaurantData(currentRest.id) }
                        RestaurantMenuScreen(
                            restaurant = currentRest,
                            filteredMenu = filteredMenu,
                            searchQuery = searchQuery,
                            sortOrder = sortOrder,
                            priceRange = priceRange,
                            selectedCategory = selectedCategory,
                            availableCategories = availableCategories,
                            cartItems = cartItems,
                            cartTotalItems = cartTotalItems,
                            cartTotalPrice = cartTotalPrice,
                            onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                            onSortOrderChange = { viewModel.onSortOrderChanged(it) },
                            onPriceRangeChange = { viewModel.onPriceRangeChanged(it) },
                            onCategorySelect = { viewModel.onCategorySelected(it) },
                            onClearFilters = { viewModel.clearFilters() },
                            onBackClick = { navController.popBackStack() },
                            onProductClick = { navController.navigate(DetailScreenRoute(it.id)) },
                            onQuickAddClick = {
                                viewModel.addToCart(it)
                                showMessage("Añadiste 1x ${it.name}")
                            },
                            onCartClick = { navController.navigate("cart_screen") }
                        )
                    }
                }

                // --- 2. PANTALLA DE DETALLE ---
                composable<DetailScreenRoute> { backStackEntry ->
                    // ¡Magia! Extraemos el objeto completo de forma segura
                    val route = backStackEntry.toRoute<DetailScreenRoute>()
                    val productId = route.productId

                    val product = viewModel.getProductById(productId)

                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            onBackClick = { navController.popBackStack() },
                            onAddToCart = { cartItem ->
                                viewModel.addCartItemFull(cartItem)
                                showMessage("Añadiste: ${cartItem.quantity}x ${cartItem.product.name}")
                                navController.popBackStack()
                            }
                        )
                    }
                }

                // --- 3. PANTALLA DEL CARRITO ---
                composable("cart_screen") {
                    CartScreen(
                        cartItems = cartItems,
                        cartTotalPrice = cartTotalPrice,
                        onBackClick = { navController.popBackStack() },
                        onRemoveItem = { viewModel.removeCartItem(it) },
                        onRemoveProductGroup = { viewModel.removeAllOfProduct(it) },
                        onPlaceOrder = {
                            if (userProfile == null || userProfile!!.whatsapp.isBlank()) {
                                showMessage("Completa tus datos de entrega para continuar")
                                navController.navigate("edit_delivery_screen")
                            } else {
                                navController.navigate("checkout_screen")
                            }
                        }
                    )
                }

                // --- 4. PANTALLA DE CHECKOUT ---
                composable("checkout_screen") {
                    selectedRestaurant?.let { currentRest ->
                        CheckoutScreen(
                            restaurant = currentRest,
                            cartItems = cartItems,
                            cartTotalPrice = cartTotalPrice,
                            userProfile = userProfile,
                            onBackClick = { navController.popBackStack() },
                            onConfirmOrder = { _ ->
                                val mensaje = viewModel.generateWhatsAppMessage(currentRest.name)
                                val phoneNumber = currentRest.whatsappNumber

                                // Codificación manual KMP para URLs
                                val encodedMessage = mensaje
                                    .replace("%", "%25")
                                    .replace(" ", "%20")
                                    .replace("\n", "%0A")
                                    .replace("&", "%26")
                                    .replace("=", "%3D")

                                try {
                                    val url = "https://api.whatsapp.com/send?phone=57$phoneNumber&text=$encodedMessage"
                                    uriHandler.openUri(url) // Abre el navegador/WhatsApp en iOS y Android
                                    viewModel.clearCart()
                                    viewModel.triggerOrderSuccess()
                                    navController.popBackStack("home_screen", inclusive = false)
                                } catch (e: Exception) {
                                    showMessage("No se pudo abrir WhatsApp")
                                }
                            },
                            onEditDeliveryClick = { navController.navigate("edit_delivery_screen") }
                        )
                    }
                }

                // --- 5. EDITAR DATOS ---
                composable("edit_delivery_screen") {
                    EditDeliveryInfoScreen(
                        userProfile = userProfile,
                        onBackClick = { navController.popBackStack() },
                        onSaveClick = { n, w, d, b, det ->
                            viewModel.saveUserProfile(n, w, d, b, det)
                            showMessage("Datos guardados")
                            navController.popBackStack()
                        }
                    )
                }

                // --- 6. ACERCA DE ---
                composable("about_screen") {
                    AboutScreen(onBackClick = { navController.popBackStack() })
                }
            }
        }
    }
}