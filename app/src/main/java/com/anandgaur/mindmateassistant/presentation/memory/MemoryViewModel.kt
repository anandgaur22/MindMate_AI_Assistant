package com.anandgaur.mindmateassistant.presentation.memory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anandgaur.mindmateassistant.domain.model.MemoryFact
import com.anandgaur.mindmateassistant.domain.repository.MemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryViewModel @Inject constructor(
    private val repository: MemoryRepository
) : ViewModel() {

    val facts: StateFlow<List<MemoryFact>> = repository.observeFacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun forget(id: Long) = viewModelScope.launch { repository.forget(id) }
    fun clearAll() = viewModelScope.launch { repository.clearAll() }
}
