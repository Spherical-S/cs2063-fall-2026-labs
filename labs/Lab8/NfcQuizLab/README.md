# Lab 8 (BONUS): Near Field Communication (NFC) Trivia App

## Objective

In this lab we will be looking at how to add **NFC tag reading, writing, and cold-start intent launching** to an existing Jetpack Compose trivia application. This app makes use of the [Open Trivia DB](https://opentdb.com/api_config.php) API to retrieve questions and answers for the quiz.

By the end of this lab you should be able to tap a programmed NFC tag which will either load a specific trivia category and difficulty level immediately when the app is open or wake up the app and launch that quiz automatically if the app is closed.

For this lab you will need to learn independently and read lots of documentation.  

### Key Concepts

* Checking device NFC hardware availability and runtime toggle states (`NfcAdapter`).
* Intercepting NFC tags cleanly in the foreground using **`enableReaderMode()`**.
* Constructing and writing multi-record **NDEF** messages (Custom URI + Android Application Record).
* Routing cold-start NFC discovery intents via a protected `<activity-alias>` in `AndroidManifest.xml`.

## Getting Started

The UI (`QuizScreen.kt`), state management (`QuizViewModel.kt`), and trivia repositories have already been implemented.  
However, they require a successful read of a tag in order to be available for the user to use them.  What remains is to make adjustments to the following two files:

1. **`AndroidManifest.xml`**
   * Permissions
   * Feature declaration
   * Intent filtering

2. **`MainActivity.kt`**
   * NFC lifecycle management
   * Foreground reader mode
   * NDEF reading/writing
   * Launch intent parsing.

## Lab Todos

This lab is broken into different parts (indicated by TODOs in the code).

### Part 1 - Manifest Configuration

Ensure that the appropriate permissions are in place while also preventing tags with incorrect information from starting the app by adding the following:

  * Permissions and feature declaration
  * Cold-start intent filter

### Part 2 - Hardware and Runtime State Detection

Make use of the NfcAdapter to assist in determining the device's NFC status by implementing the following:

  * Initialize apapter 
  * Check status on resume (shown in the UI banner)

### Part 3 - Foreground Reader Mode

Android offers two ways to read tags while an app is open; the legacy `enableForegroundDispatch()` API and the modern **`enableReaderMode()`** API.  For this lab we will be using `enableReaderMode()` as it provides direct access to the `Tag` object on a background thread which will be useful.  Implementation items include:

  * Enabling reader mode
  * Release hardware on pause


### Part 4: Reading NDEF Tags in the Foreground

Now that we can detect and use the NFC adapter the time has come to update the app to read tags when it is open and open the quiz section of the application.  This will involve connecting to and parsing NDEF records stored on the tag.

### Part 5: Cold-Start Launch Intents

After completing the previous step users can access quizes from scanned tags when the application is open.  The next step is toallow the app to automatically start and take the user directly to the quiz screen when tapping a tag.  This will involve working with the `ACTION_NDEF_DISCOVERED` option to determine if the tag's first NDEF record matches the  `cs2063://nfcquiz` filter in `AndroidManifest.xml`.

### Part 6: Writing Multi-Record NDEF Tags

At this stage you should be able to read and process tags while the app is either open or closed.  The last step is to be able to create new tags using the **"Create a new tag"** option.  You will be able to select a category and difficulty level which will be saved to the tag.  When successful if this tag is scanned the app will open directly to the quiz screen and retrieve the questions for the specified category and difficulty level.

## Verification & Testing

### A. Testing on a Physical NFC Device

1. **Disabled State:** 
   * Turn off NFC in Android Settings
   * Open the app
   * Confirm the **"NFC is turned off"** banner appears with a working **Turn On** shortcut
2. **Tag Writing:** 
   * Enable NFC
   * Tap **Create a new tag**
   * Choose a difficulty and category
   * Hold a blank or rewritable NTAG card against the back of the phone until the confirmation dialog updates
3. **Foreground Read:** 
   * Open the app to the waiting screen and tap a programmed tag
   * Verify that 3 questions load for that exact category and difficulty
4. **Cold-Start Launch:** 
   * Close the application completely
   * Tap a programmed tag and verify the app launches directly into the quiz
5. **Offline Mode:**
   * Turn off the network connection
   * Tap a programmed tag and verify the app launches directly into the quiz
   * Take note of the Mode next to the difficult level - it should show **Offline Questions**
   * Re-enable the network connection and hit the refrech button
   * The mode should change to **Open Trivia API**

### B. Testing on an Android Emulator (No NFC Hardware)

Android Emulators are not able to simulate physical NFC tag taps, so `NfcStatus.UNSUPPORTED` should display cleanly. However, you can still test **TODO 1** and **TODO 5** by simulating a cold-start `NDEF_DISCOVERED` intent via ADB in Android Studio's Terminal:

```bash
adb shell am start \
  -a android.nfc.action.NDEF_DISCOVERED \
  -d "cs2063://nfcquiz?categoryId=17&difficulty=medium"
```

If your manifest filter and `handleLaunchIntent()` are implemented properly the emulator will launch the app directly into **Science & Nature (Medium)**.

## Lab Verification

1. Test loading a pre-created tag
2. Create a new tag and verify using the app on another device 

## Lab Submission

Create a quick writeup with answers to the following feedback questions:

1. Which lab(s) did you try?
2. What did you like?
3. What could use improvement or clarity (TODOs, documentation, other)?
4. Would you recommend this for use in a future graded lab?

Please submit your writeup to the Lab8 dropbox on D2L.
