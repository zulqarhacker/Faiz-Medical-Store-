package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val stockQuantity: Int,
    val category: String,
    val requiresPrescription: Boolean = false,
    val imageUrl: String? = null
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val itemsSummary: String, // e.g. "Paracetamol (x2), Cetirizine (x1)"
    val totalPrice: Double,
    val orderDate: Long = System.currentTimeMillis(),
    val status: String = "Pending Approval", // "Pending Approval", "Preparing", "Out for Delivery", "Delivered", "Cancelled"
    val deliveryPartnerName: String? = null,
    val estimationTimeMinutes: Int = 30,
    val prescriptionId: Int? = null // Reference to a prescription if ordered via prescription
)

@Entity(tableName = "prescriptions")
data class Prescription(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val patientPhone: String,
    val notes: String,
    val imagePath: String, // String representation of URI or placeholder image
    val uploadDate: Long = System.currentTimeMillis(),
    val status: String = "Reviewing", // "Reviewing", "Medicines Appended", "Completed", "Rejected"
    val pharmacistNotes: String? = null
)
