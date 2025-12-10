package com.example.umt_shop_online.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.umt_shop_online.repository.AdminRepository
import java.util.Calendar
import java.util.Date

class ReportViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _revenueStats = MutableLiveData<Map<String, Long>>()
    val revenueStats: LiveData<Map<String, Long>> = _revenueStats

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadRevenueReport(startDate: Date, endDate: Date) {
        _isLoading.value = true
        
        repository.getRevenueStats(startDate, endDate,
            onSuccess = { stats ->
                _revenueStats.value = stats
                _isLoading.value = false
            },
            onFailure = { e ->
                _error.value = e.message
                _isLoading.value = false
            }
        )
    }
}
