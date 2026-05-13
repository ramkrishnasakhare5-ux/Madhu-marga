package com.example.madhu_marga.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HiveDao {
    @Query("SELECT * FROM hives ORDER BY createdDate DESC")
    fun getAllHives(): Flow<List<Hive>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHive(hive: Hive): Long

    @Update
    suspend fun updateHive(hive: Hive)

    @Delete
    suspend fun deleteHive(hive: Hive)

    @Query("SELECT * FROM hives WHERE id = :id")
    suspend fun getHiveById(id: Int): Hive?
}

@Dao
interface InspectionDao {
    @Query("SELECT * FROM inspections WHERE hiveDbId = :hiveId ORDER BY date DESC")
    fun getInspectionsForHive(hiveId: Int): Flow<List<Inspection>>

    @Query("SELECT * FROM inspections ORDER BY date DESC")
    fun getAllInspections(): Flow<List<Inspection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspection(inspection: Inspection): Long

    @Delete
    suspend fun deleteInspection(inspection: Inspection)

    @Query("SELECT * FROM inspections WHERE hiveDbId = :hiveId ORDER BY date DESC LIMIT 1")
    suspend fun getLatestInspection(hiveId: Int): Inspection?
}

@Dao
interface HarvestDao {
    @Query("SELECT * FROM harvests WHERE hiveDbId = :hiveId ORDER BY date DESC")
    fun getHarvestsForHive(hiveId: Int): Flow<List<Harvest>>

    @Query("SELECT * FROM harvests ORDER BY date DESC")
    fun getAllHarvests(): Flow<List<Harvest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHarvest(harvest: Harvest): Long

    @Delete
    suspend fun deleteHarvest(harvest: Harvest)

    @Query("SELECT SUM(quantityKg) FROM harvests WHERE hiveDbId = :hiveId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalHarvestForPeriod(hiveId: Int, startDate: Long, endDate: Long): Double?

    @Query("SELECT SUM(quantityKg) FROM harvests WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalHarvestAllHivesForPeriod(startDate: Long, endDate: Long): Double?
}
