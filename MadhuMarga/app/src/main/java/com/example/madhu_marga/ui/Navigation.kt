package com.example.madhu_marga.ui

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object HiveRegister : Screen("hive_register")
    object AddHive : Screen("add_hive")
    object HiveDetail : Screen("hive_detail/{hiveId}") {
        fun createRoute(hiveId: Int) = "hive_detail/$hiveId"
    }
    object AddInspection : Screen("add_inspection/{hiveId}") {
        fun createRoute(hiveId: Int) = "add_inspection/$hiveId"
    }
    object HarvestTracker : Screen("harvest_tracker")
    object AddHarvest : Screen("add_harvest/{hiveId}") {
        fun createRoute(hiveId: Int) = "add_harvest/$hiveId"
    }
    object FloraCalendar : Screen("flora_calendar")
    object InspectionAlerts : Screen("inspection_alerts/{hiveId}") {
        fun createRoute(hiveId: Int) = "inspection_alerts/$hiveId"
    }
}
