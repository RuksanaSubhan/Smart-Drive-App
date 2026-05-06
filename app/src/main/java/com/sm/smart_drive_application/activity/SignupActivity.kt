package com.sm.smart_drive_application.activity

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.sm.smart_drive_application.R
import android.content.Intent
import android.widget.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

import com.sm.smart_drive_application.model.UserModel

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    private lateinit var rbRider: RadioButton
    private lateinit var rbDriver: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signup)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)

        rbRider = findViewById(R.id.rbRider)
        rbDriver = findViewById(R.id.rbDriver)

        findViewById<Button>(R.id.btnSignUp)
            .setOnClickListener {

                signupUser()
            }
    }

    private fun signupUser() {

        val email =
            etEmail.text.toString().trim()

        val password =
            etPassword.text.toString().trim()

        val role =
            if (rbDriver.isChecked)
                "DRIVER"
            else
                "RIDER"

        auth.createUserWithEmailAndPassword(
            email,
            password
        )

            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Auth Success",
                    Toast.LENGTH_SHORT
                ).show()

                saveUserToDatabase(
                    role
                )
            }

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Auth Error: " +
                            it.message,
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun saveUserToDatabase(
        role: String
    ) {

        val uid =
            FirebaseAuth
                .getInstance()
                .uid!!

        val user =
            UserModel(
                uid,
                etEmail.text.toString(),
                role
            )

        FirebaseDatabase
            .getInstance()

            .reference

            .child("users")
            .child(uid)

            .setValue(user)

            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Database Success",
                    Toast.LENGTH_SHORT
                ).show()

                openNextScreen(
                    role
                )
            }

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Database Error: " +
                            it.message,
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun openNextScreen(role: String) {

        if (role == "DRIVER") {

            startActivity(
                Intent(
                    this,
                    DriverMapActivity::class.java
                )
            )

        } else {

            startActivity(
                Intent(
                    this,
                    RiderMapActivity::class.java
                )
            )
        }

        finish()
    }
}