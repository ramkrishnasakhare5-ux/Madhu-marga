package com.example.madhu_marga.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.madhu_marga.data.db.*
import com.example.madhu_marga.data.repository.MadhuMargaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MadhuMargaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = MadhuMargaRepository(
        db.hiveDao(), db.inspectionDao(), db.harvestDao()
    )

    val allHives: StateFlow<List<Hive>> = repository.allHives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allInspections: StateFlow<List<Inspection>> = repository.allInspections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHarvests: StateFlow<List<Harvest>> = repository.allHarvests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Hive ---
    fun insertHive(hive: Hive) = viewModelScope.launch { repository.insertHive(hive) }
    fun deleteHive(hive: Hive) = viewModelScope.launch { repository.deleteHive(hive) }

    fun getInspectionsForHive(hiveId: Int): Flow<List<Inspection>> =
        repository.getInspectionsForHive(hiveId)

    fun getHarvestsForHive(hiveId: Int): Flow<List<Harvest>> =
        repository.getHarvestsForHive(hiveId)

    // --- Inspection ---
    fun insertInspection(inspection: Inspection) =
        viewModelScope.launch { repository.insertInspection(inspection) }

    fun deleteInspection(inspection: Inspection) =
        viewModelScope.launch { repository.deleteInspection(inspection) }

    // --- Harvest ---
    fun insertHarvest(harvest: Harvest) =
        viewModelScope.launch { repository.insertHarvest(harvest) }

    fun deleteHarvest(harvest: Harvest) =
        viewModelScope.launch { repository.deleteHarvest(harvest) }

    // --- Stats ---
    suspend fun getYearlyHarvest(year: Int): Double {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, 0, 1, 0, 0, 0)
        val start = cal.timeInMillis
        cal.set(year, 11, 31, 23, 59, 59)
        val end = cal.timeInMillis
        return repository.getTotalHarvestAllHivesForPeriod(start, end) ?: 0.0
    }

    suspend fun getHiveYearlyHarvest(hiveId: Int, year: Int): Double {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, 0, 1, 0, 0, 0)
        val start = cal.timeInMillis
        cal.set(year, 11, 31, 23, 59, 59)
        val end = cal.timeInMillis
        return repository.getTotalHarvestForPeriod(hiveId, start, end) ?: 0.0
    }
}

class MadhuMargaViewModelFactory(private val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MadhuMargaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MadhuMargaViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
