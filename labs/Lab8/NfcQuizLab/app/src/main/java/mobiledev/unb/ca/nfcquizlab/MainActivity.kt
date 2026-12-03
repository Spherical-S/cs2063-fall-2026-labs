package mobiledev.unb.ca.nfcquizlab

import android.content.Intent
import android.net.Uri
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.net.toUri
import mobiledev.unb.ca.nfcquizlab.models.QuizCategory
import mobiledev.unb.ca.nfcquizlab.models.QuizDifficulty
import mobiledev.unb.ca.nfcquizlab.ui.NfcStatus
import mobiledev.unb.ca.nfcquizlab.ui.QuizScreen
import mobiledev.unb.ca.nfcquizlab.ui.QuizViewModel

class MainActivity : ComponentActivity(), NfcAdapter.ReaderCallback {
    private var nfcAdapter: NfcAdapter? = null
    private val viewModel: QuizViewModel by viewModels()
    private val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // TODO 2
        //  Initialize nfcAdapter
        nfcAdapter = NfcAdapter.getDefaultAdapter(this)

        // Handles cold-start launch when a tag is tapped while the app is closed
        handleLaunchIntent(intent)

        setContent {
            QuizScreen(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    override fun onResume() {
        super.onResume()

        // TODO 2
        //  1. Determine the current NfcStatus (UNSUPPORTED, DISABLED, or ENABLED)
        //  based on nfcAdapter and nfcAdapter?.isEnabled
        //  2. Call viewModel.updateNfcStatus(status)
        var status = NfcStatus.UNSUPPORTED  // Default UNSUPPORTED; this value needs to be updated (see step 1)
        if (nfcAdapter != null) {
            status = if (nfcAdapter?.isEnabled == true) {
                NfcStatus.ENABLED
            } else {
                NfcStatus.DISABLED
            }
        }

        viewModel.updateNfcStatus(status)

        // TODO 3
        //  If status == NfcStatus.ENABLED, enable NFC Reader Mode on nfcAdapter by
        //  using in the following for function parameter values:
        //    - Pass in `this` as Activity and ReaderCallback
        //    - For the flags use a combination of NFC_A, NFC_B, NFC_F, and NFC_V.
        if (status == NfcStatus.ENABLED) {
            nfcAdapter?.enableReaderMode(
                this,
                this,
                NfcAdapter.FLAG_READER_NFC_A
                        or NfcAdapter.FLAG_READER_NFC_B
                        or NfcAdapter.FLAG_READER_NFC_F
                        or NfcAdapter.FLAG_READER_NFC_V,
                null)
        }
    }


    override fun onPause() {
        super.onPause()

        // TODO 3
        //  Disable NFC Reader Mode so the NFC controller is released when backgrounded
        nfcAdapter?.disableReaderMode(this)
    }

    /**
     * Triggered on a background binder thread whenever ANY tag is tapped while app is open.
     */
    override fun onTagDiscovered(tag: Tag?) {
        tag ?: return
        val currentState = viewModel.uiState.value
        val targetCategory = currentState.categoryToWrite

        if (targetCategory != null) {
            if (!currentState.writeSucceeded) {
                writeCategoryToTag(tag, targetCategory)
            }
        } else {
            readCategoryFromTag(tag)
        }
    }

    /**
     * Handles Intent-based launch (App was closed or in background when tag was tapped).
     */
    private fun handleLaunchIntent(intent: Intent?) {
        // TODO 5
        //  Parse cold-start NFC launch intents
        //  1. Return early if intent?.action != NfcAdapter.ACTION_NDEF_DISCOVERED
        //  2. Extract the NdefMessage array from NfcAdapter.EXTRA_NDEF_MESSAGES
        //     HINT: Use Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU for type-safe getParcelableArrayExtra
        //  3. Grab the first NdefMessage, extract the Uri from its first record (.toUri()),
        //     and pass it to parseAndLoadUri(uri)
        if(intent?.action!= NfcAdapter.ACTION_NDEF_DISCOVERED){
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            @Suppress("DEPRECATION")
            val messages = intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES,
                NdefMessage::class.java)
            val firstMsg = messages?.firstOrNull()?.records?.firstOrNull()?.toUri()
            parseAndLoadUri(firstMsg)
        }
    }

    /**
     * Reads an NDEF URI record from a discovered tag while the app is in the foreground.
     */
    private fun readCategoryFromTag(tag: Tag) {
        // TODO 4
        //  Read the NDEF payload from `tag`
        //  1. Obtain an Ndef instance via Ndef.get(tag); if null return
        //  2. Connect safely to the Ndef instance inside a try/catch block using `.use { ndef -> ... }`
        //      This will automatically close the connection when completed
        //  3. Check for the message
        //    HINT: Look in the order of `ndef.cachedNdefMessage` -> `ndef.ndefMessage` -> return (not found)
        //  4. Extract the Uri from the first NdefRecord (`records.firstOrNull()?.toUri()`)
        //  5. Switch back to the main thread via `runOnUiThread { parseAndLoadUri(uri) }`
        val tag = Ndef.get(tag) ?: return
        try {
            tag.use { ndef ->
                val message = ndef.cachedNdefMessage ?: ndef.ndefMessage ?: return
                val uri = message.records.firstOrNull()?.toUri() ?: return
                runOnUiThread { parseAndLoadUri(uri) }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Error reading tag")
        }
    }

    /**
     * Validates our custom URI scheme (cs2063://nfcquiz?categoryId=...&difficulty=...)
     * and instructs the ViewModel to load the matching quiz.
     */
    private fun parseAndLoadUri(uri: Uri?) {
        if (uri == null || uri.scheme != "cs2063" || uri.host != "nfcquiz") {
            return
        }

        val categoryId = uri.getQueryParameter("categoryId")?.toIntOrNull()
        val difficulty = QuizDifficulty.fromApiValue(uri.getQueryParameter("difficulty"))
        viewModel.loadCategory(
            categoryId = categoryId,
            isFromTag = true,
            difficulty = difficulty
        )
    }

    /**
     * Formats and writes a multi-record NDEF message (Custom URI + Android Application Record)
     * to the tag.
     */
    private fun writeCategoryToTag(tag: Tag, category: QuizCategory) {
        val difficulty = viewModel.uiState.value.selectedDifficulty
        val uriString = "cs2063://nfcquiz?categoryId=${category.id}&difficulty=${difficulty.apiValue}"

        // TODO 6
        //  Construct and write the NdefMessage to the tag:
        //  1. Create a URI record using NdefRecord.createUri(uriString)
        //     NOTE: This must be record 0 for intent matching
        //  2. Create an Android Application Record (AAR) using NdefRecord.createApplicationRecord(packageName)
        //  3. Combine both into an NdefMessage
        //  4. Inside a try/catch block:
        //     - Get an instance of the tag (Ndef.get(tag)
        //     - If not null
        //        - Connect to the tag and verify `isWritable` and `maxSize >= message.toByteArray().size`
        //        - Call `writeNdefMessage(message)` and report the update using `notifyWriteResult(true, ...)`
        //     - Else
        //        - Get an instance of the NdefFomatable object (NdefFormatable.get(Tag))
        //        - Connect to the tag, call `format(message)` and report the update using `notifyWriteResult(true, ...)`
        //     - Catch exceptions and call `notifyWriteResult(false, ...)`
        val uriRecord = NdefRecord.createUri(uriString)
        val aarRecord = NdefRecord.createApplicationRecord(packageName)
        val message = NdefMessage(arrayOf(uriRecord, aarRecord))
        try {
            val ndefTag = Ndef.get(tag)
            if (ndefTag != null) {
                if (ndefTag.isWritable && ndefTag.maxSize >= message.toByteArray().size) {
                    ndefTag.connect()
                    ndefTag.writeNdefMessage(message)
                    notifyWriteResult(true, "Tag written")
                }
            } else {
                val ndefFormat = NdefFormatable.get(tag)
                if (ndefFormat != null) {
                    ndefFormat.connect()
                    ndefFormat.format(message)
                    notifyWriteResult(true, "Tag written")
                } else {
                    notifyWriteResult(false, "Tag not found")
                }
            }
        } catch (e: Exception) {
            notifyWriteResult(false, "Error writing tag")
        }
    }

    private fun notifyWriteResult(success: Boolean, message: String) {
        runOnUiThread {
            viewModel.onTagWriteCompleted(success, message)
        }
    }
}
