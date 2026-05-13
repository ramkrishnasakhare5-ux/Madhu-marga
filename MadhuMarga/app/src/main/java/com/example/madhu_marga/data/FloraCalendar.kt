package com.example.madhu_marga.data

data class FloraEntry(
    val month: String,
    val flowers: List<String>,
    val nectarFlow: String, // "High", "Medium", "Low"
    val tip: String
)

object FloraCalendar {
    val calendar = listOf(
        FloraEntry(
            month = "January",
            flowers = listOf("Mustard", "Sunflower (winter variety)", "Eucalyptus"),
            nectarFlow = "Medium",
            tip = "Mustard blooms are critical for winter colonies. Place hives near mustard fields."
        ),
        FloraEntry(
            month = "February",
            flowers = listOf("Mustard", "Coriander", "Safflower"),
            nectarFlow = "High",
            tip = "Peak mustard flow. Ensure supers are on. Ideal harvesting month in North India."
        ),
        FloraEntry(
            month = "March",
            flowers = listOf("Mango", "Litchi", "Jamun", "Coriander"),
            nectarFlow = "High",
            tip = "Mango bloom is very rewarding. This is a great time to split strong colonies."
        ),
        FloraEntry(
            month = "April",
            flowers = listOf("Litchi", "Jamun", "Teak", "Neem"),
            nectarFlow = "High",
            tip = "Litchi honey is highly valued. Consider moving hives near litchi orchards."
        ),
        FloraEntry(
            month = "May",
            flowers = listOf("Jamun", "Karanj", "Wild flowers"),
            nectarFlow = "Medium",
            tip = "Heat stress increases. Provide shade and water source near hives."
        ),
        FloraEntry(
            month = "June",
            flowers = listOf("Sesame", "Cotton", "Wild shrubs"),
            nectarFlow = "Low",
            tip = "Pre-monsoon dearth period. Feed colonies and watch for robbing."
        ),
        FloraEntry(
            month = "July",
            flowers = listOf("Coconut", "Cotton", "Tulsi"),
            nectarFlow = "Low",
            tip = "Monsoon period — reduce hive entrances to protect from humidity and pests."
        ),
        FloraEntry(
            month = "August",
            flowers = listOf("Cotton", "Sesame", "Sunflower"),
            nectarFlow = "Medium",
            tip = "Cotton honey season begins. Watch for pesticide use in cotton farms."
        ),
        FloraEntry(
            month = "September",
            flowers = listOf("Sunflower", "Niger seed", "Cotton"),
            nectarFlow = "High",
            tip = "Excellent sunflower flow in many states. Build colony strength now."
        ),
        FloraEntry(
            month = "October",
            flowers = listOf("Sunflower", "Buckwheat", "Fennel"),
            nectarFlow = "High",
            tip = "One of the best harvest months. Sunflower honey crystallizes fast."
        ),
        FloraEntry(
            month = "November",
            flowers = listOf("Mustard (early)", "Rapeseed", "Eucalyptus"),
            nectarFlow = "Medium",
            tip = "Prepare for winter flow. Check honey stores and colony strength."
        ),
        FloraEntry(
            month = "December",
            flowers = listOf("Mustard", "Eucalyptus", "Calendula"),
            nectarFlow = "Medium",
            tip = "Winter mustard flow begins. Provide wind breaks and insulate hive if needed."
        )
    )

    fun getCurrentMonthFlora(): FloraEntry {
        val monthIndex = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
        return calendar[monthIndex]
    }
}
