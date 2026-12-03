# Lab 8 (BONUS) - Scrolling Lists with Jetpack Compose

We have seen throughout the class different ways of building applications in terms of patterns and features.  We also heard about some of the newer style constructs and language features being introduced.  For this we will be doing some experimentation with one of the alternate ways of building and styling native Android applications.  

In this lab we will look to replicate the scrolling list from Lab 5, however, instead of using a Recycler View we will be using Composable functions.  For this lab you will need to learn independently and read lots of documentation.

## Pre-lab reading

For building the interfaces so far we have been working exclusively with XML files for defining UI layouts.  [Jetpack Compose](https://developer.android.com/compose) represents a paradigm shift in Android UI development by offering a fully declarative UI toolkit which allows developers to describe the UI in a concise and intuitive manner. To help you along the way have a look at the [Compose layout basics](https://developer.android.com/develop/ui/compose/layouts/basics) documentation.


### Project Structure

Upon loading the skeleton project for the lab please note the following classes have already been provided.

* `models/Course` represents a course
    * Data class used to hold course details
    * Also includes test functions used in previews for a sample course list and single course element
    * Note the use of [Parcelable](https://developer.android.com/reference/android/os/Parcelable) which will allow you to pass the entire object as an Intent extra

* `utils/FileDataLoader` is a class used to work with ```JSON``` files
    * The app will make use of the contents included in an included asset file (```assets/CS.json```) which contains information about Computer Science courses available at UNB
    * ```JsonUtils``` processes the ```JSON``` to create ```Course``` items
    
* `Constants` object class containing the key names for the Intent extra values used between activities
  
* `DetailActivity` is used to display information about a specific course

* `MainActivity` presents the scrolling list of courses
      
#### Layouts

One last comment about UI layouts.  You will notice that there are no layout files.  Compose makes use of a folder called __ui.theme__.  The intention is to have developers use native Kotin for managing the UI elements as opposed to XML.  Also alongside the base files above are the following files:
    * Color.kt
    * Theme.kt
    * Type.kt

## Previewing Changes

Similar to the different views available for XML files, you see a running preview of the app inside the IDE without the need to start an emulator.  You will notice at the bottom of both the MainActivity and DetailActivity is a function which are decorated with the following annotation.

```kotlin
@Preview(showBackground = true)
```

1. Try opening this view and building the project.  
    * There will not be much to show at this time, however, keep using this view throughout as you make changes to see updates in (mostly) real time.
 
## Lab Todos

1. Complete the required TODOs in `MainActivity`.
    * NOTE: There is one optional TODO to include an image in each row.  This can wait and be completed after the entire flow has completed.
2. Complete the required TODOs in `DetailActivity`.

## Lab Completion

Create a quick writeup with answers to the following feedback questions:

1. Which lab(s) did you try?
2. What did you like?
3. What could use improvement or clarity (TODOs, documentation, other)?
4. Would you recommend this for use in a future graded lab?

Please submit your writeup to the Lab8 dropbox on D2L.