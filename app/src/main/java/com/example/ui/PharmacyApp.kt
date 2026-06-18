package com.example.ui

import android.app.Activity
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Medicine
import com.example.data.Order
import com.example.data.Prescription
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmacyApp(
    viewModel: PharmacyViewModel = viewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Collect States
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val prescriptions by viewModel.prescriptions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    
    // Local Navigation state of bottom tabs
    var currentTab by remember { mutableStateOf(PharmacyTab.BROWSE) }
    
    // Admin Toggle Mode
    var isManagerRole by remember { mutableStateOf(false) }
    
    // Sheets & Dialog states
    var showCartSheet by remember { mutableStateOf(false) }
    var showAddStockDialog by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var selectedOrderForDeliveryEdit by remember { mutableStateOf<Order?>(null) }
    
    // Observe UiEvents from ViewModel
    LaunchedEffect(key1 = true) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is PharmacyViewModel.UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is PharmacyViewModel.UiEvent.OrderSuccess -> {
                    showCheckoutDialog = false
                    showCartSheet = false
                    snackbarHostState.showSnackbar("Order placed successfully! Delivery is being prepared.")
                    currentTab = PharmacyTab.DELIVERY
                }
                is PharmacyViewModel.UiEvent.PrescriptionUploadSuccess -> {
                    snackbarHostState.showSnackbar("Prescription uploaded! Faiz staff is reviewing your Rx.")
                    currentTab = PharmacyTab.DELIVERY
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                title = {
                    Column {
                        Text(
                            text = "Faiz Medical Store",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.testTag("app_title")
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ganjdundwara, Kasganj",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    // Role switcher
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isManagerRole) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                                else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                            )
                            .clickable { isManagerRole = !isManagerRole }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isManagerRole) Icons.Filled.AdminPanelSettings else Icons.Outlined.Person,
                            contentDescription = "Role Mode",
                            tint = if (isManagerRole) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isManagerRole) "Manager Mode" else "Customer Mode",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isManagerRole) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!isManagerRole) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("customer_bottom_nav")
                ) {
                    NavigationBarItem(
                        selected = currentTab == PharmacyTab.BROWSE,
                        onClick = { currentTab = PharmacyTab.BROWSE },
                        icon = { Icon(Icons.Default.MedicalServices, contentDescription = "Medicines") },
                        label = { Text("Buy Medicines") },
                        modifier = Modifier.testTag("tab_browse")
                    )
                    NavigationBarItem(
                        selected = currentTab == PharmacyTab.PRESCRIPTION,
                        onClick = { currentTab = PharmacyTab.PRESCRIPTION },
                        icon = { Icon(Icons.Default.CloudUpload, contentDescription = "Upload Rx") },
                        label = { Text("Upload Rx") },
                        modifier = Modifier.testTag("tab_prescription")
                    )
                    NavigationBarItem(
                        selected = currentTab == PharmacyTab.DELIVERY,
                        onClick = { currentTab = PharmacyTab.DELIVERY },
                        icon = { Icon(Icons.Default.LocalShipping, contentDescription = "Track Delivery") },
                        label = { Text("Orders") },
                        modifier = Modifier.testTag("tab_delivery")
                    )
                }
            } else {
                // Manager Specific bottom navigation bar to split the dashboard
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                    modifier = Modifier.testTag("manager_bottom_nav")
                ) {
                    NavigationBarItem(
                        selected = currentTab == PharmacyTab.MANAGER_STOCK,
                        onClick = { currentTab = PharmacyTab.MANAGER_STOCK },
                        icon = { Icon(Icons.Default.Inventory, contentDescription = "Managed Stock") },
                        label = { Text("Manage Stock") },
                        modifier = Modifier.testTag("tab_manager_stock")
                    )
                    NavigationBarItem(
                        selected = currentTab == PharmacyTab.MANAGER_ORDERS,
                        onClick = { currentTab = PharmacyTab.MANAGER_ORDERS },
                        icon = { Icon(Icons.Default.FormatListBulleted, contentDescription = "Manage Orders") },
                        label = { Text("Track Deliveries") },
                        modifier = Modifier.testTag("tab_manager_orders")
                    )
                }
            }
        },
        floatingActionButton = {
            if (!isManagerRole) {
                if (currentTab == PharmacyTab.BROWSE && viewModel.cart.isNotEmpty()) {
                    ExtendedFloatingActionButton(
                        onClick = { showCartSheet = true },
                        icon = { Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart") },
                        text = { Text("View Cart (${viewModel.cart.values.sum()} items)") },
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.testTag("floating_cart_button")
                    )
                } else if (currentTab == PharmacyTab.PRESCRIPTION) {
                    ExtendedFloatingActionButton(
                        onClick = { currentTab = PharmacyTab.BROWSE },
                        icon = { Icon(Icons.Default.AddShoppingCart, contentDescription = "Shop") },
                        text = { Text("Go Purchase Medicines") },
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            } else {
                if (currentTab == PharmacyTab.MANAGER_STOCK) {
                    FloatingActionButton(
                        onClick = { showAddStockDialog = true },
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("add_item_fab")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add New Medicine Stock")
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Choose screen to display based on environment and tabs
            if (!isManagerRole) {
                when (currentTab) {
                    PharmacyTab.BROWSE -> {
                        BrowseMedicinesScreen(
                            medicines = medicines,
                            categories = viewModel.getCategories(medicines),
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            cart = viewModel.cart,
                            onQueryChange = { viewModel.updateSearchQuery(it) },
                            onSelectCategory = { viewModel.selectCategory(it) },
                            onAddToCart = { viewModel.addToCart(it) },
                            onRemoveFromCart = { viewModel.removeFromCart(it) }
                        )
                    }
                    PharmacyTab.PRESCRIPTION -> {
                        PrescriptionUploadScreen(
                            prescriptions = prescriptions,
                            onUploadPrescription = { name, phone, notes, rxType ->
                                viewModel.uploadPrescription(name, phone, notes, rxType)
                            }
                        )
                    }
                    PharmacyTab.DELIVERY -> {
                        CustomerOrdersScreen(
                            orders = orders,
                            prescriptions = prescriptions
                        )
                    }
                    else -> {
                        // Safe fallback inside role transitions
                        LaunchedEffect(Unit) { currentTab = PharmacyTab.BROWSE }
                    }
                }
            } else {
                // MANAGER NAVIGATION CONTROLS
                when (currentTab) {
                    PharmacyTab.MANAGER_STOCK -> {
                        ManagerStockScreen(
                            medicines = medicines,
                            onUpdateStock = { id, name, desc, price, qty, cat, rx ->
                                viewModel.addOrUpdateMedicineStock(id, name, desc, price, qty, cat, rx)
                            },
                            onDeleteMedicine = { viewModel.deleteMedicine(it) }
                        )
                    }
                    PharmacyTab.MANAGER_ORDERS -> {
                        ManagerOrdersScreen(
                            orders = orders,
                            prescriptions = prescriptions,
                            onUpdateDelivery = { order ->
                                selectedOrderForDeliveryEdit = order
                            },
                            onUpdateOrderStatus = { orderId, status ->
                                viewModel.updateOrderStatus(orderId, status)
                            },
                            onApprovedPrescription = { rxId, summaryNotes ->
                                viewModel.updatePrescriptionStatus(rxId, "Medicines Appended", summaryNotes)
                            }
                        )
                    }
                    else -> {
                        // Safe fallback inside role transitions
                        LaunchedEffect(Unit) { currentTab = PharmacyTab.MANAGER_STOCK }
                    }
                }
            }

            // --- DIALOGS & SHEETS ---

            // Custom Customer Cart Bottom Sheet
            if (showCartSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showCartSheet = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    modifier = Modifier.testTag("cart_bottom_sheet")
                ) {
                    CartContent(
                        cart = viewModel.cart,
                        medicines = medicines,
                        onAdd = { viewModel.addToCart(it) },
                        onRemove = { viewModel.removeFromCart(it) },
                        onClearAll = { viewModel.clearCart() },
                        onCheckoutClick = { showCheckoutDialog = true }
                    )
                }
            }

            // Customer Checkout details Dialog
            if (showCheckoutDialog) {
                CheckoutDialog(
                    onDismiss = { showCheckoutDialog = false },
                    cart = viewModel.cart,
                    medicines = medicines,
                    onConfirm = { name, phone, addr ->
                        viewModel.checkoutCart(name, phone, addr, medicines)
                    }
                )
            }

            // Admin: Add/Edit Medicine Stock Dialog
            if (showAddStockDialog) {
                AddEditMedicineDialog(
                    onDismiss = { showAddStockDialog = false },
                    onSave = { name, desc, price, qty, cat, rxReq ->
                        viewModel.addOrUpdateMedicineStock(
                            name = name,
                            description = desc,
                            price = price,
                            stock = qty,
                            category = cat,
                            requiresPrescription = rxReq
                        )
                        showAddStockDialog = false
                    }
                )
            }

            // Admin: Update Delivery & Assignment Dialog
            selectedOrderForDeliveryEdit?.let { order ->
                EditDeliveryDialog(
                    order = order,
                    onDismiss = { selectedOrderForDeliveryEdit = null },
                    onConfirm = { status, partner, eta ->
                        viewModel.updateDeliveryDetails(order.id, status, partner, eta)
                        selectedOrderForDeliveryEdit = null
                    }
                )
            }
        }
    }
}

enum class PharmacyTab {
    BROWSE, PRESCRIPTION, DELIVERY, MANAGER_STOCK, MANAGER_ORDERS
}

// ==========================================
// 1. CHOOSE & PURCHASE MEDICINES (BROWSE)
// ==========================================

@Composable
fun BrowseMedicinesScreen(
    medicines: List<Medicine>,
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    cart: Map<Int, Int>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddToCart: (Medicine) -> Unit,
    onRemoveFromCart: (Medicine) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        
        // Local Store Search & Banner Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Medical emergency accent cross icon using basic canvas
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Red.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            drawRect(color = Color.Red, topLeft = Offset(8.dp.toPx(), 0f), size = androidx.compose.ui.geometry.Size(4.dp.toPx(), 20.dp.toPx()))
                            drawRect(color = Color.Red, topLeft = Offset(0f, 8.dp.toPx()), size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 4.dp.toPx()))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Faiz Medical Store",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Ganjdundwara • Kasganj • Free Local Delivery",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onQueryChange,
                    prefix = { Icon(Icons.Default.Search, contentDescription = "Search", modifier = Modifier.padding(end = 4.dp)) },
                    placeholder = { Text("Search Medicines (e.g. Paracetamol, Dolo, Tablet)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medicine_search_bar"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    singleLine = true
                )
            }
        }

        // Pill categories row selector
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("category_chip_$category")
                )
            }
        }

        Divider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        // Stock listings
        if (medicines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = "Empty",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No medicines found.",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Try adjusting your search filters or add a medicine to stock.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(medicines) { med ->
                    MedicineCard(
                        medicine = med,
                        cartQty = cart[med.id] ?: 0,
                        onAdd = { onAddToCart(med) },
                        onRemove = { onRemoveFromCart(med) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp)) // Padding for FAB
                }
            }
        }
    }
}

