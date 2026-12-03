package mobiledev.unb.ca.composelistlab.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import mobiledev.unb.ca.composelistlab.models.Course
import kotlin.time.Duration.Companion.milliseconds

@Serializable
data class CourseResponse(
    val courses: List<CourseItem>
)


@Serializable
data class CourseItem(val courseId: String,
                      val name: String,
                      val description: String,
                      val prerequisites: String)

class FileDataLoader {
    private val jsonParser = Json {
        ignoreUnknownKeys = true
    }

    /**
     * Safely reads data from a file on an I/O optimized thread and reports progress.
     * Reads a file line-by-line on a background thread and reports progress.
     * NOTE: Any IOException or SerializationException will naturally throw up to produceState
     *
     * @param context The application context
     * @param fileName The name of the file to read.
     * @param onProgress A callback returning the current percentage (0-100).
     * @return A list of course objects
     */
    suspend fun loadDataFromFile(
        context: Context,
        fileName: String,
        onProgress: suspend (Float) -> Unit
    ): List<Course> {
        return withContext(Dispatchers.IO) {
            val courses = loadCoursesFromAssets(context, fileName)
            if (courses.isEmpty()) {
                return@withContext emptyList()
            }

            val totalItems = courses.size
            val courseList = ArrayList<Course>(totalItems)
            var lastPercent = 0

            courses.forEachIndexed { index, courseItem ->
                delay(30.milliseconds) // Simulating network or processing lag

                courseList.add(Course(
                    courseItem.courseId,
                    courseItem.name,
                    courseItem.description,
                    courseItem.prerequisites
                ))

                // Calculate percentage and update the UI
                val currentPercent = ((index + 1) * 100) / totalItems
                if (currentPercent != lastPercent) {
                    // Trigger the progress callback on the main thread to
                    // safely update UI components
                    lastPercent = currentPercent
                    onProgress(currentPercent / 100f)
                }
            }

            courseList
        }
    }

    /**
     * Safely reads a text file from the assets folder on an I/O optimized thread.
     *
     * @param context The application or activity context.
     * @param fileName The path to the file inside the assets folder (e.g., "data.json").
     * @return The list of courses as defined in the file
     */
    @OptIn(ExperimentalSerializationApi::class)
    private fun loadCoursesFromAssets(context: Context, fileName: String): List<CourseItem> {
        return context.assets.open(fileName).use { inputStream ->
            jsonParser.decodeFromStream<CourseResponse>(inputStream).courses
        }
    }
}