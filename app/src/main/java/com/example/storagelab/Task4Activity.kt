package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences(
            "app_prefs",
            Context.MODE_PRIVATE
        )
    }

    private val rememberPrefs by lazy {
        getSharedPreferences(
            "remember_prefs",
            Context.MODE_PRIVATE
        )
    }

    private fun show(msg: String) {
        b.tvOutput.append("$msg\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Save using apply()
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .putBoolean("dark", true)
                .apply()

            show("Saved (apply): $name, $age")
            show("Dark mode = true")
        }

        // Save using commit()
        b.btnCommit.setOnClickListener {

            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("commit succeeded = $ok")
        }

        // Load data
        b.btnLoad.setOnClickListener {

            try {

                val name = prefs.getString("name", "")
                val age = prefs.getInt("age", 0)
                val dark = prefs.getBoolean("dark", false)

                show("Loaded Data:")
                show("Name: $name")
                show("Age: $age")
                show("Dark mode: $dark")

            } catch (e: ClassCastException) {

                show("Error: ${e.javaClass.simpleName}")
            }

            prefs.all.forEach { (k, v) ->
                show("$k = $v (${v?.javaClass?.simpleName})")
            }
        }

        // Clear all experimental data
        b.btnClear.setOnClickListener {

            prefs.edit()
                .clear()
                .apply()

            b.etName.text.clear()
            b.etAge.text.clear()

            show("All preferences cleared")
        }

        // Remove age
        b.btnRemoveAge.setOnClickListener {

            prefs.edit()
                .remove("age")
                .apply()

            show("Age removed successfully")
        }

        // Test getPreferences()
        b.btnActivityPrefs.setOnClickListener {

            val activityPrefs =
                getPreferences(Context.MODE_PRIVATE)

            activityPrefs.edit()
                .putString("name", b.etName.text.toString())
                .apply()

            show("Saved using getPreferences()")
            show("Check Task4Activity.xml in Device Explorer")
        }

        // Test wrong data type
        b.btnWrongType.setOnClickListener {

            prefs.edit()
                .putString("age", "25")
                .apply()

            try {

                val age = prefs.getInt("age", 0)
                show("Age: $age")

            } catch (e: ClassCastException) {

                show("Exception: ${e.javaClass.simpleName}")
                show("Age was saved as String, not Integer")
            }
        }

        // Save using KTX
        b.btnKtx.setOnClickListener {

            val name = b.etName.text.toString()

            prefs.edit {
                putString("name", name)
            }

            show("Saved using KTX: $name")
        }

        // MAKE PHASE: REMEMBER ME

        // Count how many times the screen is opened
        val openCount =
            rememberPrefs.getInt("open_count", 0) + 1

        rememberPrefs.edit()
            .putInt("open_count", openCount)
            .apply()

        b.tvOpenCount.text =
            "Screen opened: $openCount times"

        // Load remembered username
        val remember =
            rememberPrefs.getBoolean("remember_me", false)

        b.cbRemember.isChecked = remember

        if (remember) {

            val username =
                rememberPrefs.getString("username", "")

            b.etUsername.setText(username)
        }

        // Save username
        b.btnSaveUsername.setOnClickListener {

            val username =
                b.etUsername.text.toString().trim()

            if (b.cbRemember.isChecked) {

                if (username.isEmpty()) {
                    show("Please enter a username")
                    return@setOnClickListener
                }

                rememberPrefs.edit()
                    .putString("username", username)
                    .putBoolean("remember_me", true)
                    .apply()

                show("Username saved: $username")
                show("Remember me: true")

            } else {

                rememberPrefs.edit()
                    .remove("username")
                    .putBoolean("remember_me", false)
                    .apply()

                show("Saved username removed")
                show("Remember me: false")
            }
        }
    }
}
