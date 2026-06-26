package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ViewEntriesActivity : AppCompatActivity() {

    private val viewModel: EntriesViewModel by viewModels()
    private lateinit var adapter: EntriesAdapter
    private var currentUserId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_entries)

        val rvEntries = findViewById<RecyclerView>(R.id.rvEntries)
        val tvNoEntries = findViewById<TextView>(R.id.tvNoEntries)

        currentUserId = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).getInt("USER_ID", -1)

        adapter = EntriesAdapter { entry -> showEntryOptionsDialog(entry) }
        rvEntries.layoutManager = LinearLayoutManager(this)
        rvEntries.adapter = adapter

        viewModel.entries.observe(this) { entries ->
            if (entries.isEmpty()) {
                tvNoEntries.visibility = View.VISIBLE
                rvEntries.visibility = View.GONE
            } else {
                tvNoEntries.visibility = View.GONE
                rvEntries.visibility = View.VISIBLE
                adapter.submitList(entries)
            }
        }

        if (currentUserId != -1) {
            viewModel.loadEntries(currentUserId)
        }
    }

    private fun showEntryOptionsDialog(entry: Entry) {
        val options = arrayOf("View Details", "Edit", "Delete")
        AlertDialog.Builder(this)
            .setTitle(entry.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showDetailsDialog(entry)
                    1 -> showEditDialog(entry)
                    2 -> showDeleteConfirmation(entry)
                }
            }
            .show()
    }

    private fun showDetailsDialog(entry: Entry) {
        AlertDialog.Builder(this)
            .setTitle(entry.title)
            .setMessage("Date: ${entry.date}\n\n${entry.description}")
            .setPositiveButton("Close", null)
            .show()
    }

    private fun showEditDialog(entry: Entry) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 20, 50, 0)

        val etTitle = EditText(this).apply {
            setText(entry.title)
            hint = "Title"
        }
        val etDescription = EditText(this).apply {
            setText(entry.description)
            hint = "Description"
        }

        layout.addView(etTitle)
        layout.addView(etDescription)

        AlertDialog.Builder(this)
            .setTitle("Edit Entry")
            .setView(layout)
            .setPositiveButton("Update") { _, _ ->
                val newTitle = etTitle.text.toString().trim()
                val newDesc = etDescription.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    viewModel.updateEntry(entry.id, newTitle, newDesc, currentUserId)
                } else {
                    Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmation(entry: Entry) {
        AlertDialog.Builder(this)
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this entry?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteEntry(entry.id, currentUserId)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}