@Composable
fun MedicineCard(
    medicine: Medicine,
    cartQty: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicine_card_${medicine.id}"),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = medicine.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = medicine.category,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                
                // Price indicator
                Text(
                    text = "₹${"%.2f".format(medicine.price)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body text
            Text(
                text = medicine.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badges & Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stock indicators
                Column {
                    if (medicine.requiresPrescription) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = "Prescription required",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Requires Rx",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    
                    Text(
                        text = if (medicine.stockQuantity > 0) "${medicine.stockQuantity} In Stock" else "Out of Stock",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (medicine.stockQuantity > 5) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                    )
                }

                // Add / Remove Cart Incrementor
                if (medicine.stockQuantity > 0) {
                    if (cartQty == 0) {
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .testTag("add_button_${medicine.id}")
                                .height(38.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = cartQty.toString(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(onClick = onAdd, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("Sold Out", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. PRESCRIPTION UPLOAD & REVIEW SCREEN
// ==========================================

@Composable
fun PrescriptionUploadScreen(
    prescriptions: List<Prescription>,
    onUploadPrescription: (name: String, phone: String, notes: String, rxType: String) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var patientPhone by remember { mutableStateOf("") }
    var docNotes by remember { mutableStateOf("") }
    
    // Choose pre-designed prescription samples for headless safety
    var rxType by remember { mutableStateOf("General Recovery Slip") }
    val mockRxTemplates = listOf("General Recovery Slip", "Pediatric Antibiotic Rx", "Chronic Care Sheet")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Upload Prescription (Rx)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Upload your doctor's slip. Faiz pharmacist will review and queue medicines for delivery.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Prescription Form Details",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = patientName,
                            onValueChange = { patientName = it },
                            label = { Text("Patient Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("patient_name_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = patientPhone,
                            onValueChange = { patientPhone = it },
                            label = { Text("Patient Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("patient_phone_input"),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = docNotes,
                            onValueChange = { docNotes = it },
                            label = { Text("Notes for Faiz Pharmacist") },
                            placeholder = { Text("e.g., Deliver generic alternatives, Call before dispatch") },
                            leadingIcon = { Icon(Icons.Default.StickyNote2, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prescription_notes"),
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Choose Simulated Rx Document",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        // Select mock templates
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            mockRxTemplates.forEach { template ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = 1.dp,
                                            color = if (rxType == template) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .background(
                                            if (rxType == template) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                            else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { rxType = template }
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    RadioButton(
                                        selected = rxType == template,
                                        onClick = { rxType = template },
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = template.split(" ")[0], // short name
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Render a beautiful interactive prescription sketch using Compose Canvas
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFCFDF2))
                                .border(1.dp, Color(0xFFE2E2D3), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            PrescriptionPreviewCanvas(rxType = rxType, name = patientName)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (patientName.isNotBlank() && patientPhone.isNotBlank()) {
                                    onUploadPrescription(patientName, patientPhone, docNotes, rxType)
                                    // Clear variables
                                    patientName = ""
                                    patientPhone = ""
                                    docNotes = ""
                                }
                            },
                            enabled = patientName.isNotBlank() && patientPhone.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prescription_submit_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = "Upload")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Upload Real Prescription", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "My Uploaded Prescriptions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (prescriptions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "No history of prescription uploads yet.",
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            fontStyle = FontStyle.Italic,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(prescriptions) { rx ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prescription_card_${rx.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rx #${rx.id} - ${rx.patientName}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    color = when (rx.status) {
                                        "Reviewing" -> Color(0xFFFBC02D).copy(alpha = 0.15f)
                                        "Medicines Appended" -> Color(0xFF2E7D32).copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = when (rx.status) {
                                        "Reviewing" -> Color(0xFFF57F17)
                                        "Medicines Appended" -> Color(0xFF2E7D32)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = rx.status,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Uploaded on ${android.text.format.DateFormat.format("dd MMM yyyy, hh:mm a", rx.uploadDate)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (rx.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Notes: \"${rx.notes}\"",
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            rx.pharmacistNotes?.let { feedback ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Pharmacist Feedback Stock Quote:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = feedback,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrescriptionPreviewCanvas(rxType: String, name: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Back lined paper
        val lineSpacing = 20.dp.toPx()
        var currentY = 15.dp.toPx()
        while (currentY < height) {
            drawLine(
                color = Color(0xFFECECEC),
                start = Offset(0f, currentY),
                end = Offset(width, currentY),
                strokeWidth = 1f
            )
            currentY += lineSpacing
        }

        // Draw Margin Red line
        drawLine(
            color = Color(0xFFFFCCCC),
            start = Offset(30.dp.toPx(), 0f),
            end = Offset(30.dp.toPx(), height),
            strokeWidth = 1.5f.dp.toPx()
        )

        // Draw Rx logo in blue
        drawLine(
            color = Color(0xFF0055A5),
            start = Offset(10.dp.toPx(), 10.dp.toPx()),
            end = Offset(22.dp.toPx(), 30.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = Color(0xFF0055A5),
            start = Offset(10.dp.toPx(), 30.dp.toPx()),
            end = Offset(22.dp.toPx(), 10.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = Color(0xFF0055A5),
            start = Offset(14.dp.toPx(), 25.dp.toPx()),
            end = Offset(25.dp.toPx(), 28.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )

        // Let's write simulated prescription instructions based on type
        // Note: Drawings just illustrate prescription lines and doctor signature.
    }
    
    // Draw Text in center-top
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 36.dp, top = 8.dp, end = 12.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Faiz Clinic & Diagnostics",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0055A5)
                )
                Text(
                    text = "Reg No: 40592",
                    fontSize = 9.sp,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Patient: ${if (name.isNotBlank()) name else "_____________"}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Body text
            when (rxType) {
                "General Recovery Slip" -> {
                    Text(text = "1. Tab. Paracetamol 650mg TDS x 3 days", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                    Text(text = "2. Cap. Pantocid 40mg od before breakfast", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                }
                "Pediatric Antibiotic Rx" -> {
                    Text(text = "1. Syr. Amoxicillin 125mg / 5ml - 5ml BD", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                    Text(text = "2. Syr. Cetirizine 2.5ml HS x 5 days", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                }
                else -> {
                    Text(text = "1. Inhaler Asthalin 100mcg - 2 puffs PRN", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                    Text(text = "2. Tab. Glycomet 500mg BD after meals", fontSize = 11.sp, color = Color.DarkGray, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Dr. S. Zama, MD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0055A5)
                    )
                    Text(
                        text = "(Authorized Digital Sign)",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. CUSTOMER ORDERS & DELIVERY LIVE TRACKING
// ==========================================

@Composable
fun CustomerOrdersScreen(
    orders: List<Order>,
    prescriptions: List<Prescription>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Track My Shipments",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Real-time routing status of your pharmacy dispatch in Ganjdundwara.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = "Empty",
                        modifier = Modifier
                            .size(72.dp)
                            .padding(bottom = 8.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    )
                    Text(
                        text = "No medicine orders yet.",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Buy some medicines from store or submit a prescription.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(orders) { order ->
                    OrderTrackingCard(order = order)
                }
            }
        }
    }
}

@Composable
fun OrderTrackingCard(order: Order) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Customer Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.id}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = android.text.format.DateFormat.format("hh:mm a, dd MMM", order.orderDate).toString(),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "₹${"%.2f".format(order.totalPrice)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ordered Items
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = order.itemsSummary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = order.customerAddress,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // LIVE TRACKING STEPS
            val statusList = listOf("Pending Approval", "Preparing", "Out for Delivery", "Delivered")
            val currentStatusIndex = statusList.indexOf(order.status).coerceAtLeast(0)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Local Delivery Status",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                // Render dynamic status row markers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    statusList.forEachIndexed { index, title ->
                        val isActive = index <= currentStatusIndex
                        val isCurrent = index == currentStatusIndex
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        color = when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            isActive -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isActive && !isCurrent) {
                                    Icon(Icons.Default.Check, contentDescription = "Done", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                } else {
                                    Text(
                                        text = (index + 1).toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isCurrent -> Color.White
                                            else -> Color.DarkGray
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = title.replace(" ", "\n"),
                                fontSize = 9.sp,
                                fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray,
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }
            }

            // Delivery Agent details card
            if (order.status == "Out for Delivery" || order.status == "Delivered") {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Moped, contentDescription = "Rider", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.deliveryPartnerName ?: "Faiz Store Local Agent",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Ganjdundwara Express Dispatch • ETA: ${order.estimationTimeMinutes} Mins",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. MANAGER ROLE: STOCK MANAGEMENT
// ==========================================

@Composable
fun ManagerStockScreen(
    medicines: List<Medicine>,
    onUpdateStock: (id: Int, name: String, desc: String, price: Double, qty: Int, cat: String, rxReq: Boolean) -> Unit,
    onDeleteMedicine: (id: Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Manager Shelf Inventory",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = "Add, delete, or restock available tablets, syrups, and injectables.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(medicines) { med ->
                ManagerMedicineStockCard(
                    medicine = med,
                    onUpdateStockQuantity = { newQty ->
                        onUpdateStock(med.id, med.name, med.description, med.price, newQty, med.category, med.requiresPrescription)
                    },
                    onDelete = { onDeleteMedicine(med.id) }
                )
            }
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun ManagerMedicineStockCard(
    medicine: Medicine,
    onUpdateStockQuantity: (Int) -> Unit,
    onDelete: () -> Unit
) {
    var editQty by remember { mutableStateOf(medicine.stockQuantity.toString()) }
    var isEditingStock by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manager_medicine_card_${medicine.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicine.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Category: ${medicine.category} • Price: ₹${medicine.price}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_${medicine.id}")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Current Stock count: ${medicine.stockQuantity}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (medicine.stockQuantity < 10) MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                )

                if (!isEditingStock) {
                    Button(
                        onClick = { isEditingStock = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Update Stock", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = editQty,
                            onValueChange = { editQty = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .width(70.dp)
                                .height(46.dp),
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        IconButton(
                            onClick = {
                                val value = editQty.toIntOrNull() ?: medicine.stockQuantity
                                onUpdateStockQuantity(value)
                                isEditingStock = false
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFE8F5E9), CircleShape)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Save", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. MANAGER ROLE: SERVICE ORDERS / ASSIGN DISPATCH
// ==========================================

@Composable
fun ManagerOrdersScreen(
    orders: List<Order>,
    prescriptions: List<Prescription>,
    onUpdateDelivery: (Order) -> Unit,
    onUpdateOrderStatus: (Int, String) -> Unit,
    onApprovedPrescription: (rxId: Int, notes: String) -> Unit
) {
    var showUnapprovedRxTab by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Pharmacy Control Center",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error
        )
        Text(
            text = "Track incoming store purchases, evaluate prescriptions, and update delivery agent nodes status.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tab sub selector
        TabRow(
            selectedTabIndex = if (showUnapprovedRxTab) 1 else 0,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
        ) {
            Tab(
                selected = !showUnapprovedRxTab,
                onClick = { showUnapprovedRxTab = false },
                text = { Text("Customer Orders (${orders.size})") }
            )
            Tab(
                selected = showUnapprovedRxTab,
                onClick = { showUnapprovedRxTab = true },
                text = { Text("Review Prescriptions (${prescriptions.count { it.status == "Reviewing" }})") }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (!showUnapprovedRxTab) {
            // Customer Orders List
            if (orders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No customer shipments registered.", color = Color.Gray, fontStyle = FontStyle.Italic)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(orders) { order ->
                        ManagerOrderCard(
                            order = order,
                            onUpdateClick = { onUpdateDelivery(order) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        } else {
            // Unapproved Rx evaluation
            val unapproved = prescriptions.filter { it.status == "Reviewing" }
            if (unapproved.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("All prescriptions evaluated & completed! ✅", color = Color.Gray, fontStyle = FontStyle.Italic)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(unapproved) { rx ->
                        ManagerRxReviewCard(
                            rx = rx,
                            onApprove = { matchedStockText ->
                                onApprovedPrescription(rx.id, matchedStockText)
                            }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun ManagerOrderCard(order: Order, onUpdateClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shipment #${order.id}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            
            Text(text = "Customer: ${order.customerName} (${order.customerPhone})", fontSize = 13.sp)
            Text(text = "Address: ${order.customerAddress}", fontSize = 12.sp, color = Color.Gray)
            Text(text = "Medicines: ${order.itemsSummary}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(text = "Revenue: ₹${"%.2f".format(order.totalPrice)}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.EditRoad, contentDescription = "Update route")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Modify Delivery & Dispatch Details", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ManagerRxReviewCard(rx: Prescription, onApprove: (String) -> Unit) {
    var pharmacistFeedbackQuote by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Prescription Review #${rx.id}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = "Patient: ${rx.patientName} (${rx.patientPhone})", fontSize = 13.sp)
            Text(text = "Request Notes: \"${rx.notes}\"", fontSize = 13.sp, color = Color.Gray, fontStyle = FontStyle.Italic)

            Spacer(modifier = Modifier.height(10.dp))

            // Canvas drawing previews
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(Color(0xFFFCFDF2))
                    .border(1.dp, Color(0xFFE2E2D3))
            ) {
                PrescriptionPreviewCanvas(rxType = rx.imagePath, name = rx.patientName)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Text input for matched stock quotation
            OutlinedTextField(
                value = pharmacistFeedbackQuote,
                onValueChange = { pharmacistFeedbackQuote = it },
                label = { Text("Quotation (e.g. Paracetamol x2, ORS x1. Cost: ₹48.00)") },
                placeholder = { Text("Enter calculated medicines and cost to assign to client") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (pharmacistFeedbackQuote.isNotBlank()) {
                        onApprove(pharmacistFeedbackQuote)
                        pharmacistFeedbackQuote = ""
                    }
                },
                enabled = pharmacistFeedbackQuote.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Done")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Approve & Quote Medicines to Cart", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 6. HELPER COMPONENTS & DIALOG VIEWS
// ==========================================

@Composable
fun CartContent(
    cart: Map<Int, Int>,
    medicines: List<Medicine>,
    onAdd: (Medicine) -> Unit,
    onRemove: (Medicine) -> Unit,
    onClearAll: () -> Unit,
    onCheckoutClick: () -> Unit
) {
    val cartItems = cart.mapNotNull { entry ->
        val med = medicines.find { it.id == entry.key }
        if (med != null) med to entry.value else null
    }
    
    val totalCost = cartItems.sumOf { it.first.price * it.second }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Shopping Basket",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Clear Cart",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                fontSize = 13.dp.value.sp,
                modifier = Modifier.clickable { onClearAll() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Your cart is empty.", color = Color.Gray, fontStyle = FontStyle.Italic)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(cartItems) { (med, qty) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(med.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("₹${med.price} each", fontSize = 12.sp, color = Color.Gray)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            IconButton(onClick = { onRemove(med) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = qty.toString(),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = { onAdd(med) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // Pricing summary details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subtotal", fontWeight = FontWeight.Medium)
                Text("₹${"%.2f".format(totalCost)}")
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Estimated Delivery (Local Ganjdundwara)", fontWeight = FontWeight.Medium, color = Color.Gray, fontSize = 13.sp)
                Text("FREE", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Pay Amount", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("₹${"%.2f".format(totalCost)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onCheckoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_confirm_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Proceed to Dispatch Checkout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun Icon(imageVector: androidx.compose.ui.graphics.vector.ImageVector, contentDescription: String?, size: Int) {
    Icon(imageVector, contentDescription, modifier = Modifier.size(size.dp))
}

@Composable
fun CheckoutDialog(
    onDismiss: () -> Unit,
    cart: Map<Int, Int>,
    medicines: List<Medicine>,
    onConfirm: (name: String, phone: String, address: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("Main Bazar Road, Ganjdundwara, Kasganj") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Faiz Store Courier Checkout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Register destination address within Ganjdundwara block.", fontSize = 12.sp, color = Color.Gray)
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth().testTag("checkout_name")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Your Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("checkout_phone")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Local Delivery Address") },
                    modifier = Modifier.fillMaxWidth().testTag("checkout_address"),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()) {
                        onConfirm(name, phone, address)
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank(),
                modifier = Modifier.testTag("checkout_submit")
            ) {
                Text("Confirm Delivery Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddEditMedicineDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, desc: String, price: Double, qty: Int, category: String, rxRequired: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tablets") }
    var rxReq by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add / Restock Stock") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Medicine Name") },
                        modifier = Modifier.fillMaxWidth().testTag("stock_item_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth().testTag("stock_item_desc")
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("stock_item_price")
                        )
                        OutlinedTextField(
                            value = qty,
                            onValueChange = { qty = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("stock_item_qty")
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { rxReq = !rxReq }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(checked = rxReq, onCheckedChange = { rxReq = it })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Requires doctor prescription?")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = price.toDoubleOrNull() ?: 0.0
                    val q = qty.toIntOrNull() ?: 0
                    if (name.isNotBlank()) {
                        onSave(name, desc, p, q, category, rxReq)
                    }
                },
                enabled = name.isNotBlank() && price.isNotBlank() && qty.isNotBlank()
            ) {
                Text("Insert Stock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Discard")
            }
        }
    )
}

@Composable
fun EditDeliveryDialog(
    order: Order,
    onDismiss: () -> Unit,
    onConfirm: (status: String, partner: String?, eta: Int) -> Unit
) {
    var status by remember { mutableStateOf(order.status) }
    var partner by remember { mutableStateOf(order.deliveryPartnerName ?: "Amit Kumar") }
    var eta by remember { mutableStateOf(order.estimationTimeMinutes.toString()) }

    val progresses = listOf("Pending Approval", "Preparing", "Out for Delivery", "Delivered", "Cancelled")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modify Delivery Node #${order.id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Live updates are push notification enabled for client.", fontSize = 11.sp, color = Color.Gray)
                
                // Status Dropdown selector simulator
                Text("Route Status Node:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(progresses) { item ->
                        Row(
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (status == item) MaterialTheme.colorScheme.primary else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (status == item) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { status = item }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = item, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = partner,
                    onValueChange = { partner = it },
                    label = { Text("Delivery Agent Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = eta,
                    onValueChange = { eta = it },
                    label = { Text("Est. Minutes Arrival") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(status, partner, eta.toIntOrNull() ?: 30)
                }
            ) {
                Text("Confirm Dispatches")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    )
}
