package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Employee
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.EmployeeViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: EmployeeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                EmployeeCrudScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeCrudScreen(viewModel: EmployeeViewModel) {
    val employees by viewModel.employees.collectAsState()
    val employee by viewModel.employee.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val message by viewModel.message.collectAsState()
    val error by viewModel.error.collectAsState()

    var readEmployeeId by rememberSaveable { mutableStateOf("1") }
    var deleteEmployeeId by rememberSaveable { mutableStateOf("1") }
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var showUpdateDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Employee CRUD") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Employees", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Data source: mockapi.io /employee",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { viewModel.fetchEmployees() },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Get All Employees")
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Get Employee by ID", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = readEmployeeId,
                            onValueChange = { readEmployeeId = it },
                            label = { Text("Employee ID") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { viewModel.fetchEmployee(readEmployeeId) },
                            enabled = !isLoading && readEmployeeId.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Get Employee")
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Delete Employee by ID", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = deleteEmployeeId,
                            onValueChange = { deleteEmployeeId = it },
                            label = { Text("Employee ID") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { viewModel.deleteEmployee(deleteEmployeeId) },
                            enabled = !isLoading && deleteEmployeeId.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete Employee")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = { showCreateDialog = true },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Create")
                    }
                    FilledTonalButton(
                        onClick = { showUpdateDialog = true },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Update")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            isLoading -> CircularProgressIndicator()
                            error != null -> Text(
                                text = "Error: $error",
                                color = MaterialTheme.colorScheme.error
                            )
                            message != null -> Text(text = message.orEmpty())
                            else -> Text("Ready")
                        }
                    }
                }
            }

            if (employee != null) {
                item {
                    employee?.let { EmployeeItem(employee = it) }
                }
            }

            if (employees.isNotEmpty()) {
                item {
                    Text(
                        text = "Employees (${employees.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(employees.take(10)) { loadedEmployee ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "#${loadedEmployee.id}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = loadedEmployee.name,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Age: ${loadedEmployee.age} • ${loadedEmployee.phone}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        if (showCreateDialog) {
            CreateEmployeeDialog(
                onDismiss = { showCreateDialog = false },
                onSubmit = { name, age, phone ->
                    viewModel.createEmployee(name, age, phone)
                    showCreateDialog = false
                }
            )
        }

        if (showUpdateDialog) {
            UpdateEmployeeDialog(
                initialEmployee = employee,
                onDismiss = { showUpdateDialog = false },
                onSubmit = { id, name, age, phone ->
                    viewModel.updateEmployee(id, name, age, phone)
                    showUpdateDialog = false
                }
            )
        }
    }
}

@Composable
fun CreateEmployeeDialog(
    onDismiss: () -> Unit,
    onSubmit: (name: String, age: Int, phone: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    val valid = name.isNotBlank() && age.toIntOrNull() != null && phone.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Employee") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(name, age.toInt(), phone) },
                enabled = valid
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun UpdateEmployeeDialog(
    initialEmployee: Employee?,
    onDismiss: () -> Unit,
    onSubmit: (id: String, name: String, age: Int, phone: String) -> Unit
) {
    var id by remember(initialEmployee?.id) { mutableStateOf(initialEmployee?.id.orEmpty()) }
    var name by remember(initialEmployee?.name) { mutableStateOf(initialEmployee?.name.orEmpty()) }
    var age by remember(initialEmployee?.age) { mutableStateOf(initialEmployee?.age?.toString().orEmpty()) }
    var phone by remember(initialEmployee?.phone) { mutableStateOf(initialEmployee?.phone.orEmpty()) }
    val valid = id.isNotBlank() && name.isNotBlank() && age.toIntOrNull() != null && phone.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Employee") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = id,
                    onValueChange = { id = it },
                    label = { Text("Employee ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(id, name, age.toInt(), phone) },
                enabled = valid
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EmployeeItem(employee: Employee) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = "Selected Employee", style = MaterialTheme.typography.titleMedium)
            Text(text = "ID: ${employee.id}", style = MaterialTheme.typography.labelLarge)
            Text(text = employee.name, style = MaterialTheme.typography.titleSmall)
            Text(text = "Age: ${employee.age}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Phone: ${employee.phone}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
