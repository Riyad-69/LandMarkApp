package com.cse489.landmarkapp

enum class LandmarkInputError {
    TITLE_REQUIRED,
    INVALID_LATITUDE,
    LATITUDE_OUT_OF_RANGE,
    INVALID_LONGITUDE,
    LONGITUDE_OUT_OF_RANGE
}

object LandmarkInputValidator {

    fun validate(title: String, latitude: String, longitude: String): LandmarkInputError? {
        if (title.isBlank()) return LandmarkInputError.TITLE_REQUIRED

        val parsedLatitude = latitude.trim().toDoubleOrNull()
            ?: return LandmarkInputError.INVALID_LATITUDE
        if (!parsedLatitude.isFinite() || parsedLatitude !in -90.0..90.0) {
            return LandmarkInputError.LATITUDE_OUT_OF_RANGE
        }

        val parsedLongitude = longitude.trim().toDoubleOrNull()
            ?: return LandmarkInputError.INVALID_LONGITUDE
        if (!parsedLongitude.isFinite() || parsedLongitude !in -180.0..180.0) {
            return LandmarkInputError.LONGITUDE_OUT_OF_RANGE
        }

        return null
    }
}

fun LandmarkInputError.messageRes(): Int = when (this) {
    LandmarkInputError.TITLE_REQUIRED -> R.string.error_title_required
    LandmarkInputError.INVALID_LATITUDE -> R.string.error_latitude_invalid
    LandmarkInputError.LATITUDE_OUT_OF_RANGE -> R.string.error_latitude_range
    LandmarkInputError.INVALID_LONGITUDE -> R.string.error_longitude_invalid
    LandmarkInputError.LONGITUDE_OUT_OF_RANGE -> R.string.error_longitude_range
}
