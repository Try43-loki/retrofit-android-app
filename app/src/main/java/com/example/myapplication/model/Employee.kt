package com.example.myapplication.model

import com.google.gson.annotations.SerializedName

data class Employee(
    val id: String? = null,
    @SerializedName("emp_name") val name: String,
    @SerializedName("emp_age") val age: Int,
    @SerializedName("emp_phone") val phone: String
)
