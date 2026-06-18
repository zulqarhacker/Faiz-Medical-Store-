package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Medicine
import com.example.data.Order
import com.example.data.PharmacyRepository
import com.example.data.Prescription
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PharmacyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PharmacyRepository
    
    // Search & Filtering State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Database Flows
    val medicines: StateFlow<List<Medicine>>
    val orders: StateFlow<List<Order>>
    val prescriptions: StateFlow<List<Prescription>>

    // Cart Management
    val cart = mutableStateMapOf<Int, Int>() // MedicineId -> Quantity

    // Notification / Status Alerts
    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        val dao = database.appDao()
        repository = PharmacyRepository(dao)

        // Prepopulate stock in background if first run
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }

        // Clean query-based filtering of medicine list
        medicines = combine(_searchQuery, _selectedCategory, repository.allMedicines) { query, category, list ->
            list.filter { med ->
                (category == "All" || med.category == category) &&
                (med.name.contains(query, ignoreCase = true) || med.description.contains(query, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        orders = repository.allOrders.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

        prescriptions = repository.allPrescriptions.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    }

    // --- Search & Filter operations ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    // --- Cart operations ---
    fun addToCart(medicine: Medicine) {
        val currentQty = cart[medicine.id] ?: 0
        if (currentQty < medicine.stockQuantity) {
            cart[medicine.id] = currentQty + 1
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowSnackbar("${medicine.name} added to cart"))
            }
        } else {
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowSnackbar("Cannot exceed available stock (${medicine.stockQuantity})"))
            }
        }
    }

    fun removeFromCart(medicine: Medicine) {
        val currentQty = cart[medicine.id] ?: 0
        if (currentQty > 1) {
            cart[medicine.id] = currentQty - 1
        } else {
            cart.remove(medicine.id)
            viewModelScope.launch {
                _uiEvent.emit(UiEvent.ShowSnackbar("${medicine.name} removed from cart"))
            }
        }
    }

    fun clearCart() {
        cart.clear()
    }

    // --- Customer checkout flow ---
    fun checkoutCart(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        allMeds: List<Medicine>
    ) {
        if (cart.isEmpty()) return
        
        viewModelScope.launch {
            try {
                // Calculate details
                var total = 0.0
                val summaryItems = mutableListOf<String>()
                var prescriptionNeeded = false

                for ((medId, qty) in cart) {
                    val med = allMeds.find { it.id == medId }
                    if (med != null) {
                        total += med.price * qty
                        summaryItems.add("${med.name} (x$qty)")
                        if (med.requiresPrescription) {
                            prescriptionNeeded = true
                        }
                        
                        // Deduct stock in DB
                        val remainingStock = (med.stockQuantity - qty).coerceAtLeast(0)
                        repository.updateStock(medId, remainingStock)
                    }
                }

                val orderSummary = summaryItems.joinToString(", ")
                val newOrder = Order(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerAddress = customerAddress,
                    itemsSummary = orderSummary,
                    totalPrice = total,
                    status = if (prescriptionNeeded) "Awaiting Rx Approval" else "Pending Approval",
                    estimationTimeMinutes = 30 + (10..40).random() // Realistic Kasganj routing
                )

                repository.createOrder(newOrder)
                clearCart()
                _uiEvent.emit(UiEvent.OrderSuccess)
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Checkout failed: ${e.message}"))
            }
        }
    }

    // --- Prescription Upload flow ---
    fun uploadPrescription(
        patientName: String,
        patientPhone: String,
        notes: String,
        imagePath: String
    ) {
        viewModelScope.launch {
            try {
                val prescription = Prescription(
                    patientName = patientName,
                    patientPhone = patientPhone,
                    notes = notes,
                    imagePath = imagePath
                )
                repository.uploadPrescription(prescription)
                _uiEvent.emit(UiEvent.PrescriptionUploadSuccess)
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Upload failed: ${e.message}"))
            }
        }
    }

    // --- Manager Stock Operations ---
    fun addOrUpdateMedicineStock(
        id: Int = 0,
        name: String,
        description: String,
        price: Double,
        stock: Int,
        category: String,
        requiresPrescription: Boolean
    ) {
        viewModelScope.launch {
            try {
                val medicine = Medicine(
                    id = id,
                    name = name,
                    description = description,
                    price = price,
                    stockQuantity = stock,
                    category = category,
                    requiresPrescription = requiresPrescription
                )
                repository.insertMedicine(medicine)
                _uiEvent.emit(UiEvent.ShowSnackbar("Stock updated: $name"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed updating stock: ${e.message}"))
            }
        }
    }

    fun deleteMedicine(id: Int) {
        viewModelScope.launch {
            try {
                repository.deleteMedicine(id)
                _uiEvent.emit(UiEvent.ShowSnackbar("Item removed from stock list"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed to delete medicine: ${e.message}"))
            }
        }
    }

    // --- Manager Delivery Operations ---
    fun updateDeliveryDetails(
        orderId: Int,
        status: String,
        deliveryPartner: String?,
        etaMinutes: Int
    ) {
        viewModelScope.launch {
            try {
                repository.updateDeliveryStatus(orderId, status, deliveryPartner, etaMinutes)
                _uiEvent.emit(UiEvent.ShowSnackbar("Order #$orderId delivery updated to $status"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed updating delivery: ${e.message}"))
            }
        }
    }

    fun updateOrderStatus(orderId: Int, status: String) {
        viewModelScope.launch {
            try {
                repository.updateOrderStatus(orderId, status)
                _uiEvent.emit(UiEvent.ShowSnackbar("Order #$orderId status updated to $status"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed updating status: ${e.message}"))
            }
        }
    }

    fun updatePrescriptionStatus(id: Int, status: String, notes: String?) {
        viewModelScope.launch {
            try {
                repository.updatePrescriptionStatus(id, status, notes)
                _uiEvent.emit(UiEvent.ShowSnackbar("Prescription #$id marked as $status"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Failed updating prescription: ${e.message}"))
            }
        }
    }

    // Helper functions
    fun getCategories(medList: List<Medicine>): List<String> {
        return listOf("All") + medList.map { it.category }.distinct()
    }

    sealed interface UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent
        object OrderSuccess : UiEvent
        object PrescriptionUploadSuccess : UiEvent
    }
}
