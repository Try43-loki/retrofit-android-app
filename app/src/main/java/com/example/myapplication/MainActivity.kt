package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.ui.EmployeeAdapter
import com.example.myapplication.ui.viewmodel.EmployeeViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: EmployeeViewModel by viewModels()
    private lateinit var employeeAdapter: EmployeeAdapter

    // UI Views
    private lateinit var btnFetchAll: Button
    private lateinit var btnCreate: Button
    private lateinit var btnGetById: Button
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var etCreateName: EditText
    private lateinit var etCreateAge: EditText
    private lateinit var etCreatePhone: EditText
    private lateinit var etGetById: EditText
    private lateinit var etUpdateId: EditText
    private lateinit var etUpdateName: EditText
    private lateinit var etUpdateAge: EditText
    private lateinit var etUpdatePhone: EditText
    private lateinit var etDeleteId: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var tvMessage: TextView
    private lateinit var tvError: TextView
    private lateinit var cvSelectedEmployee: CardView
    private lateinit var tvSelectedId: TextView
    private lateinit var tvSelectedName: TextView
    private lateinit var tvSelectedAge: TextView
    private lateinit var tvSelectedPhone: TextView
    private lateinit var rvEmployees: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate called")
        setContentView(R.layout.activity_main)
        Log.d("MainActivity", "setContentView completed")

        initializeViews()
        Log.d("MainActivity", "initializeViews completed")
        setupRecyclerView()
        Log.d("MainActivity", "setupRecyclerView completed")
        setupClickListeners()
        Log.d("MainActivity", "setupClickListeners completed")
        observeViewModel()
        Log.d("MainActivity", "observeViewModel completed")
    }

    private fun initializeViews() {
        btnFetchAll = findViewById(R.id.btnFetchAll)
        btnCreate = findViewById(R.id.btnCreate)
        btnGetById = findViewById(R.id.btnGetById)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        etCreateName = findViewById(R.id.etCreateName)
        etCreateAge = findViewById(R.id.etCreateAge)
        etCreatePhone = findViewById(R.id.etCreatePhone)
        etGetById = findViewById(R.id.etGetById)
        etUpdateId = findViewById(R.id.etUpdateId)
        etUpdateName = findViewById(R.id.etUpdateName)
        etUpdateAge = findViewById(R.id.etUpdateAge)
        etUpdatePhone = findViewById(R.id.etUpdatePhone)
        etDeleteId = findViewById(R.id.etDeleteId)
        progressBar = findViewById(R.id.progressBar)
        tvMessage = findViewById(R.id.tvMessage)
        tvError = findViewById(R.id.tvError)
        cvSelectedEmployee = findViewById(R.id.cvSelectedEmployee)
        tvSelectedId = findViewById(R.id.tvSelectedId)
        tvSelectedName = findViewById(R.id.tvSelectedName)
        tvSelectedAge = findViewById(R.id.tvSelectedAge)
        tvSelectedPhone = findViewById(R.id.tvSelectedPhone)
        rvEmployees = findViewById(R.id.rvEmployees)
    }

    private fun setupRecyclerView() {
        employeeAdapter = EmployeeAdapter()
        rvEmployees.apply {
            adapter = employeeAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun setupClickListeners() {
        btnFetchAll.setOnClickListener {
            viewModel.fetchEmployees()
        }

        btnCreate.setOnClickListener {
            val name = etCreateName.text.toString().trim()
            val age = etCreateAge.text.toString().toIntOrNull()
            val phone = etCreatePhone.text.toString().trim()

            if (name.isBlank()) {
                showError("Name cannot be empty")
                return@setOnClickListener
            }
            if (age == null || age <= 0) {
                showError("Please enter a valid age")
                return@setOnClickListener
            }
            if (phone.isBlank()) {
                showError("Phone cannot be empty")
                return@setOnClickListener
            }

            viewModel.createEmployee(name, age, phone)
            etCreateName.text.clear()
            etCreateAge.text.clear()
            etCreatePhone.text.clear()
        }

        btnGetById.setOnClickListener {
            val id = etGetById.text.toString().trim()
            if (id.isNotBlank()) {
                viewModel.fetchEmployee(id)
            } else {
                showError("Please enter an ID")
            }
        }

        btnUpdate.setOnClickListener {
            val id = etUpdateId.text.toString().trim()
            val name = etUpdateName.text.toString().trim()
            val age = etUpdateAge.text.toString().toIntOrNull()
            val phone = etUpdatePhone.text.toString().trim()

            if (id.isBlank()) {
                showError("ID cannot be empty")
                return@setOnClickListener
            }
            if (name.isBlank()) {
                showError("Name cannot be empty")
                return@setOnClickListener
            }
            if (age == null || age <= 0) {
                showError("Please enter a valid age")
                return@setOnClickListener
            }
            if (phone.isBlank()) {
                showError("Phone cannot be empty")
                return@setOnClickListener
            }

            viewModel.updateEmployee(id, name, age, phone)
            etUpdateId.text.clear()
            etUpdateName.text.clear()
            etUpdateAge.text.clear()
            etUpdatePhone.text.clear()
        }

        btnDelete.setOnClickListener {
            val id = etDeleteId.text.toString().trim()
            if (id.isNotBlank()) {
                viewModel.deleteEmployee(id)
                etDeleteId.text.clear()
            } else {
                showError("Please enter an ID")
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                btnFetchAll.isEnabled = !isLoading
                btnCreate.isEnabled = !isLoading
                btnGetById.isEnabled = !isLoading
                btnUpdate.isEnabled = !isLoading
                btnDelete.isEnabled = !isLoading
            }
        }

        lifecycleScope.launch {
            viewModel.message.collect { message ->
                if (!message.isNullOrBlank()) {
                    tvMessage.text = message
                    tvMessage.visibility = View.VISIBLE
                } else {
                    tvMessage.visibility = View.GONE
                }
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { error ->
                if (!error.isNullOrBlank()) {
                    tvError.text = error
                    tvError.visibility = View.VISIBLE
                } else {
                    tvError.visibility = View.GONE
                }
            }
        }

        lifecycleScope.launch {
            viewModel.employees.collect { employees ->
                employeeAdapter.updateData(employees)
            }
        }

        lifecycleScope.launch {
            viewModel.employee.collect { employee ->
                if (employee != null) {
                    cvSelectedEmployee.visibility = View.VISIBLE
                    tvSelectedId.text = employee.id ?: "-"
                    tvSelectedName.text = employee.name
                    tvSelectedAge.text = employee.age.toString()
                    tvSelectedPhone.text = employee.phone
                } else {
                    cvSelectedEmployee.visibility = View.GONE
                }
            }
        }
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
