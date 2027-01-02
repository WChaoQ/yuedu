package com.yuedu.reader.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.File

/**
 * Single data-access gateway for local persistence, encrypted credentials, and network state.
 * Separates storage concerns from ViewModels so UI state holders stay focused.
 */
class ReaderRepository(private val context: Context) {
    private val localStore = LocalStore(context)
    private val credentialStore = CredentialStore(context)

    val booksDir: File
        get() = File(context.filesDir, "books").apply { mkdirs() }

    val fontsDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    val isWriteBlocked: Boolean
        get() = localStore.writeBlocked

    fun loadState(): StoreLoadResult = localStore.load()

    fun nextWriteSeq(): Long = localStore.nextWriteSeq()

    fun saveState(state: PersistedAppState, seq: Long = localStore.nextWriteSeq()): Boolean =
        localStore.save(state, seq)

    fun updateState(transform: (PersistedAppState) -> PersistedAppState): Boolean =
        localStore.updateState(transform)

    fun saveWebDavPassword(password: String) = credentialStore.savePassword(password)

    fun loadWebDavPassword(): String = credentialStore.loadPassword()

    fun clearWebDavPassword() = credentialStore.clearPassword()

    /** Returns true if the device currently has an active network connection. */
    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Returns true if the active network is Wi-Fi / Ethernet (unmetered). */
    fun isWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
