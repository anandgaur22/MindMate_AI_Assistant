package com.anandgaur.mindmateassistant.data.config

import android.content.Context
import android.content.SharedPreferences
import com.anandgaur.mindmateassistant.domain.config.FeatureFlags
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kill switches persisted to SharedPreferences and mirrored as StateFlows for reactive UI + router.
 *
 * TODO: For production, back these with a remote config source (e.g. Firebase Remote Config) so AI
 * features can be disabled server-side without an app update. The interface stays the same.
 */
@Singleton
class FeatureFlagsImpl @Inject constructor(
    @ApplicationContext context: Context
) : FeatureFlags {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("mindmate_flags", Context.MODE_PRIVATE)

    private val _aiEnabled = MutableStateFlow(prefs.getBoolean(KEY_AI, true))
    private val _toolsEnabled = MutableStateFlow(prefs.getBoolean(KEY_TOOLS, true))
    private val _memoryEnabled = MutableStateFlow(prefs.getBoolean(KEY_MEMORY, true))

    override val aiEnabled: StateFlow<Boolean> = _aiEnabled.asStateFlow()
    override val toolsEnabled: StateFlow<Boolean> = _toolsEnabled.asStateFlow()
    override val memoryEnabled: StateFlow<Boolean> = _memoryEnabled.asStateFlow()

    override fun setAiEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AI, enabled).apply()
        _aiEnabled.value = enabled
    }

    override fun setToolsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TOOLS, enabled).apply()
        _toolsEnabled.value = enabled
    }

    override fun setMemoryEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MEMORY, enabled).apply()
        _memoryEnabled.value = enabled
    }

    private companion object {
        const val KEY_AI = "ai_enabled"
        const val KEY_TOOLS = "tools_enabled"
        const val KEY_MEMORY = "memory_enabled"
    }
}
