package com.windtrip.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.windtrip.app.data.TripRepository
import com.windtrip.app.model.AppSettings
import com.windtrip.app.model.PackingCategory
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripStop
import com.windtrip.app.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WindTripViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = TripRepository(application)

  val trips: StateFlow<List<Trip>> = repository.trips
  val settings: StateFlow<AppSettings> = repository.settings

  private val _selectedTripId = MutableStateFlow<String?>(null)
  val selectedTripId: StateFlow<String?> = _selectedTripId.asStateFlow()

  private val _selectedDayIndex = MutableStateFlow(0)
  val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

  init {
    viewModelScope.launch {
      repository.loadInitialData()
    }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch {
      repository.setThemeMode(mode)
    }
  }

  fun setAmapWebKey(key: String) {
    viewModelScope.launch {
      repository.setAmapWebKey(key)
    }
  }

  fun setPreferredMapApp(app: PreferredMapApp) {
    viewModelScope.launch {
      repository.setPreferredMapApp(app)
    }
  }

  fun openTrip(tripId: String) {
    _selectedTripId.value = tripId
    _selectedDayIndex.value = 0
  }

  fun closeTrip() {
    _selectedTripId.value = null
    _selectedDayIndex.value = 0
  }

  fun selectDay(index: Int) {
    _selectedDayIndex.value = index.coerceAtLeast(0)
  }

  fun createTrip(
    title: String,
    destination: String,
    startDateIso: String,
    dayCount: Int,
    note: String,
    coverStyle: Int,
    openAfterCreate: Boolean = true,
  ) {
    viewModelScope.launch {
      val created = repository.createTrip(
        title = title,
        destination = destination,
        startDateIso = startDateIso,
        dayCount = dayCount,
        note = note,
        coverStyle = coverStyle,
      )
      if (openAfterCreate) {
        _selectedTripId.value = created.id
        _selectedDayIndex.value = 0
      }
    }
  }

  fun importTrip(trip: Trip, openAfterImport: Boolean = true) {
    viewModelScope.launch {
      val saved = repository.importTrip(trip)
      if (openAfterImport) {
        _selectedTripId.value = saved.id
        _selectedDayIndex.value = 0
      }
    }
  }

  fun updateTripMeta(
    tripId: String,
    title: String,
    destination: String,
    startDateIso: String,
    note: String,
    coverStyle: Int,
  ) {
    viewModelScope.launch {
      repository.updateTripMeta(tripId, title, destination, startDateIso, note, coverStyle)
    }
  }

  fun deleteTrip(tripId: String) {
    viewModelScope.launch {
      if (_selectedTripId.value == tripId) {
        _selectedTripId.value = null
        _selectedDayIndex.value = 0
      }
      repository.deleteTrip(tripId)
    }
  }

  fun setTripCompleted(tripId: String, completed: Boolean) {
    viewModelScope.launch {
      repository.setTripCompleted(tripId, completed)
    }
  }

  fun updateTripReflection(
    tripId: String,
    reflectionTitle: String,
    reflection: String,
    highlights: String,
    rating: Int,
    photoPaths: List<String>? = null,
  ) {
    viewModelScope.launch {
      repository.updateTripReflection(
        tripId = tripId,
        reflectionTitle = reflectionTitle,
        reflection = reflection,
        highlights = highlights,
        rating = rating,
        photoPaths = photoPaths,
      )
    }
  }

  fun addDay(tripId: String) {
    viewModelScope.launch {
      val idx = repository.addDay(tripId)
      _selectedDayIndex.value = idx
    }
  }

  fun deleteDay(tripId: String, dayId: String) {
    viewModelScope.launch {
      repository.deleteDay(tripId, dayId)
      val currentTrip = trips.value.find { it.id == tripId }
      val maxIndex = ((currentTrip?.days?.size ?: 1) - 1).coerceAtLeast(0)
      if (_selectedDayIndex.value > maxIndex) {
        _selectedDayIndex.value = maxIndex
      }
    }
  }

  fun updateDayTitle(tripId: String, dayId: String, title: String) {
    viewModelScope.launch {
      repository.updateDayTitle(tripId, dayId, title)
    }
  }

  fun upsertStop(tripId: String, dayId: String, stop: TripStop) {
    viewModelScope.launch {
      repository.upsertStop(tripId, dayId, stop)
    }
  }

  fun deleteStopWithUndo(
    tripId: String,
    dayId: String,
    stopId: String,
    onDeleted: (TripStop, Int) -> Unit,
  ) {
    viewModelScope.launch {
      val removed = repository.deleteStop(tripId, dayId, stopId)
      if (removed != null) {
        onDeleted(removed.first, removed.second)
      }
    }
  }

  fun restoreStopAt(tripId: String, dayId: String, stop: TripStop, index: Int) {
    viewModelScope.launch {
      repository.restoreStopAt(tripId, dayId, stop, index)
    }
  }

  fun moveStopToDay(
    tripId: String,
    fromDayId: String,
    toDayId: String,
    stopId: String,
    onMoved: () -> Unit = {},
  ) {
    viewModelScope.launch {
      if (repository.moveStopToDay(tripId, fromDayId, toDayId, stopId)) {
        onMoved()
      }
    }
  }

  fun sortDayStopsByTime(tripId: String, dayId: String) {
    viewModelScope.launch {
      repository.sortDayStopsByTime(tripId, dayId)
    }
  }

  fun toggleStopVisited(tripId: String, dayId: String, stopId: String) {
    viewModelScope.launch {
      repository.toggleStopVisited(tripId, dayId, stopId)
    }
  }

  fun moveStop(tripId: String, dayId: String, stopId: String, moveUp: Boolean) {
    viewModelScope.launch {
      repository.moveStop(tripId, dayId, stopId, moveUp)
    }
  }

  fun updateStopTransport(
    tripId: String,
    dayId: String,
    stopId: String,
    mode: TransportMode,
    duration: String,
  ) {
    viewModelScope.launch {
      repository.updateStopTransport(tripId, dayId, stopId, mode, duration)
    }
  }

  fun addPackingItem(tripId: String, name: String, category: PackingCategory) {
    viewModelScope.launch {
      repository.addPackingItem(tripId, name, category)
    }
  }

  fun togglePackingItem(tripId: String, itemId: String) {
    viewModelScope.launch {
      repository.togglePackingItem(tripId, itemId)
    }
  }

  fun deletePackingItem(tripId: String, itemId: String) {
    viewModelScope.launch {
      repository.deletePackingItem(tripId, itemId)
    }
  }

  fun appendPackingPreset(tripId: String, preset: String) {
    viewModelScope.launch {
      repository.appendPackingPreset(tripId, preset)
    }
  }
}
