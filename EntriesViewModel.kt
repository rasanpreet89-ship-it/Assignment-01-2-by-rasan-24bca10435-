package com.example.myapplication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class EntriesViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = DatabaseHelper(application)
    
    private val _entries = MutableLiveData<List<Entry>>()
    val entries: LiveData<List<Entry>> = _entries

    fun loadEntries(userId: Int) {
        // Now loading ALL entries so you can see the seeded names
        _entries.value = dbHelper.getAllEntriesDetailed()
    }

    fun deleteEntry(entryId: Int, userId: Int) {
        if (dbHelper.deleteEntry(entryId)) {
            loadEntries(userId)
        }
    }

    fun updateEntry(entryId: Int, title: String, description: String, userId: Int) {
        if (dbHelper.updateEntry(entryId, title, description)) {
            loadEntries(userId)
        }
    }
}