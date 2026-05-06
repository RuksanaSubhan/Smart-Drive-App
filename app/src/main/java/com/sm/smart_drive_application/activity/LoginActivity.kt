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

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    private lateinit var btnLogin: Button
    private lateinit var tvSignup: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = FirebaseAuth.getInstance()

        etEmail = findViewById(R.id.etEmail)

        etPassword = findViewById(R.id.etPassword)

        btnLogin = findViewById(R.id.btnLogin)

        tvSignup = findViewById(R.id.tvSignup)

        btnLogin.setOnClickListener {

            loginUser()
        }

        tvSignup.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    SignupActivity::class.java
                )
            )
        }
    }

    private fun loginUser() {

        val email = etEmail.text
                .toString()
                .trim()

        val password = etPassword.text
                .toString()
                .trim()

        if (email.isEmpty() || password.isEmpty()) {

            Toast.makeText(
                this,
                "Enter email/password",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        auth.signInWithEmailAndPassword(email, password).addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Login Success",
                    Toast.LENGTH_SHORT
                ).show()

                checkUserRole()
            }

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Login Error: " +
                            it.message,
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun checkUserRole() {

        val uid =
            FirebaseAuth
                .getInstance()
                .uid!!

        FirebaseDatabase
            .getInstance()

            .getReference("users")

            .child(uid)

            .get()

            .addOnSuccessListener {

                val role =
                    it.child("role")
                        .value
                        .toString()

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

            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Role Error: " +
                            it.message,
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}