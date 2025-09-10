package com.delgadosoft.kanbanapp.projects

import kotlinx.serialization.Serializable

@Serializable
data class Task (
    var id: String? = null,
    val name: String = "",
    val date: String = "", // Storing as a string for simplicity, can be converted to Date
    val time: String = "",
    val repeat: String = "none" // "none", "daily", "weekly"
)