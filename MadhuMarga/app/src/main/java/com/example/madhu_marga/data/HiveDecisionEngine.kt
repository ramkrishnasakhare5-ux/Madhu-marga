package com.example.madhu_marga.data

import com.example.madhu_marga.data.db.Inspection

data class InterventionAlert(
    val severity: Severity,
    val title: String,
    val message: String,
    val action: String
)

enum class Severity { CRITICAL, WARNING, INFO }

object HiveDecisionEngine {

    fun analyzeInspection(inspection: Inspection): List<InterventionAlert> {
        val alerts = mutableListOf<InterventionAlert>()

        // Low Activity Alert (required by success criteria)
        if (inspection.activityLevel == "Low") {
            alerts.add(
                InterventionAlert(
                    severity = Severity.CRITICAL,
                    title = "🚨 Low Activity Detected",
                    message = "Your hive shows dangerously low bee activity. This may indicate a failing queen, disease, or pesticide exposure.",
                    action = "Inspect immediately: Check for queen presence, look for disease signs, and examine brood pattern."
                )
            )
        }

        // Queen missing alert
        if (!inspection.queenSeen && inspection.broodPattern == "None") {
            alerts.add(
                InterventionAlert(
                    severity = Severity.CRITICAL,
                    title = "👑 Queen Emergency",
                    message = "No queen seen and no brood present. Your colony may be queenless!",
                    action = "Introduce a new queen or a frame with eggs from a healthy colony within 24 hours."
                )
            )
        }

        // Mite infestation alert
        if (inspection.mitesSeen) {
            alerts.add(
                InterventionAlert(
                    severity = Severity.WARNING,
                    title = "🦠 Varroa Mite Alert",
                    message = "Mites detected during inspection. Left untreated, they can collapse the colony.",
                    action = "Perform a sugar roll or alcohol wash to assess mite load. Consider organic treatment (oxalic acid/formic acid)."
                )
            )
        }

        // Low honey stores
        if (inspection.honeyStores == "Low") {
            alerts.add(
                InterventionAlert(
                    severity = Severity.WARNING,
                    title = "🍯 Low Honey Stores",
                    message = "Honey reserves are critically low. Colony may starve, especially outside nectar flow.",
                    action = "Begin supplemental feeding with 2:1 sugar syrup or candy board immediately."
                )
            )
        }

        // Pests seen
        if (inspection.pestsSeen) {
            alerts.add(
                InterventionAlert(
                    severity = Severity.WARNING,
                    title = "🐛 Pests Detected",
                    message = "Pests such as small hive beetles or wax moths have been observed.",
                    action = "Install beetle traps. Ensure the colony is strong enough to defend itself. Reduce entrance size."
                )
            )
        }

        // Spotty brood pattern
        if (inspection.broodPattern == "Spotty") {
            alerts.add(
                InterventionAlert(
                    severity = Severity.WARNING,
                    title = "🔍 Spotty Brood Pattern",
                    message = "Irregular brood pattern detected — may indicate disease (AFB/EFB) or a failing queen.",
                    action = "Send a sample to a bee laboratory for disease testing. Check queen health."
                )
            )
        }

        // Good status tip
        if (alerts.isEmpty()) {
            alerts.add(
                InterventionAlert(
                    severity = Severity.INFO,
                    title = "✅ Hive is Healthy",
                    message = "All indicators look great! Your colony is thriving.",
                    action = "Continue regular inspections every 7–10 days during active season."
                )
            )
        }

        return alerts
    }

    fun getHarvestRecommendation(honeyStores: String, activityLevel: String): String {
        return when {
            honeyStores == "Good" && activityLevel == "High" ->
                "🍯 Great time to harvest! Honey supers appear full and activity is high."
            honeyStores == "Good" && activityLevel == "Medium" ->
                "Consider harvesting soon, but ensure enough stores remain for the colony."
            honeyStores == "Low" ->
                "Do NOT harvest now. Colony needs these stores to survive."
            else -> "Monitor for 1–2 more weeks before harvesting."
        }
    }

    fun getSplitRecommendation(activityLevel: String, queenSeen: Boolean, broodPattern: String): String {
        return when {
            activityLevel == "High" && queenSeen && broodPattern == "Good" ->
                "🐝 Excellent candidate for splitting! Colony is strong and queen is productive."
            activityLevel == "Medium" && queenSeen ->
                "Colony could be split in 2–3 weeks once it builds further strength."
            else ->
                "Not recommended for splitting at this time. Build colony strength first."
        }
    }
}
