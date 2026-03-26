package com.example.graphqltraining

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.graphqltraining.type.LiftStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

data class LiftUI(val id: String, val name: String, val status: LiftStatus, val capacity: Int)

class LiftViewModel : ViewModel() {

    private val _lifts = MutableStateFlow<List<LiftUI>>(emptyList())
    val lifts = _lifts.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    // most recent update, pulled from subscription (websocket)
    private val _lastUpdate = MutableStateFlow("")
    val lastUpdate = _lastUpdate.asStateFlow()

    init {
        fetchLifts()
        observeStatusChanges()
    }

    //query - get request
    fun fetchLifts() {
        viewModelScope.launch {
            _loading.value = true
            try {
                Log.d("LiftViewModel", "Fetching all lifts...")
                val response = GraphQLClient.apolloClient.query(GetLiftsQuery()).execute()
                _lifts.value = response.data?.allLifts?.map {
                    LiftUI(it.id, it.name, it.status, it.capacity)
                } ?: emptyList()
            } catch (e: Exception) {
                Log.e("liftViewModel", "Fetch failed", e)
            } finally {
                _loading.value = false
            }
        }
    }

    //subscription - listening actively for changes from the server; equivalent to a web socket
    private fun observeStatusChanges() {
        viewModelScope.launch {
            Log.d("LiftViewModel", "Starting subscription...")
            GraphQLClient.apolloClient.subscription(OnLiftStatusChangeSubscription())
                .toFlow()
                .retryWhen { cause, attempt ->
                    Log.w("LiftViewModel", "Subscription retry $attempt due to $cause")
                    delay(2000)
                    true
                }
                .collect { response ->
                    Log.d("LiftViewModel", "Subscription event received: ${response.data}")

                    response.data?.liftStatusChange?.let { change ->
                        _lastUpdate.value = "${change.name} is now ${change.status}"

                        // Update the lift in the current list
                        _lifts.value = _lifts.value.map {
                            if (it.id == change.id) {
                                it.copy(status = change.status)
                            } else it
                        }
                    }
                }
        }
    }

    //mutation - requesting server changed something
    fun toggleLiftStatus(id: String, currentStatus: LiftStatus) {
        val nextStatus = when(currentStatus) {
            LiftStatus.OPEN -> LiftStatus.CLOSED
            LiftStatus.CLOSED -> LiftStatus.HOLD
            else -> LiftStatus.OPEN
        }
        viewModelScope.launch {
            try {
                Log.d("LiftViewModel", "Toggling Lift $id to $nextStatus")
                val response = GraphQLClient.apolloClient.mutation(SetLiftStatusMutation(id, nextStatus)).execute()
                response.data?.setLiftStatus?.let { updatedLift ->
                    _lifts.value = _lifts.value.map {
                        if (it.id == updatedLift.id) {
                            it.copy(status = updatedLift.status)
                        } else it
                    }
                    Log.d("LiftViewModel", "UI updated locally for ${updatedLift.name}")

                }
            } catch (e: Exception) {
                Log.e("LiftViewModel", "Mutation failed", e)
            }
        }
    }
}

