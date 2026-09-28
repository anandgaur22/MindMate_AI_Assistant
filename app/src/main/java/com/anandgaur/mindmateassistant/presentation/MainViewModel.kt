package com.anandgaur.mindmateassistant.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anandgaur.mindmateassistant.domain.model.AssistantMode
import com.anandgaur.mindmateassistant.domain.router.AssistantRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** App-level state: the current assistant mode, so the top bar indicator is always visible. */
@HiltViewModel
class MainViewModel @Inject constructor(
    router: AssistantRouter
) : ViewModel() {
    val mode: StateFlow<AssistantMode> = router.observeMode(viewModelScope)
}
