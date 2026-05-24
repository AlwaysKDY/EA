package com.example.ea.navigation

object Destinations {
    const val RECORD = "record"
    const val DEVICE = "device"
    const val PERSONAL = "personal"
    const val DOCTOR = "doctor"

    const val CHART_WITH_ARG = "chart/{recordId}"
    const val PET_PHOTOS_WITH_ARG = "pet_photos/{petId}/{petName}"

    fun chart(recordId: Long): String = "chart/$recordId"
    fun petPhotos(petId: Int, petName: String): String = "pet_photos/$petId/$petName"
}
