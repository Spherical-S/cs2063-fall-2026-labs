package mobiledev.unb.ca.composelistlab.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data class which makes use of the Parcelable interface
 * which allows for the entire object to be
 * passed between Activities as an Intent extra
 */
@Parcelize
data class Course(val id: String,
                  val name: String,
                  val description: String,
                  val prerequisites: String): Parcelable

fun testCourse(): Course {
    return Course(
        id = "CS-2063",
        name = "Introduction to Mobile Application Development (4 credits)",
        description = "Introduces students to the development of application software for mobile computing platforms.  Characteristics of mobile computing platforms versus non-mobile platforms. Mobile application design principles, including design of effective user interaction and factors that affect application performance. Programming common mobile application functionality such as location, orientation, and motion awareness, as well as touch, gesture, and camera input. Interacting with remote APIs (e.g. Google Maps). Students will gain experience creating and testing applications for a selected currently prominent mobile platform.",
        prerequisites = "CS-2043 or CS-2253"
    )
}

fun dummyData(): List<Course> {
    return listOf(testCourse())
}
