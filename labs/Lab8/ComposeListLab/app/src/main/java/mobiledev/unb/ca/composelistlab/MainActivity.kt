package mobiledev.unb.ca.composelistlab

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import mobiledev.unb.ca.composelistlab.models.Course
import mobiledev.unb.ca.composelistlab.models.dummyData
import mobiledev.unb.ca.composelistlab.ui.theme.ComposeListLabTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import mobiledev.unb.ca.composelistlab.utils.FileDataLoader
import kotlin.coroutines.cancellation.CancellationException

// Keeping track of UI File loading state
sealed interface CourseUiState {
    data class Loading(val progress: Float = 0f) :
        CourseUiState  // For use with progress bar updates

    data class Success(val courses: List<Course>) : CourseUiState
    data class Error(val message: String) : CourseUiState
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            setContent {
                ComposeListLabTheme {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = { Text(stringResource(R.string.unb_cs_course_listing)) }
                            )
                        }
                    ) { innerPadding ->
                        MainRoute(
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stateful Composable object
 *
 * This is used to load the data, handle any side effects (i.e. exceptions)
 * and working with any state related details used by the class
 */
@Composable
fun MainRoute(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // TODO
    //  Update uiState to use `produceState` which will
    //  asynchronously load "CS.json" and expose a `CourseUiState` by
    //  performing the following steps:
    //    1. Set the initial value of produceState to `CourseUiState.Loading(progress = 0f)`.
    //    2. Inside the producer block call `FileDataLoader().loadDataFromFile(...)` with "CS.json"
    //       while updating the `value` of produceState with `CourseUiState.Loading(progress)` inside the `onProgress` callback.
    //    3. Update the `value` of produceState to `CourseUiState.Success(loadedCourses)` when loading finishes.
    //    4. Handle errors with try/catch:
    //      - Rethrow `CancellationException` so coroutine cancellation works properly
    //      - Catch other `Exception`s and set `value` to `CourseUiState.Error(...)`
    //  Additional documentation can be found here - https://developer.android.com/develop/ui/compose/side-effects#producestate
    val uiState: CourseUiState = CourseUiState.Loading(progress = 0f)

    // Pass the resolved state down to the stateless UI composable
    MainContent(
        uiState = uiState,
        onCourseClick = { course ->
            goToDetailActivity(context, course)
        },
        modifier = modifier
    )
}

/**
 * Stateless Composable object
 *
 * Decouple any elements which could be used to update any state value into
 * only the ones which purely renders the UI based on the passed-in state.
 */
@Composable
fun MainContent(
    uiState: CourseUiState,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // TODO
        //  Using the value of uiState perform the following actions:
        //   When CourseUIState is Loading
        //    - Include a CircularProgressIndictor and show its progress
        //    - Optional - Include a Text object showing the percentage values
        //   When CourseUIState is Error
        //    - Include a Text object to show an error message
        //   When CourseUiState is Success
        //    - If there are no courses (i.e. -list is empty) show an Text message
        //    - Else include the CourseList Composable element
        //        Pass uiState.courses and onCourseClick into the constructor
        //  Helpful Links
        //    Text class - https://developer.android.com/reference/kotlin/androidx/compose/material/package-summary#Text(androidx.compose.ui.text.AnnotatedString,androidx.compose.ui.Modifier,androidx.compose.ui.graphics.Color,androidx.compose.ui.unit.TextUnit,androidx.compose.ui.text.font.FontStyle,androidx.compose.ui.text.font.FontWeight,androidx.compose.ui.text.font.FontFamily,androidx.compose.ui.unit.TextUnit,androidx.compose.ui.text.style.TextDecoration,androidx.compose.ui.text.style.TextAlign,androidx.compose.ui.unit.TextUnit,androidx.compose.ui.text.style.TextOverflow,kotlin.Boolean,kotlin.Int,kotlin.Int,kotlin.collections.Map,kotlin.Function1,androidx.compose.ui.text.TextStyle)
        //    Styling is done using the Modifier class - https://developer.android.com/reference/kotlin/androidx/compose/ui/Modifier
        //  NOTE:
        //   There are 4 dedicated Preview composables which can be used to verify the states; they
        //   can be found at the bottom of the file
    }
}

@Composable
fun CourseList(
    courses: List<Course>,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO
    //  Create the scrolling list of the courses
    //  HINTS:
    //    - Use each Course element in the course listing array to populate the view
    //      Take a look at using a LazyColumn (additional information can be found
    //      here - https://developer.android.com/develop/ui/compose/lists#lazy)
    //    - Make use of the CourseCard for each row
}

@Composable
fun CourseCard(
    course: Course,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Items within the LazyColumn can use either Column or Row objects
    // Column is a layout composable which places its elements in a vertical sequence stacking
    // each element directly below the previous one whereas a Row is a
    // layout composable that places its elements side-by-side in a horizontal sequence
    // More details on layouts and styling can be found here - https://developer.android.com/develop/ui/compose/layouts/basics
    
    // TODO 1
    //  Create a column and show the course id and description using
    //  a Text object and apply basic styling.

    // TODO 2
    //  Wrap each row inside a Card and make it clickable
    //  Class documentation - https://developer.android.com/develop/ui/compose/components/card
    //   Feel free to try different variants as well (Outlined, Filled, Elevated)

    // TODO (OPTIONAL)
    //  Include the image from R.drawable.course_iconfinder
    //  Class documentation - https://developer.android.com/reference/kotlin/androidx/compose/foundation/package-summary#Image
    Column(modifier = modifier.padding(16.dp)) {
        Text(
            text = course.id,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = course.name,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun goToDetailActivity(context: Context, course: Course) {
    // Pass the entire Parcelable object to the activity
    val intent = Intent(context, DetailActivity::class.java).apply {
        putExtra(Constants.INTENT_EXTRA_COURSE_OBJECT, course)
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Log.e("MainActivity", "Unable to start activity", e)
    }
}

/**
 * Preview sections
 */
@Preview(showBackground = true, name = "Loading State")
@Composable
private fun MainContentLoadingPreview() {
    ComposeListLabTheme {
        MainContent(
            uiState = CourseUiState.Loading(progress = 0.65f),
            onCourseClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Success State")
@Composable
private fun MainContentSuccessPreview() {
    ComposeListLabTheme {
        MainContent(
            uiState = CourseUiState.Success(courses = dummyData()),
            onCourseClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty List State")
@Composable
private fun MainContentEmptyPreview() {
    ComposeListLabTheme {
        MainContent(
            uiState = CourseUiState.Success(courses = emptyList()),
            onCourseClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Error State")
@Composable
private fun MainContentErrorPreview() {
    ComposeListLabTheme {
        MainContent(
            uiState = CourseUiState.Error(message = "Failed to load CS.json"),
            onCourseClick = {}
        )
    }
}
