package com.example.ea.navigation

object Destinations {
    const val RECORD = "record"
    const val DEVICE = "device"
    const val PERSONAL = "personal"

    const val CHART = "chart"
    const val CHART_WITH_ARG = "chart/{recordId}"

    fun chart(recordId: Long): String = "chart/$recordId"
}
