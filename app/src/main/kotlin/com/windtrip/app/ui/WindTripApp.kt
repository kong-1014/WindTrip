package com.windtrip.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.windtrip.app.ui.components.AmapKeySettingsSheet
import com.windtrip.app.ui.components.ProvideWindAnimationClock
import com.windtrip.app.ui.components.ThemePickerSheet
import com.windtrip.app.ui.components.WindDynamicBackground
import com.windtrip.app.ui.screens.TripDetailScreen
import com.windtrip.app.ui.screens.TripListScreen
import com.windtrip.app.ui.theme.WindTripTheme

@Composable
fun WindTripApp(
  onDarkThemeChanged: (Boolean) -> Unit,
  viewModel: WindTripViewModel = viewModel(),
) {
  val trips by viewModel.trips.collectAsStateWithLifecycle()
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val selectedTripId by viewModel.selectedTripId.collectAsStateWithLifecycle()
  val selectedDayIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()

  var showThemePicker by remember { mutableStateOf(false) }
  var showAmapKeySheet by remember { mutableStateOf(false) }

  LaunchedEffect(settings.themeMode.isDark) {
    onDarkThemeChanged(settings.themeMode.isDark)
  }

  val activeTrip = trips.find { it.id == selectedTripId }

  BackHandler(enabled = activeTrip != null) {
    viewModel.closeTrip()
  }

  WindTripTheme(themeMode = settings.themeMode) {
    ProvideWindAnimationClock {
      Box(modifier = Modifier.fillMaxSize()) {
        // 全屏 120Hz 单时钟动态主题背景层
        WindDynamicBackground(themeMode = settings.themeMode)

        AnimatedContent(
          targetState = activeTrip,
          transitionSpec = {
            if (targetState != null && initialState == null) {
              (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 6 } + fadeOut())
            } else if (targetState == null && initialState != null) {
              (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 6 } + fadeOut())
            } else {
              fadeIn() togetherWith fadeOut()
            }
          },
          contentKey = { it?.id },
          label = "wind_trip_nav",
        ) { trip ->
          if (trip == null) {
            TripListScreen(
              trips = trips,
              currentTheme = settings.themeMode,
              onOpenTrip = viewModel::openTrip,
              onOpenThemePicker = { showThemePicker = true },
              onCreateTrip = { title, destination, startDateIso, dayCount, note, coverStyle ->
                viewModel.createTrip(title, destination, startDateIso, dayCount, note, coverStyle)
              },
              onImportTrip = { imported -> viewModel.importTrip(imported) },
              onUpdateTrip = { tripId, title, destination, startDateIso, note, coverStyle ->
                viewModel.updateTripMeta(tripId, title, destination, startDateIso, note, coverStyle)
              },
              onDeleteTrip = viewModel::deleteTrip,
              onSetTripCompleted = viewModel::setTripCompleted,
              onUpdateReflection = { tripId, rTitle, rBody, rHighlights, rRating, photos ->
                viewModel.updateTripReflection(tripId, rTitle, rBody, rHighlights, rRating, photos)
              },
            )
          } else {
            TripDetailScreen(
              trip = trip,
              selectedDayIndex = selectedDayIndex,
              amapWebKey = settings.amapWebKey,
              preferredMapApp = settings.preferredMapApp,
              onSelectPreferredMap = viewModel::setPreferredMapApp,
              onBack = viewModel::closeTrip,
              onOpenThemePicker = { showThemePicker = true },
              onOpenAmapSettings = { showAmapKeySheet = true },
              onSelectDay = viewModel::selectDay,
              onAddDay = { viewModel.addDay(trip.id) },
              onDeleteDay = { dayId -> viewModel.deleteDay(trip.id, dayId) },
              onUpdateDayTitle = { dayId, title -> viewModel.updateDayTitle(trip.id, dayId, title) },
              onUpdateTripMeta = { title, destination, startDateIso, note, coverStyle ->
                viewModel.updateTripMeta(trip.id, title, destination, startDateIso, note, coverStyle)
              },
              onSetTripCompleted = { completed -> viewModel.setTripCompleted(trip.id, completed) },
              onUpdateReflection = { rTitle, rBody, rHighlights, rRating, photos ->
                viewModel.updateTripReflection(trip.id, rTitle, rBody, rHighlights, rRating, photos)
              },
              onUpsertStop = { dayId, stop -> viewModel.upsertStop(trip.id, dayId, stop) },
              onDeleteStopWithUndo = { dayId, stopId, onDeleted ->
                viewModel.deleteStopWithUndo(trip.id, dayId, stopId, onDeleted)
              },
              onRestoreStopAt = { dayId, stop, idx ->
                viewModel.restoreStopAt(trip.id, dayId, stop, idx)
              },
              onMoveStopToDay = { fromDayId, toDayId, stopId, onMoved ->
                viewModel.moveStopToDay(trip.id, fromDayId, toDayId, stopId, onMoved)
              },
              onSortDayStopsByTime = { dayId -> viewModel.sortDayStopsByTime(trip.id, dayId) },
              onToggleStopVisited = { dayId, stopId -> viewModel.toggleStopVisited(trip.id, dayId, stopId) },
              onMoveStop = { dayId, stopId, moveUp -> viewModel.moveStop(trip.id, dayId, stopId, moveUp) },
              onUpdateStopTransport = { dayId, stopId, mode, duration ->
                viewModel.updateStopTransport(trip.id, dayId, stopId, mode, duration)
              },
              onAddPackingItem = { name, cat -> viewModel.addPackingItem(trip.id, name, cat) },
              onTogglePackingItem = { itemId -> viewModel.togglePackingItem(trip.id, itemId) },
              onDeletePackingItem = { itemId -> viewModel.deletePackingItem(trip.id, itemId) },
              onApplyPackingPreset = { preset -> viewModel.appendPackingPreset(trip.id, preset) },
            )
          }
        }
      }

      if (showThemePicker) {
        ThemePickerSheet(
          currentTheme = settings.themeMode,
          preferredMapApp = settings.preferredMapApp,
          amapWebKey = settings.amapWebKey,
          onSelectTheme = viewModel::setThemeMode,
          onSelectPreferredMap = viewModel::setPreferredMapApp,
          onOpenAmapSettings = { showAmapKeySheet = true },
          onDismiss = { showThemePicker = false },
        )
      }

      if (showAmapKeySheet) {
        AmapKeySettingsSheet(
          currentKey = settings.amapWebKey,
          onSaveKey = viewModel::setAmapWebKey,
          onDismiss = { showAmapKeySheet = false },
        )
      }
    }
  }
}
