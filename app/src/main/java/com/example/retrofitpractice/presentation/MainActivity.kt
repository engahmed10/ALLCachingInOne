package com.example.retrofitpractice.presentation

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.retrofitpractice.data.response.JokeResponseDtoItem
import com.example.retrofitpractice.presentation.screen.JokeScreen
import com.example.retrofitpractice.ui.theme.RetrofitpracticeTheme
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    lateinit var userViewModel: JokeViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RetrofitpracticeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                   userViewModel = hiltViewModel<JokeViewModel>()
                    innerPadding
                    JokeScreen(
                        this,
                        userViewModel
                    )
                    userViewModel.fileLiveData.observe(this) {
                        if (it) {
                            openFile()
                        }
                    }
                }
            }
        }
    }

    val PICK_JSON_FILE = 2
    fun openFile() {
        val publicDir = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS
        )
        val fileUri = File(publicDir, "joke.json").toUri()
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, fileUri)
        }
        startActivityForResult(intent, PICK_JSON_FILE)
    }

    @SuppressLint("MissingSuperCall")
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, resultData: Intent?
    ) {
        val type = object : TypeToken<List<JokeResponseDtoItem>>() {}.type
        if (requestCode == PICK_JSON_FILE
            && resultCode == Activity.RESULT_OK
        ) {
            resultData?.data?.also { uri ->
                val file = getFileFromUri(uri)
                // Perform operations on the document using its URI.
                val gson = Gson()
                if (file.exists()) {
                    val text = file.readText()
                    val data = gson.fromJson<List<JokeResponseDtoItem>>(text, type)
                    userViewModel.submitJsonData(data)
                } else {
                    Toast.makeText(this, "File not exist", Toast.LENGTH_SHORT)
                }
            }
        }
    }

    fun getFileFromUri(uri: Uri): File {
        val destinationFile = File(this.cacheDir, queryName(this, uri))
        this.contentResolver.openInputStream(uri).use { inputStream ->
            createFileFromInputStream(inputStream, destinationFile)
        } ?: throw Exception("Field to open file from input stream")

        return destinationFile
    }
    fun createFileFromInputStream(inputStream: InputStream?, destinationFile: File) {
        FileOutputStream(destinationFile).use { outputStream ->
          inputStream?.copyTo(outputStream)
        }
    }

    fun queryName(context: Context, uri: Uri): String {
        val returnCursor = context.contentResolver
            .query(uri, null, null, null)
        val nameIndex = returnCursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        returnCursor?.moveToFirst()
        val name = nameIndex?.let { returnCursor.getString(it)  } ?: "temp_file"
        returnCursor?.close()
        return name
    }
}



