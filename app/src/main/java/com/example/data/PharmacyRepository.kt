package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PharmacyRepository(private val appDao: AppDao) {

    // --- MEDICINES ---
    val allMedicines: Flow<List<Medicine>> = appDao.getAllMedicines()

    fun searchMedicines(query: String): Flow<List<Medicine>> = appDao.searchMedicines(query)

    suspend fun insertMedicine(medicine: Medicine) {
        appDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        appDao.updateMedicine(medicine)
    }

    suspend fun updateStock(id: Int, newStock: Int) {
        appDao.updateMedicineStock(id, newStock)
    }

    suspend fun deleteMedicine(id: Int) {
        appDao.deleteMedicine(id)
    }

    // --- ORDERS ---
    val allOrders: Flow<List<Order>> = appDao.getAllOrders()

    fun getOrderById(orderId: Int): Flow<Order?> = appDao.getOrderById(orderId)

    suspend fun createOrder(order: Order): Long {
        return appDao.insertOrder(order)
    }

    suspend fun updateDeliveryStatus(orderId: Int, status: String, partner: String?, eta: Int) {
        appDao.updateDeliveryStatus(orderId, status, partner, eta)
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        appDao.updateOrderStatus(orderId, status)
    }

    suspend fun deleteOrder(order: Order) {
        appDao.deleteOrder(order)
    }

    // --- PRESCRIPTIONS ---
    val allPrescriptions: Flow<List<Prescription>> = appDao.getAllPrescriptions()

    suspend fun uploadPrescription(prescription: Prescription): Long {
        return appDao.insertPrescription(prescription)
    }

    suspend fun updatePrescriptionStatus(id: Int, status: String, notes: String?) {
        appDao.updatePrescriptionStatus(id, status, notes)
    }

    // --- STOCK PREPOPULATION ---
    suspend fun prepopulateIfEmpty() {
        val currentMedicines = allMedicines.first()
        if (currentMedicines.isEmpty()) {
            val list = listOf(
                Medicine(
                    name = "Paracetamol (Dolo 650)",
                    description = "Used to treat fever and mild to moderate pain.",
                    price = 15.00,
                    stockQuantity = 120,
                    category = "Pain Relief",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Amoxicillin 500mg",
                    description = "Broad spectrum penicillin antibiotic used for bacterial infections.",
                    price = 85.00,
                    stockQuantity = 45,
                    category = "Antibiotics",
                    requiresPrescription = true
                ),
                Medicine(
                    name = "Cetirizine 10mg (Okacet)",
                    description = "Antihistamine used block allergic runny nose, sneezing, and watery eyes.",
                    price = 22.00,
                    stockQuantity = 200,
                    category = "Allergies",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Asthalin Respirator Inhaler",
                    description = "Relieves breathing problems in asthma and COPD sufferers.",
                    price = 140.00,
                    stockQuantity = 25,
                    category = "Asthma Care",
                    requiresPrescription = true
                ),
                Medicine(
                    name = "Metformin 500mg (Glycomet)",
                    description = "Oral blood glucose-lowering drug for managing Type 2 Diabetes.",
                    price = 35.00,
                    stockQuantity = 110,
                    category = "Diabetes",
                    requiresPrescription = true
                ),
                Medicine(
                    name = "Benadryl Cough Syrup (100ml)",
                    description = "Provides fast relief from wet and dry cough, throat irritation.",
                    price = 105.00,
                    stockQuantity = 60,
                    category = "Cough & Cold",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Volini Fast Relief Spray (55g)",
                    description = "A powerful pain relief spray for muscle ache, joint pain, and sprains.",
                    price = 125.00,
                    stockQuantity = 38,
                    category = "Pain Relief",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Limcee Vitamin C 500mg",
                    description = "Chewable Orange tablets containing Vitamin C for immunity boost.",
                    price = 45.00,
                    stockQuantity = 300,
                    category = "Immunity & Vitamins",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "ORS Lemon Drink Sachet",
                    description = "Oral Rehydration Salts for instantly restoring body fluid and electrolytes.",
                    price = 18.00,
                    stockQuantity = 400,
                    category = "Wellness & Energy",
                    requiresPrescription = false
                ),
                Medicine(
                    name = "Pantocid 40mg",
                    description = "Reduces excess stomach acid and treats heartburn and GERD.",
                    price = 68.00,
                    stockQuantity = 150,
                    category = "Digestion & Acidity",
                    requiresPrescription = false
                )
            )
            for (medicine in list) {
                appDao.insertMedicine(medicine)
            }
        }
    }
}
