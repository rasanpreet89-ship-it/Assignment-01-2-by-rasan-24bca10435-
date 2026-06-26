package com.example.myapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnViewEntries = findViewById<Button>(R.id.btnViewEntries)
        val btnUpdatePassword = findViewById<Button>(R.id.btnUpdatePassword)
        val btnDeleteAccount = findViewById<Button>(R.id.btnDeleteAccount)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        
        val dbHelper = DatabaseHelper(this)
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val currentUserId = sharedPref.getInt("USER_ID", -1)

        if (currentUserId == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val userEmail = dbHelper.getUserEmail(currentUserId)
        tvWelcome.text = "Logged in as: $userEmail (ID: $currentUserId)"

        btnViewEntries.setOnClickListener {
            startActivity(Intent(this, ViewEntriesActivity::class.java))
        }

        btnUpdatePassword.setOnClickListener {
            val input = EditText(this)
            input.hint = getString(R.string.new_password_hint)
            input.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            
            val layout = LinearLayout(this)
            layout.orientation = LinearLayout.VERTICAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(50, 0, 50, 0)
            layout.addView(input, params)

            AlertDialog.Builder(this)
                .setTitle(getString(R.string.update_password))
                .setView(layout)
                .setPositiveButton(getString(R.string.update)) { _, _ ->
                    val newPass = input.text.toString().trim()
                    if (newPass.isNotEmpty()) {
                        if (dbHelper.updatePassword(currentUserId, newPass)) {
                            Toast.makeText(this, "Password Updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "Password cannot be empty", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        btnDeleteAccount.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_account))
                .setMessage("Are you sure you want to delete your account?")
                .setPositiveButton("Delete") { _, _ ->
                    if (dbHelper.deleteAccount(currentUserId)) {
                        Toast.makeText(this, "Account Deleted", Toast.LENGTH_SHORT).show()
                        logout()
                    } else {
                        Toast.makeText(this, "Deletion Failed", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun logout() {
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            remove("USER_ID")
            apply()
        }
        Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}