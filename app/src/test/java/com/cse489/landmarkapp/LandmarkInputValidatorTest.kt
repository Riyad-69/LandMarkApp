package com.cse489.landmarkapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LandmarkInputValidatorTest {

    @Test
    fun acceptsSignedCoordinatesAndValidBoundaries() {
        assertNull(LandmarkInputValidator.validate("  Landmark  ", "-90", "+180"))
        assertNull(LandmarkInputValidator.validate("Landmark", "23.6850", "-180.0"))
    }

    @Test
    fun requiresATitle() {
        assertEquals(
            LandmarkInputError.TITLE_REQUIRED,
            LandmarkInputValidator.validate("  ", "23.5", "90.0")
        )
    }

    @Test
    fun rejectsInvalidLatitude() {
        assertEquals(
            LandmarkInputError.INVALID_LATITUDE,
            LandmarkInputValidator.validate("Place", "north", "90.0")
        )
    }

    @Test
    fun rejectsLatitudeOutsideRangeAndNonFiniteValues() {
        assertEquals(
            LandmarkInputError.LATITUDE_OUT_OF_RANGE,
            LandmarkInputValidator.validate("Place", "-90.1", "90.0")
        )
        assertEquals(
            LandmarkInputError.LATITUDE_OUT_OF_RANGE,
            LandmarkInputValidator.validate("Place", "NaN", "90.0")
        )
    }

    @Test
    fun rejectsInvalidLongitude() {
        assertEquals(
            LandmarkInputError.INVALID_LONGITUDE,
            LandmarkInputValidator.validate("Place", "23.5", "east")
        )
    }

    @Test
    fun rejectsLongitudeOutsideRange() {
        assertEquals(
            LandmarkInputError.LONGITUDE_OUT_OF_RANGE,
            LandmarkInputValidator.validate("Place", "23.5", "180.01")
        )
    }
}
