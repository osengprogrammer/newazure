package com.example.crashcourse.domain

data class RegisteredFace(
    val studentId: String,
    val name: String,
    val embedding: FloatArray
)
