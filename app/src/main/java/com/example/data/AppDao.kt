package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    
    // --- MEDICINE / STOCK MANAGING ---
    @Query("SELECT * FROM medicines ORDER BY name ASC")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchMedicines(query: String): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Query("UPDATE medicines SET stockQuantity = :newStock WHERE id = :id")
    suspend fun updateMedicineStock(id: Int, newStock: Int)

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicine(id: Int)


    // --- ORDERS / DELIVERY TRACKING ---
    @Query("SELECT * FROM orders ORDER BY orderDate DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    fun getOrderById(orderId: Int): Flow<Order?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order): Long

    @Query("UPDATE orders SET status = :status, deliveryPartnerName = :partner, estimationTimeMinutes = :etaMinutes WHERE id = :id")
    suspend fun updateDeliveryStatus(id: Int, status: String, partner: String?, etaMinutes: Int)

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String)

    @Delete
    suspend fun deleteOrder(order: Order)


    // --- PRESCRIPTIONS ---
    @Query("SELECT * FROM prescriptions ORDER BY uploadDate DESC")
    fun getAllPrescriptions(): Flow<List<Prescription>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrescription(prescription: Prescription): Long

    @Query("UPDATE prescriptions SET status = :status, pharmacistNotes = :notes WHERE id = :id")
    suspend fun updatePrescriptionStatus(id: Int, status: String, notes: String?)
}
