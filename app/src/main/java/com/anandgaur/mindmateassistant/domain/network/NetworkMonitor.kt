package com.anandgaur.mindmateassistant.domain.network

import kotlinx.coroutines.flow.StateFlow

/**
 * Live connectivity signal. Backed by ConnectivityManager.NetworkCallback in the data layer.
 * The router reads [isOnline] to choose a session; the UI reads it (with device capability) to
 * show the mode indicator.
 */
interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>
}
