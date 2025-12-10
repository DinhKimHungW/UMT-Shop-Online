package com.example.umt_shop_online.fragments.admin

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.umt_shop_online.R
import com.example.umt_shop_online.adapters.ReportAdapter
import com.example.umt_shop_online.viewmodel.ReportViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportFragment : Fragment() {

    private val viewModel: ReportViewModel by viewModels()
    private var startDate: Calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }
    private var endDate: Calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_report, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvReport = view.findViewById<RecyclerView>(R.id.rvReport)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val btnStartDate = view.findViewById<Button>(R.id.btnStartDate)
        val btnEndDate = view.findViewById<Button>(R.id.btnEndDate)
        val btnGenerateReport = view.findViewById<Button>(R.id.btnGenerateReport)

        rvReport.layoutManager = LinearLayoutManager(context)

        // Initial button text
        btnStartDate.text = dateFormat.format(startDate.time)
        btnEndDate.text = dateFormat.format(endDate.time)

        btnStartDate.setOnClickListener {
            showDatePicker(startDate) {
                btnStartDate.text = dateFormat.format(startDate.time)
            }
        }

        btnEndDate.setOnClickListener {
            showDatePicker(endDate) {
                btnEndDate.text = dateFormat.format(endDate.time)
            }
        }

        btnGenerateReport.setOnClickListener {
            viewModel.loadRevenueReport(startDate.time, endDate.time)
        }

        viewModel.revenueStats.observe(viewLifecycleOwner) { statsMap ->
            // Convert map to sorted list
            val sortedStats = statsMap.toList().sortedByDescending { 
                // Simple sort by date string (dd/MM/yyyy) might not work correctly if not parsed
                // But for now let's assume it's okay or parse it.
                // Better to sort by key if format is yyyy-MM-dd, but we used dd/MM/yyyy.
                // Let's just show as is or reverse.
                // Actually, let's parse to sort correctly.
                val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                format.parse(it.first)?.time ?: 0L
            }
            
            val adapter = ReportAdapter(sortedStats) { dateString ->
                // Handle click: Navigate to OrderListFragment with date filter
                try {
                    val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                    val date = format.parse(dateString)
                    if (date != null) {
                        val calendar = java.util.Calendar.getInstance()
                        calendar.time = date
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        calendar.set(java.util.Calendar.MINUTE, 0)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        calendar.set(java.util.Calendar.MILLISECOND, 0)
                        val startOfDay = calendar.timeInMillis

                        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
                        calendar.set(java.util.Calendar.MINUTE, 59)
                        calendar.set(java.util.Calendar.SECOND, 59)
                        val endOfDay = calendar.timeInMillis

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.admin_fragment_container, OrderListFragment.newInstance(startOfDay, endOfDay))
                            .addToBackStack(null)
                            .commit()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Error parsing date", Toast.LENGTH_SHORT).show()
                }
            }
            rvReport.adapter = adapter
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }

        // Initial load
        viewModel.loadRevenueReport(startDate.time, endDate.time)
    }

    private fun showDatePicker(calendar: Calendar, onDateSelected: () -> Unit) {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onDateSelected()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}
