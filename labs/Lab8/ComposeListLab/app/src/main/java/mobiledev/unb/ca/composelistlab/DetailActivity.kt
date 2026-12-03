package mobiledev.unb.ca.composelistlab

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import mobiledev.unb.ca.composelistlab.models.Course
import mobiledev.unb.ca.composelistlab.models.dummyData
import mobiledev.unb.ca.composelistlab.ui.theme.ComposeListLabTheme

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val course = null

        // TODO
        //  Extract the Parcelable extra from the intent

        setContent {
            ComposeListLabTheme {
                DetailContent(
                    course = course,
                    onBackClick = {
                        onBackPressedDispatcher.onBackPressed()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailContent(
    course: Course?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    // TODO
                    //  Update the following TopApp bar attributes:
                    //    - For the title property add a Text object with the course ID for text
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = stringResource(R.string.go_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        // TODO
        //  If the course is not null display the details using CourseDetailBody
        //  If it is null show a message indicating so
    }
}

@Composable
private fun CourseDetailsBody(
    course: Course,
    modifier: Modifier = Modifier
) {
    // TODO 1
    //  Add the course name as a Text element

    // TODO 2
    //  Add the course description as a Text element

    // TODO 3
    //  Add the course prerequisites as a Text element

    // TODO 4
    //  Wrap the course details inside a Column element

    // TODO 5
    //  Add a vertical scroll bar to the Column
}

@Preview(showBackground = true, name = "Course Details - Loaded")
@Composable
private fun DetailContentLoadedPreview() {
    ComposeListLabTheme {
        DetailContent(
            course = dummyData().first(),
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Course Details - Missing Data")
@Composable
private fun DetailContentErrorPreview() {
    ComposeListLabTheme {
        DetailContent(
            course = null,
            onBackClick = {}
        )
    }
}
