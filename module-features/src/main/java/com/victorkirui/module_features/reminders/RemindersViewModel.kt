package com.victorkirui.module_features.reminders

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.victorkirui.local.entity.ReminderWithItem
import com.victorkirui.local.repository.LocalRepository
import com.victorkirui.core.repository.AuthRepository
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModel(
    private val authRepository: AuthRepository,
    private val localRepository: LocalRepository,
    private val context: Context
) : ViewModel() {

    private val isMaestroDemoMode: Boolean
        get() = com.victorkirui.module_features.BuildConfig.DEBUG &&
            context.getSharedPreferences("remindly_maestro", Context.MODE_PRIVATE)
                .getBoolean("demo_data_enabled", false)

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate = _selectedDate.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth = _currentMonth.asStateFlow()

    val uiState: StateFlow<RemindersUiState> = authRepository.currentUser
        .flatMapLatest { user ->
            val firebaseUser = user ?: com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            val userId = firebaseUser?.uid ?: if (isMaestroDemoMode) "maestro-debug" else ""
            if (userId.isEmpty()) {
                flowOf(RemindersUiState.Success(emptyList(), emptyList(), LocalDate.now(), YearMonth.now(), emptyList(), emptyMap()))
            } else {
                combine(
                    localRepository.getAllRemindersWithItems(userId),
                    localRepository.getAllItems(userId),
                    _selectedDate,
                    _currentMonth
                ) { allReminders, allItems, selectedDate, currentMonth ->
                    val today = LocalDate.now()
                    
                    // Group items for "Upcoming" section by date relationship
                    val upcomingGrouped = allItems
                        .filter { it.status != "DONE" }
                        .filter { 
                            val dateStr = it.deadline ?: it.eventDate
                            if (dateStr != null) {
                                val date = parseDate(dateStr)
                                !date.isBefore(today)
                            } else false
                        }
                        .groupBy { 
                            val date = parseDate(it.deadline ?: it.eventDate!!)
                            when {
                                date == today -> "Today"
                                date == today.plusDays(1) -> "Tomorrow"
                                date.isBefore(today.plusWeeks(1)) -> "This Week"
                                else -> "Later"
                            }
                        }

                    RemindersUiState.Success(
                        allReminders = allReminders,
                        allItems = allItems,
                        selectedDate = selectedDate,
                        currentMonth = currentMonth,
                        itemsForSelectedDate = allItems.filter { 
                            val dateStr = it.deadline ?: it.eventDate
                            dateStr != null && parseDate(dateStr) == selectedDate
                        },
                        upcomingGrouped = upcomingGrouped
                    )
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RemindersUiState.Success(emptyList(), emptyList(), LocalDate.now(), YearMonth.now(), emptyList(), emptyMap())
        )

    private fun parseDate(dateStr: String): LocalDate {
        return try {
            com.victorkirui.core.util.DateUtils.parseToDateTime(dateStr).toLocalDate()
        } catch (e: Exception) {
            LocalDate.now()
        }
    }

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
        _currentMonth.value = YearMonth.from(date)
    }

    fun onMonthChanged(month: YearMonth) {
        _currentMonth.value = month
    }
}

sealed class RemindersUiState {
    object Loading : RemindersUiState()
    data class Success(
        val allReminders: List<ReminderWithItem>,
        val allItems: List<com.victorkirui.local.entity.Item>,
        val selectedDate: LocalDate,
        val currentMonth: YearMonth,
        val itemsForSelectedDate: List<com.victorkirui.local.entity.Item>,
        val upcomingGrouped: Map<String, List<com.victorkirui.local.entity.Item>>
    ) : RemindersUiState()
}
