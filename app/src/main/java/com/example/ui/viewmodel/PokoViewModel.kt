package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.PokoRepository
import com.example.data.room.AccountEntity
import com.example.data.room.ContactEntity
import com.example.data.room.PocketEntity
import com.example.data.room.PokoDatabase
import com.example.data.room.TransactionEntity
import com.example.domain.AppLanguage
import com.example.domain.InsightEngine
import com.example.domain.InsightSummary
import com.example.domain.PocketTheme
import com.example.domain.ThemeMode
import com.example.domain.TxCategory
import com.example.util.getTimeGreeting
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface PokoEvent {
    data class Toast(val message: String) : PokoEvent
    data class PocketGoalReached(val pocketName: String) : PokoEvent
}

class PokoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PokoDatabase.getInstance(application)
    private val repository = PokoRepository(database)
    private val prefsRepo = UserPreferencesRepository(application)

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _insightWeekly = MutableStateFlow(true)
    val insightWeekly: StateFlow<Boolean> = _insightWeekly.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _events = MutableSharedFlow<PokoEvent>()
    val events = _events.asSharedFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences(),
    )

    val account: StateFlow<AccountEntity?> = repository.accountFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
    )

    val transactions: StateFlow<List<TransactionEntity>> = repository.transactionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val contacts: StateFlow<List<ContactEntity>> = repository.contactsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val pockets: StateFlow<List<PocketEntity>> = repository.pocketsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val insightSummary: StateFlow<InsightSummary> = combine(
        transactions,
        _insightWeekly,
    ) { list, weekly ->
        val (_, isNight) = getTimeGreeting()
        InsightEngine.compute(list, isWeekly = weekly, isNightTime = isNight)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InsightEngine.compute(emptyList(), isWeekly = true, isNightTime = false),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isInitialized.value = true
        }
    }

    fun setInsightWeekly(weekly: Boolean) {
        _insightWeekly.value = weekly
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingDone(true)
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun lockApp() {
        _isUnlocked.value = false
    }

    fun verifyPin(entered: String): Boolean = entered == preferences.value.pinCode

    fun updatePin(newPin: String) {
        viewModelScope.launch {
            prefsRepo.setPinCode(newPin)
            _events.emit(PokoEvent.Toast("PIN demo berhasil diperbarui!"))
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setReduceMotion(reduce: Boolean) {
        viewModelScope.launch { prefsRepo.setReduceMotion(reduce) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) }
    }

    fun toggleHideBalance() {
        viewModelScope.launch {
            prefsRepo.setHideBalance(!preferences.value.hideBalance)
        }
    }

    fun refreshHome() {
        viewModelScope.launch {
            _isRefreshing.value = true
            kotlinx.coroutines.delay(650L)
            _isRefreshing.value = false
            _events.emit(PokoEvent.Toast("Saldo sudah paling segar!"))
        }
    }

    fun performTransfer(
        contact: ContactEntity,
        amount: Long,
        note: String,
        sticker: String,
        onResult: (Result<TransactionEntity>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.executeTransfer(contact, amount, note, sticker)
            onResult(result)
            result.onFailure {
                _events.emit(PokoEvent.Toast(it.message ?: "Transfer gagal"))
            }
        }
    }

    fun performTopUp(amount: Long, source: String = "Virtual Account Demo") {
        viewModelScope.launch {
            val result = repository.executeTopUp(amount, source)
            result.onSuccess {
                _events.emit(PokoEvent.Toast("Top up berhasil! Saldo bertambah."))
            }.onFailure {
                _events.emit(PokoEvent.Toast(it.message ?: "Top up gagal"))
            }
        }
    }

    fun performQrisPayment(
        merchantName: String,
        merchantArea: String,
        category: TxCategory,
        amount: Long,
        onResult: (Result<TransactionEntity>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.executeQrisPayment(merchantName, merchantArea, category, amount)
            onResult(result)
            result.onFailure {
                _events.emit(PokoEvent.Toast(it.message ?: "Pembayaran gagal"))
            }
        }
    }

    fun depositToPocket(pocketId: Int, pocketName: String, amount: Long, onDone: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.depositToPocket(pocketId, amount)
            result.onSuccess { hitTarget ->
                if (hitTarget) {
                    _events.emit(PokoEvent.PocketGoalReached(pocketName))
                } else {
                    _events.emit(PokoEvent.Toast("Berhasil nabung ke $pocketName!"))
                }
                onDone(hitTarget)
            }.onFailure {
                _events.emit(PokoEvent.Toast(it.message ?: "Gagal mengisi kantong"))
            }
        }
    }

    fun withdrawFromPocket(pocketId: Int, pocketName: String, amount: Long) {
        viewModelScope.launch {
            val result = repository.withdrawFromPocket(pocketId, amount)
            result.onSuccess {
                _events.emit(PokoEvent.Toast("Dana ditarik dari $pocketName."))
            }.onFailure {
                _events.emit(PokoEvent.Toast(it.message ?: "Gagal menarik dana"))
            }
        }
    }

    fun createPocket(name: String, theme: PocketTheme, targetAmount: Long) {
        viewModelScope.launch {
            repository.createPocket(name, theme, targetAmount)
            _events.emit(PokoEvent.Toast("Kantong \"$name\" siap diisi!"))
        }
    }

    fun deletePocket(pocketId: Int) {
        viewModelScope.launch {
            repository.deletePocket(pocketId)
            _events.emit(PokoEvent.Toast("Kantong dihapus & saldo dikembalikan."))
        }
    }

    fun notifySplitBill(count: Int, summary: String) {
        viewModelScope.launch {
            _events.emit(PokoEvent.Toast("Tagihan simulasi dikirim ke $count teman! $summary"))
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            prefsRepo.setPinCode("123456")
            _events.emit(PokoEvent.Toast("Data demo direset ke kondisi awal."))
        }
    }
}
