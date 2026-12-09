package com.victorkirui.module_features.inbox

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.victorkirui.local.entity.Item
import com.victorkirui.local.repository.LocalRepository
import com.victorkirui.core.repository.AuthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class InboxViewModel(
    private val authRepository: AuthRepository,
    private val localRepository: LocalRepository,
    private val subscriptionRepository: com.victorkirui.core.repository.SubscriptionRepository,
    private val captureApiService: com.victorkirui.remote.CaptureApiService,
    private val context: Context
) : ViewModel() {

    private val isMaestroDemoMode: Boolean
        get() = com.victorkirui.module_features.BuildConfig.DEBUG &&
            context.getSharedPreferences("remindly_maestro", Context.MODE_PRIVATE)
                .getBoolean("demo_data_enabled", false)

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId = _selectedCategoryId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val uiState: StateFlow<InboxUiState> = authRepository.currentUser
        .flatMapLatest { user ->
            val firebaseUser = user ?: com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            val userId = firebaseUser?.uid ?: if (isMaestroDemoMode) "maestro-debug" else ""
            if (userId.isEmpty()) {
                flowOf(InboxUiState.Success(emptyList(), emptyList(), null, ""))
            } else {
                combine(
                    localRepository.getAllItems(userId),
                    localRepository.getAllCategories(userId),
                    _selectedCategoryId,
                    _searchQuery
                ) { allItems, allCategoryNames, selectedId, query ->
                    android.util.Log.d("InboxViewModel", "combine triggered for userId='$userId': totalInDb=${allItems.size}, categoriesInDb=$allCategoryNames")
                    val categories = mutableListOf<InboxCategory>()
                    
                    // 1. Filter items by search query if present
                    val filteredItems = if (query.isBlank()) {
                        allItems
                    } else {
                        allItems.filter { 
                            it.title.contains(query, ignoreCase = true) || 
                            (it.summary?.contains(query, ignoreCase = true) ?: false) ||
                            (it.category?.contains(query, ignoreCase = true) ?: false)
                        }
                    }

                    // 2. Map existing categories (Only active/processed items)
                    val activeItems = allItems.filter { it.status != "DONE" && it.status != "PENDING" }
                    val filteredActiveItems = filteredItems.filter { it.status != "DONE" && it.status != "PENDING" }
                    
                    // Pending Sync items (Virtual Category)
                    val pendingItems = allItems.filter { it.status == "PENDING" }
                    val filteredPendingItems = filteredItems.filter { it.status == "PENDING" }
                    
                    if (pendingItems.isNotEmpty()) {
                        val matches = query.isBlank() || "Pending Sync".contains(query, ignoreCase = true) || filteredPendingItems.isNotEmpty()
                        if (matches) {
                            categories.add(
                                InboxCategory(
                                    id = "PENDING_SYNC",
                                    latestItemTitle = pendingItems.first().title,
                                    count = pendingItems.size,
                                    hasPendingSync = true,
                                    iconType = "sync"
                                )
                            )
                        }
                    }
                    
                    allCategoryNames.forEach { name ->
                        val itemsInCategory = activeItems.filter { it.category == name }
                        val hasPendingInCategory = allItems.any { it.category == name && it.status == "PENDING" }
                        
                        if (itemsInCategory.isNotEmpty() || hasPendingInCategory) {
                            val matches = query.isBlank() || 
                                         name.contains(query, ignoreCase = true) || 
                                         filteredActiveItems.any { it.category == name }
                            
                            if (matches) {
                                categories.add(
                                    InboxCategory(
                                        id = name,
                                        latestItemTitle = itemsInCategory.firstOrNull()?.title ?: "Syncing...",
                                        count = itemsInCategory.size,
                                        hasPendingSync = hasPendingInCategory,
                                        iconType = getIconForCategory(name)
                                    )
                                )
                            }
                        }
                    }

                    // 3. Uncategorized items
                    val uncategorized = activeItems.filter { it.category.isNullOrBlank() }
                    if (uncategorized.isNotEmpty()) {
                        val matches = query.isBlank() || "Uncategorized".contains(query, ignoreCase = true) || filteredActiveItems.any { it.category.isNullOrBlank() }
                        if (matches) {
                            categories.add(
                                InboxCategory(
                                    id = "UNCATEGORIZED",
                                    latestItemTitle = uncategorized.first().title,
                                    count = uncategorized.size,
                                    hasPendingSync = false,
                                    iconType = "category"
                                )
                            )
                        }
                    }

                    // 4. Completed / History items (Grace Period Archive)
                    val historyItems = allItems.filter { it.status == "DONE" }
                    val filteredHistoryItems = filteredItems.filter { it.status == "DONE" }
                    if (historyItems.isNotEmpty()) {
                        val matches = query.isBlank() || "History".contains(query, ignoreCase = true) || "Completed".contains(query, ignoreCase = true) || filteredHistoryItems.isNotEmpty()
                        if (matches) {
                            categories.add(
                                InboxCategory(
                                    id = "HISTORY",
                                    latestItemTitle = historyItems.first().title,
                                    count = historyItems.size,
                                    hasPendingSync = false,
                                    iconType = "history"
                                )
                            )
                        }
                    }

                    // UI filtering logic
                    val finalSelectedId = selectedId ?: categories.firstOrNull()?.id
                    
                    val displayItems = when (finalSelectedId) {
                        "PENDING_SYNC" -> filteredPendingItems
                        "UNCATEGORIZED" -> filteredActiveItems.filter { it.category.isNullOrBlank() }
                        "HISTORY" -> filteredHistoryItems
                        null -> emptyList()
                        else -> filteredActiveItems.filter { it.category == finalSelectedId }
                    }
                    
                    InboxUiState.Success(categories, displayItems, finalSelectedId, query)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InboxUiState.Success(emptyList(), emptyList(), null)
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    private fun getIconForCategory(name: String): String = when(name.lowercase()) {
        "jobs", "work", "career" -> "work"
        "scholarships", "school", "education" -> "school"
        "travel", "flights", "trip" -> "flight"
        "events", "meetups" -> "event"
        "bills", "receipts", "finance" -> "receipt"
        "history" -> "history"
        else -> "category"
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun deleteItem(itemId: String) {
        deleteItems(setOf(itemId))
    }

    fun deleteItems(itemIds: Set<String>) {
        val userId = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            try {
                val tier = subscriptionRepository.subscriptionTier.first()
                val isPremium = tier == com.victorkirui.core.repository.SubscriptionTier.PREMIUM

                itemIds.forEach { itemId ->
                    if (isPremium) {
                        localRepository.addPendingDeletion(com.victorkirui.local.entity.PendingDeletion(itemId, userId))
                    }
                    localRepository.deleteItem(userId, itemId)
                }

                if (isPremium) {
                    com.victorkirui.module_features.capturing.SyncWorker.schedule(
                        org.koin.core.context.GlobalContext.get().get()
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("InboxViewModel", "Failed to delete items: ${e.message}", e)
            }
        }
    }

    fun markItemsAsDone(itemIds: Set<String>) {
        val userId = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            try {
                val tier = subscriptionRepository.subscriptionTier.first()
                val isPremium = tier == com.victorkirui.core.repository.SubscriptionTier.PREMIUM

                itemIds.forEach { itemId ->
                    val item = localRepository.getItem(itemId) ?: return@forEach
                    localRepository.updateItem(item.copy(status = "DONE"))
                    if (isPremium) {
                        try {
                            captureApiService.updateItem(itemId, mapOf("state" to "DONE"))
                        } catch (_: Exception) {}
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("InboxViewModel", "Failed to mark items as done: ${e.message}", e)
            }
        }
    }

    fun deleteCategories(categoryIds: Set<String>) {
        val userId = authRepository.currentUser.value?.uid ?: return
        viewModelScope.launch {
            try {
                val tier = subscriptionRepository.subscriptionTier.first()
                val isPremium = tier == com.victorkirui.core.repository.SubscriptionTier.PREMIUM

                categoryIds.forEach { id ->
                    if (isPremium) {
                        localRepository.getItemsByCategory(userId, id).first().forEach { item ->
                            localRepository.addPendingDeletion(com.victorkirui.local.entity.PendingDeletion(item.id, userId))
                        }
                        com.victorkirui.module_features.capturing.SyncWorker.schedule(
                            org.koin.core.context.GlobalContext.get().get()
                        )
                    }

                    when (id) {
                        "PENDING_SYNC" -> localRepository.deletePendingSyncItems(userId)
                        "UNCATEGORIZED" -> localRepository.deleteUncategorizedItems(userId)
                        else -> localRepository.deleteItemsByCategory(userId, id)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("InboxViewModel", "Failed to delete categories: ${e.message}", e)
            }
        }
    }
}

data class InboxCategory(
    val id: String,
    val latestItemTitle: String,
    val count: Int,
    val hasPendingSync: Boolean = false,
    val iconType: String
)

sealed class InboxUiState {
    object Loading : InboxUiState()
    data class Success(
        val categories: List<InboxCategory>,
        val items: List<Item>,
        val selectedCategoryId: String?,
        val searchQuery: String = ""
    ) : InboxUiState()
}
