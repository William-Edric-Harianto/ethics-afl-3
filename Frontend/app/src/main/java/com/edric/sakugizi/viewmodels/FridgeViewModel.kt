package com.edric.sakugizi.viewmodels

import com.edric.sakugizi.data.models.fridge.FridgeEntry
import com.edric.sakugizi.data.repositories.FridgeRepository
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FridgeUiState(
    val loadedSession: Int? = null,
    val items: List<FridgeEntry> = emptyList(),
    val totalItems: Int = 0,
    val totalEstimatedValue: Double = 0.0,
    val notice: String? = null
)

class FridgeViewModel(
    private val repository: FridgeRepository,
    onSessionExpired: () -> Unit
) : RequestViewModel(onSessionExpired) {
    private val _uiState = MutableStateFlow(FridgeUiState())
    val uiState = _uiState.asStateFlow()

    fun clearSession() {
        resetRequest()
        _uiState.value = FridgeUiState()
    }

    override fun clearOnSessionExpired() = clearSession()

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun load(token: String, sessionVersion: Int, force: Boolean = false) {
        if (_uiState.value.loadedSession != sessionVersion) clearSession()
        if (!force && requestState.value.loading) return
        _uiState.update { it.copy(loadedSession = sessionVersion) }
        request(cancelPrevious = force) {
            val response = repository.list(token)
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    items = response.items,
                    totalItems = response.totalItems,
                    totalEstimatedValue = response.totalEstimatedValue
                )
            }
        }
    }

    fun addItem(
        token: String,
        ingredientId: String,
        unit: String,
        quantity: Double,
        onSuccess: (FridgeEntry) -> Unit
    ) {
        request {
            val saved = repository.add(token, ingredientId, unit, quantity)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val exists = state.items.any { it.id == saved.id }
                val nextItems = if (exists) {
                    state.items.map { if (it.id == saved.id) saved else it }
                } else {
                    state.items + saved
                }
                state.copy(
                    items = nextItems,
                    totalItems = nextItems.size,
                    totalEstimatedValue = nextItems.sumOf { it.estimatedPrice },
                    notice = "Bahan berhasil disimpan ke kulkas!"
                )
            }
            onSuccess(saved)
        }
    }

    fun subtractItem(
        token: String,
        entryId: String,
        amount: Double,
        onSuccess: () -> Unit = {}
    ) {
        request {
            val updated = repository.subtract(token, entryId, amount)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val nextItems = if (updated == null) {
                    state.items.filterNot { it.id == entryId }
                } else {
                    state.items.map { if (it.id == entryId) updated else it }
                }
                state.copy(
                    items = nextItems,
                    totalItems = nextItems.size,
                    totalEstimatedValue = nextItems.sumOf { it.estimatedPrice },
                    notice = "Stok berhasil diperbarui!"
                )
            }
            onSuccess()
        }
    }

    fun deleteItem(token: String, entryId: String, itemName: String) {
        request {
            repository.delete(token, entryId)
            currentCoroutineContext().ensureActive()
            _uiState.update { state ->
                val nextItems = state.items.filterNot { it.id == entryId }
                state.copy(
                    items = nextItems,
                    totalItems = nextItems.size,
                    totalEstimatedValue = nextItems.sumOf { it.estimatedPrice },
                    notice = "$itemName dihapus dari kulkas."
                )
            }
        }
    }

    fun clearAll(token: String) {
        request {
            repository.clearAll(token)
            currentCoroutineContext().ensureActive()
            _uiState.update {
                it.copy(
                    items = emptyList(),
                    totalItems = 0,
                    totalEstimatedValue = 0.0,
                    notice = "Kulkas sudah dikosongkan. Siap untuk stok baru!"
                )
            }
        }
    }
}
