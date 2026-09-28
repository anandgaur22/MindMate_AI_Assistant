package com.anandgaur.mindmateassistant.di

import com.anandgaur.mindmateassistant.data.ai.GeminiChatSession
import com.anandgaur.mindmateassistant.data.ai.GeminiNanoAvailabilityChecker
import com.anandgaur.mindmateassistant.data.ai.GeminiNanoSession
import com.anandgaur.mindmateassistant.data.ai.OfflineResponderImpl
import com.anandgaur.mindmateassistant.data.config.FeatureFlagsImpl
import com.anandgaur.mindmateassistant.data.memory.EmbeddingService
import com.anandgaur.mindmateassistant.data.memory.LocalEmbeddingService
import com.anandgaur.mindmateassistant.data.network.NetworkMonitorImpl
import com.anandgaur.mindmateassistant.data.repository.MemoryRepositoryImpl
import com.anandgaur.mindmateassistant.data.repository.NotesRepositoryImpl
import com.anandgaur.mindmateassistant.data.tool.HttpWebSearchService
import com.anandgaur.mindmateassistant.data.tool.ToolExecutorImpl
import com.anandgaur.mindmateassistant.data.tool.WebSearchService
import com.anandgaur.mindmateassistant.domain.config.FeatureFlags
import com.anandgaur.mindmateassistant.domain.engine.CloudChatEngine
import com.anandgaur.mindmateassistant.domain.engine.OfflineResponder
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceAvailability
import com.anandgaur.mindmateassistant.domain.engine.OnDeviceChatEngine
import com.anandgaur.mindmateassistant.domain.network.NetworkMonitor
import com.anandgaur.mindmateassistant.domain.repository.MemoryRepository
import com.anandgaur.mindmateassistant.domain.repository.NotesRepository
import com.anandgaur.mindmateassistant.domain.tool.ToolExecutor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds domain interfaces to their data-layer implementations. This is what keeps the router and
 *  ViewModels dependent on abstractions, never on Firebase/ML Kit directly. */
@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds @Singleton
    abstract fun bindNetworkMonitor(impl: NetworkMonitorImpl): NetworkMonitor

    @Binds @Singleton
    abstract fun bindFeatureFlags(impl: FeatureFlagsImpl): FeatureFlags

    @Binds @Singleton
    abstract fun bindOnDeviceAvailability(impl: GeminiNanoAvailabilityChecker): OnDeviceAvailability

    @Binds @Singleton
    abstract fun bindCloudEngine(impl: GeminiChatSession): CloudChatEngine

    @Binds @Singleton
    abstract fun bindOnDeviceEngine(impl: GeminiNanoSession): OnDeviceChatEngine

    @Binds @Singleton
    abstract fun bindOfflineResponder(impl: OfflineResponderImpl): OfflineResponder

    @Binds @Singleton
    abstract fun bindToolExecutor(impl: ToolExecutorImpl): ToolExecutor

    @Binds @Singleton
    abstract fun bindWebSearchService(impl: HttpWebSearchService): WebSearchService

    @Binds @Singleton
    abstract fun bindEmbeddingService(impl: LocalEmbeddingService): EmbeddingService

    @Binds @Singleton
    abstract fun bindNotesRepository(impl: NotesRepositoryImpl): NotesRepository

    @Binds @Singleton
    abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository
}
