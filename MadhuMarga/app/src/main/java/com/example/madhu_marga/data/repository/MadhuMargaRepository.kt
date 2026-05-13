package com.example.madhu_marga.data.repository

import com.example.madhu_marga.data.db.*
import kotlinx.coroutines.flow.Flow

class MadhuMargaRepository(
    private val hiveDao: HiveDao,
    private val inspectionDao: InspectionDao,
    private val harvestDao: HarvestDao
) {
    // Hive operations
    val allHives: Flow<List<Hive>> = hiveDao.getAllHives()

    suspend fun insertHive(hive: Hive): Long = hiveDao.insertHive(hive)
    suspend fun updateHive(hive: Hive) = hiveDao.updateHive(hive)
    suspend fun deleteHive(hive: Hive) = hiveDao.deleteHive(hive)
    suspend fun getHiveById(id: Int): Hive? = hiveDao.getHiveById(id)

    // Inspection operations
    fun getInspectionsForHive(hiveId: Int): Flow<List<Inspection>> =
        inspectionDao.getInspectionsForHive(hiveId)

    val allInspections: Flow<List<Inspection>> = inspectionDao.getAllInspections()

    suspend fun insertInspection(inspection: Inspection): Long =
        inspectionDao.insertInspection(inspection)

    suspend fun deleteInspection(inspection: Inspection) =
        inspectionDao.deleteInspection(inspection)

    suspend fun getLatestInspection(hiveId: Int): Inspection? =
        inspectionDao.getLatestInspection(hiveId)

    // Harvest operations
    fun getHarvestsForHive(hiveId: Int): Flow<List<Harvest>> =
        harvestDao.getHarvestsForHive(hiveId)

    val allHarvests: Flow<List<Harvest>> = harvestDao.getAllHarvests()

    suspend fun insertHarvest(harvest: Harvest): Long = harvestDao.insertHarvest(harvest)
    suspend fun deleteHarvest(harvest: Harvest) = harvestDao.deleteHarvest(harvest)

    suspend fun getTotalHarvestForPeriod(hiveId: Int, startDate: Long, endDate: Long): Double? =
        harvestDao.getTotalHarvestForPeriod(hiveId, startDate, endDate)

    suspend fun getTotalHarvestAllHivesForPeriod(startDate: Long, endDate: Long): Double? =
        harvestDao.getTotalHarvestAllHivesForPeriod(startDate, endDate)
}
