package com.example.myapplication.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Employee

class EmployeeAdapter(
    private var employees: List<Employee> = emptyList()
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    fun updateData(newEmployees: List<Employee>) {
        employees = newEmployees
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return EmployeeViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(employees[position])
    }

    override fun getItemCount(): Int = employees.size

    inner class EmployeeViewHolder(itemView: android.view.View) :
        RecyclerView.ViewHolder(itemView) {
        
        private val tvEmployeeId: TextView = itemView.findViewById(R.id.tvEmployeeId)
        private val tvEmployeeName: TextView = itemView.findViewById(R.id.tvEmployeeName)
        private val tvEmployeeAge: TextView = itemView.findViewById(R.id.tvEmployeeAge)
        private val tvEmployeePhone: TextView = itemView.findViewById(R.id.tvEmployeePhone)

        fun bind(employee: Employee) {
            tvEmployeeId.text = employee.id ?: "-"
            tvEmployeeName.text = employee.name
            tvEmployeeAge.text = employee.age.toString()
            tvEmployeePhone.text = employee.phone
        }
    }
}
