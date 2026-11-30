
package org.setu.movieapp.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MovieTest {

    // Creates a valid movie for testing
    private fun validMovie(): Movie {

        return Movie(
            id = 1L,
            title = "Interstellar",
            description = "A science fiction movie",
            releaseDay = 7.0,
            releaseMonth = 11.0
        )
    }

    // Check that a valid movie passes validation
    @Test
    fun validMoviePassesValidation() {

        val movie = validMovie()

        movie.validate()
    }

    // Check that an empty title is rejected
    @Test
    fun emptyTitleIsRejected() {

        val movie = validMovie().copy(title = "")

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that a title containing only spaces is rejected
    @Test
    fun blankTitleIsRejected() {

        val movie = validMovie().copy(title = "   ")

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that release day zero is rejected
    @Test
    fun releaseDayBelowMinimumIsRejected() {

        val movie = validMovie().copy(releaseDay = 0.0)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that a release day above 31 is rejected
    @Test
    fun releaseDayAboveMaximumIsRejected() {

        val movie = validMovie().copy(releaseDay = 32.0)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that fractional release days are rejected
    @Test
    fun fractionalReleaseDayIsRejected() {

        val movie = validMovie().copy(releaseDay = 15.5)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that release month zero is rejected
    @Test
    fun releaseMonthBelowMinimumIsRejected() {

        val movie = validMovie().copy(releaseMonth = 0.0)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that a release month above 12 is rejected
    @Test
    fun releaseMonthAboveMaximumIsRejected() {

        val movie = validMovie().copy(releaseMonth = 13.0)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that fractional release months are rejected
    @Test
    fun fractionalReleaseMonthIsRejected() {

        val movie = validMovie().copy(releaseMonth = 6.5)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that an invalid numerical date is rejected
    @Test
    fun invalidNumericalDateIsRejected() {

        val movie = validMovie().copy(releaseDay = Double.NaN)

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check the minimum valid release date
    @Test
    fun minimumReleaseDateIsAccepted() {

        val movie = validMovie().copy(
            releaseDay = 1.0,
            releaseMonth = 1.0
        )

        movie.validate()
    }

    // Check the maximum valid release date
    @Test
    fun maximumReleaseDateIsAccepted() {

        val movie = validMovie().copy(
            releaseDay = 31.0,
            releaseMonth = 12.0
        )

        movie.validate()
    }

    // Check that cinema locations are optional
    @Test
    fun movieWithoutLocationIsAccepted() {

        val movie = validMovie().copy(
            latitude = null,
            longitude = null
        )

        movie.validate()
    }

    // Check that a valid Waterford location is accepted
    @Test
    fun validCinemaLocationIsAccepted() {

        val movie = validMovie().copy(
            latitude = 52.245954,
            longitude = -7.139539
        )

        movie.validate()
    }

    // Check that an invalid latitude is rejected
    @Test
    fun invalidLatitudeIsRejected() {

        val movie = validMovie().copy(
            latitude = 91.0,
            longitude = -7.139539
        )

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that an invalid longitude is rejected
    @Test
    fun invalidLongitudeIsRejected() {

        val movie = validMovie().copy(
            latitude = 52.245954,
            longitude = 181.0
        )

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that a missing longitude is rejected
    @Test
    fun missingLongitudeIsRejected() {

        val movie = validMovie().copy(
            latitude = 52.245954,
            longitude = null
        )

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that a missing latitude is rejected
    @Test
    fun missingLatitudeIsRejected() {

        val movie = validMovie().copy(
            latitude = null,
            longitude = -7.139539
        )

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that invalid numerical coordinates are rejected
    @Test
    fun invalidNumericalLocationIsRejected() {

        val movie = validMovie().copy(
            latitude = Double.NaN,
            longitude = -7.139539
        )

        assertThrows(IllegalArgumentException::class.java) {
            movie.validate()
        }
    }

    // Check that copying a movie preserves the original
    @Test
    fun copyingMoviePreservesOriginal() {

        val original = validMovie()

        val updated = original.copy(
            title = "Inception"
        )

        assertEquals("Interstellar", original.title)
        assertEquals("Inception", updated.title)
        assertEquals(original.id, updated.id)
    }
}
