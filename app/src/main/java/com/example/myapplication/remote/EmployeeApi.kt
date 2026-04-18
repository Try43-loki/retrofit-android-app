package com.example.myapplication.remote

import com.example.myapplication.model.Employee
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EmployeeApi {
    @GET("employee")
    suspend fun getEmployees(): List<Employee>

    @GET("employee/{id}")
    suspend fun getEmployee(@Path("id") id: String): Employee

    @POST("employee")
    suspend fun createEmployee(@Body employee: Employee): Employee

    @PUT("employee/{id}")
    suspend fun updateEmployee(@Path("id") id: String, @Body employee: Employee): Employee

    @DELETE("employee/{id}")
    suspend fun deleteEmployee(@Path("id") id: String): Response<Unit>
}
