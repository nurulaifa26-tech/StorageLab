
package com.example.storagelab

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    private var selectedImageUri: Uri? = null
    private var copiedImageName = ""
    private var copiedImageSize = 0L

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    // Photo Picker
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {
            selectedImageUri = uri
            b.ivPreview.setImageURI(uri)
            show("Image selected: $uri")
        } else {
            show("No image selected")
        }
    }

    // Save JSON document
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->

        if (uri != null) {
            try {
                val json = """
                    {
                        "receipt": "001",
                        "total": 25.00
                    }
                """.trimIndent()

                val output = contentResolver.openOutputStream(uri)
                    ?: throw IllegalStateException("Cannot open document")

                output.use {
                    it.write(json.toByteArray())
                }

                show("Document saved: $uri")

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }
    }

    // Open document
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            try {
                val text = contentResolver
                    .openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }

                show(text ?: "Cannot read document")

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }
    }

    // Export summary using SAF
    private val exportSummary = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->

        if (uri != null) {
            try {
                val summary = """
                    Image Copy Summary
                    -------------------------
                    Name: $copiedImageName
                    Size: $copiedImageSize bytes
                    Location: Pictures/StorageLab
                """.trimIndent()

                val output = contentResolver.openOutputStream(uri)
                    ?: throw IllegalStateException("Cannot open summary file")

                output.use {
                    it.write(summary.toByteArray())
                }

                show("Summary exported successfully")
                show(summary)

            } catch (e: Exception) {
                show("Error: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Pick Image
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // Save Document
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("data.json")
        }

        // Open Document
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // Save cyan image
        b.btnSaveMedia.setOnClickListener {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    saveBitmapToPictures()
                } catch (e: Exception) {
                    show("Error: ${e.message}")
                }
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // List Images
        b.btnQueryMedia.setOnClickListener {
            listImages()
        }

        // Copy selected image
        b.btnCopyImage.setOnClickListener {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    copyImageToGallery()
                } catch (e: Exception) {
                    show("Error: ${e.message}")
                }
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // Export Summary
        b.btnExportSummary.setOnClickListener {

            if (copiedImageName.isEmpty()) {
                show("Please copy an image first")
            } else {
                exportSummary.launch("image_summary.txt")
            }
        }

    } // End onCreate

    // Save cyan image using MediaStore
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400,
            400,
            Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {

            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )

            put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/png"
            )

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )

            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            bmp.recycle()
            show("Failed to create image")
            return
        }

        try {

            val output = contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("Cannot open output stream")

            output.use {
                val success = bmp.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    it
                )

                if (!success) {
                    throw IllegalStateException("Failed to save image")
                }
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(uri, values, null, null)

            show("Saved: $uri")

        } catch (e: Exception) {

            contentResolver.delete(uri, null, null)
            throw e

        } finally {
            bmp.recycle()
        }

    } // End saveBitmapToPictures

    // Copy selected image to Gallery
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun copyImageToGallery() {

        val sourceUri = selectedImageUri

        if (sourceUri == null) {
            show("Please select an image first")
            return
        }

        val inputName = b.etImageName.text.toString().trim()

        if (inputName.isEmpty()) {
            show("Please enter an image name")
            return
        }

        if (inputName.contains("/") || inputName.contains("\\")) {
            show("Invalid image name")
            return
        }

        val mimeType = contentResolver.getType(sourceUri)

        if (mimeType == null || !mimeType.startsWith("image/")) {
            show("Unsupported image type")
            return
        }

        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)

        if (extension == null) {
            show("Unsupported image format")
            return
        }

        val baseName = inputName.substringBeforeLast(
            ".",
            inputName
        ).trim()

        if (baseName.isEmpty()) {
            show("Invalid image name")
            return
        }

        val fileName = "$baseName.$extension"

        val values = ContentValues().apply {

            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                fileName
            )

            put(
                MediaStore.Images.Media.MIME_TYPE,
                mimeType
            )

            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )

            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val destinationUri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (destinationUri == null) {
            show("Failed to create image copy")
            return
        }

        try {

            val input = contentResolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("Cannot read image")

            val size = input.use { inputStream ->

                val output = contentResolver
                    .openOutputStream(destinationUri)
                    ?: throw IllegalStateException("Cannot save image")

                output.use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)

            contentResolver.update(
                destinationUri,
                values,
                null,
                null
            )

            var actualName = fileName

            contentResolver.query(
                destinationUri,
                arrayOf(MediaStore.Images.Media.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->

                if (cursor.moveToFirst()) {
                    actualName = cursor.getString(0)
                }
            }

            copiedImageName = actualName
            copiedImageSize = size

            show("Image copied successfully")
            show("Name: $copiedImageName")
            show("Size: $copiedImageSize bytes")
            show("Location: Pictures/StorageLab")

        } catch (e: Exception) {

            contentResolver.delete(
                destinationUri,
                null,
                null
            )

            show("Error: ${e.message}")
        }

    } // End copyImageToGallery

    // List images from MediaStore
    private fun listImages() {

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )

        try {

            contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->

                show("Visible images: ${cursor.count}")

                val nameIndex = cursor.getColumnIndexOrThrow(
                    MediaStore.Images.Media.DISPLAY_NAME
                )

                var count = 0

                while (cursor.moveToNext() && count < 5) {

                    show(" - ${cursor.getString(nameIndex)}")
                    count++
                }
            }

        } catch (e: Exception) {
            show("Error: ${e.message}")
        }

    } // End listImages

} // End Task3Activity
