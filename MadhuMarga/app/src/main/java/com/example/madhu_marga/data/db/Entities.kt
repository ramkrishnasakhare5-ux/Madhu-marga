package com.example.madhu_marga.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hives")
data class Hive(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hiveId: String,
    val location: String,
    val createdDate: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "inspections")
data class Inspection(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hiveDbId: Int,
    val date: Long = System.currentTimeMillis(),
    val queenSeen: Boolean,
    val pestsSeen: Boolean,
    val activityLevel: String, // "High", "Medium", "Low"
    val honeyStores: String,   // "Good", "Moderate", "Low"
    val broodPattern: String,  // "Good", "Spotty", "None"
    val mitesSeen: Boolean,
    val notes: String = ""
)

@Entity(tableName = "harvests")
data class Harvest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hiveDbId: Int,
    val date: Long = System.currentTimeMillis(),
    val quantityKg: Double,
    val quality: String, // "Premium", "Standard", "Mixed"
    val notes: String = ""
)
