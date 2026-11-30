
package com.example.campusconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.widget.EditText
import android.widget.Button
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent

class RegisterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //displays register screen
        setContentView(R.layout.activity_register)
        val auth = FirebaseAuth.getInstance()

        // Initializes the Firestore database
        val db = FirebaseFirestore.getInstance()


        //XML fields
        val nameInput = findViewById<EditText>(R.id.nameInput)
        val emailInput = findViewById<EditText>(R.id.registerEmailInput)
        val passwordInput = findViewById<EditText>(R.id.registerPasswordInput)
        val confirmPasswordInput = findViewById<EditText>(R.id.confirmPasswordInput)

        val registerButton = findViewById<Button>(R.id.registerButton)
        registerButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString()
            val confirmPassword = confirmPasswordInput.text.toString()


            //Checks for errors
            if (password != confirmPassword) {
                confirmPasswordInput.error = "Passwords do not match"
                return@setOnClickListener
            }

            if (name.isBlank()) {
                nameInput.error = "Name cannot be blank"
                return@setOnClickListener
            }

            if (email.isBlank()) {
                emailInput.error = "Email cannot be blank"
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.error = "Please enter a valid email"
                return@setOnClickListener
            }

            if (password.length < 6) {
                passwordInput.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }


            // Prevents multiple registration requests
            registerButton.isEnabled = false

            // Sends email and password to Firebase
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {

                        // Retrieves the user's unique ID
                        val userId = auth.currentUser!!.uid

                        // Stores the user's profile information
                        val userProfile = hashMapOf(
                            "name" to name,
                            "email" to email
                        )

                        // Saves the user profile to Firestore
                        db.collection("users").document(userId)
                            .set(userProfile)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show()

                                // Opens the home screen after successful registration
                                val intent = Intent(this, HomeActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                            .addOnFailureListener {

                                if (auth.currentUser == null) {
                                    registerButton.isEnabled = true
                                    Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_LONG).show()
                                    return@addOnFailureListener
                                }


                                // Removes the incomplete account if profile creation fails
                                auth.currentUser?.delete()?.addOnCompleteListener { deleteTask ->
                                    auth.signOut()
                                    registerButton.isEnabled = true

                                    if (deleteTask.isSuccessful) {
                                        Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(this, "Account created, but profile setup failed.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }

                    } else {
                        // Allows the user to retry registration
                        registerButton.isEnabled = true
                        Toast.makeText(
                            this,
                            task.exception?.localizedMessage ?: "Registration failed",
                            Toast.LENGTH_LONG
                        ).show()
                            }
                }
        }

        val backToLoginText =
            findViewById<android.widget.TextView>(R.id.backToLoginText)

        //back to login page
        backToLoginText.setOnClickListener {
            finish()
        }
    }
}
