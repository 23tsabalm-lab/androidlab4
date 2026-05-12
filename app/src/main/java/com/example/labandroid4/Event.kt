package com.example.labandroid4

import java.io.Serializable

data class Event(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val description: String,
    val date: String,      // format: dd.MM.yyyy
    val time: String,      // format: HH:mm
    val category: String   // Work, Personal, Health, Education, Other
) : Serializable
