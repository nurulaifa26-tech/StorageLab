
package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Write - Modification A
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n")
                        .toByteArray()
                )
            }

            show("Written: $text")
        }

        // Read - Modification B
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt")
                    .bufferedReader().use { br ->
                        var n = 1
                        br.forEachLine {
                            show("${n++}. $it")
                        }
                    }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // File Info
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // Cache
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt")
                .writeText("temporary data")

            show("Written to cacheDir")
        }

        // External Storage
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState()
                == Environment.MEDIA_MOUNTED
            ) {
                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt")
                        .writeText("external app-specific data")

                    show("Written to: ${dir.absolutePath}")
                } else {
                    show("External directory is unavailable")
                }
            } else {
                show("External storage is not available")
            }
        }

        // Raw File - Modification C
        b.btnRaw.setOnClickListener {
            Scanner(
                resources.openRawResource(R.raw.sample)
            ).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }

        // Mini Note Manager - Save
        b.btnSaveNote.setOnClickListener {
            val name = b.etFileName.text.toString().trim()
            val content = b.etInput.text.toString()

            if (name.isBlank() || name.contains("/") ||
                name == "." || name == ".."
            ) {
                show("Please enter a valid file name")
            } else {
                try {
                    openFileOutput(name, MODE_PRIVATE).use {
                        it.write(content.toByteArray())
                    }

                    show("File saved: $name")
                } catch (e: Exception) {
                    show("Error: ${e.message}")
                }
            }
        }

        // Mini Note Manager - List
        b.btnList.setOnClickListener {
            val files = fileList()

            if (files.isEmpty()) {
                show("No files found")
            } else {
                show("Saved files:")

                files.forEach {
                    show("- $it")
                }
            }
        }

        // Mini Note Manager - Delete
        b.btnDelete.setOnClickListener {
            val name = b.etFileName.text.toString().trim()

            if (name.isBlank() || name.contains("/") ||
                name == "." || name == ".."
            ) {
                show("Please enter a valid file name")
            } else {
                val deleted = deleteFile(name)

                if (deleted) {
                    show("File deleted: $name")
                } else {
                    show("File not found or failed to delete")
                }
            }
        }
    }
}
