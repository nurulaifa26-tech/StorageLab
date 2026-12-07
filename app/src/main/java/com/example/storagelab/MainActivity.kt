package com.example.storagelab

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Open Task 2
        b.btnTask2.setOnClickListener {
            startActivity(
                Intent(this, Task2Activity::class.java)
            )
        }

        // Open Task 3
        b.btnTask3.setOnClickListener {
            startActivity(
                Intent(this, Task3Activity::class.java)
            )
        }

        // Open Task 4
        b.btnTask4.setOnClickListener {
            startActivity(
                Intent(this, Task4Activity::class.java)
            )
        }

    }
}
