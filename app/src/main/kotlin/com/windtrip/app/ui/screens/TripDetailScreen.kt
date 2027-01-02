package com.windtrip.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.PackingCategory
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripDay
import com.windtrip.app.model.TripStop
import com.windtrip.app.navigation.MapNavigationHelper
import com.windtrip.app.ui.components.CircularProgressBadge
import com.windtrip.app.ui.components.HotelsOverviewSheet
import com.windtrip.app.ui.components.MapNavigationSheet
import com.windtrip.app.ui.components.MoveStopToDayDialog
import com.windtrip.app.ui.components.PackingChecklistSheet
import com.windtrip.app.ui.components.PhotoLightboxDialog
import com.windtrip.app.ui.components.PhotoMemoryThumbnail
import com.windtrip.app.ui.components.StopEditorSheet
import com.windtrip.app.ui.components.TransportQuickEditDialog
import com.windtrip.app.ui.components.TripEditorSheet
import com.windtrip.app.ui.components.TripReflectionSheet
import com.windtrip.app.ui.components.TripShareSheet
import com.windtrip.app.ui.components.glassBorderBrush
import com.windtrip.app.ui.components.icon
import com.windtrip.app.ui.components.visual
import com.windtrip.app.ui.components.windBounceClickable
import com.windtrip.app.ui.components.windFieldColors
import com.windtrip.app.ui.theme.WindColors
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun TripDetailScreen(
  trip: Trip,
  selectedDayIndex: Int,
  amapWebKey: String,
  preferredMapApp: PreferredMapApp,
  onSelectPreferredMap: (PreferredMapApp) -> Unit,
  onBack: () -> Unit,
  onOpenThemePicker: () -> Unit,
  onOpenAmapSettings: () -> Unit,
  onSelectDay: (Int) -> Unit,
  onAddDay: () -> Unit,
  onDeleteDay: (dayId: String) -> Unit,
  onUpdateDayTitle: (dayId: String, title: String) -> Unit,
  onUpdateTripMeta: (title: String, destination: String, startDateIso: String, note: String, coverStyle: Int) -> Unit,
  onSetTripCompleted: (Boolean) -> Unit,
  onUpdateReflection: (
    reflectionTitle: String,
    reflection: String,
    highlights: String,
    rating: Int,
    photoPaths: List<String>,
  ) -> Unit,
  onUpsertStop: (dayId: String, stop: TripStop) -> Unit,
  onDeleteStopWithUndo: (dayId: String, stopId: String, onDeleted: (TripStop, Int) -> Unit) -> Unit,
  onRestoreStopAt: (dayId: String, stop: TripStop, index: Int) -> Unit,
  onMoveStopToDay: (fromDayId: String, toDayId: String, stopId: String, onMoved: () -> Unit) -> Unit,
  onSortDayStopsByTime: (dayId: String) -> Unit,
  onToggleStopVisited: (dayId: String, stopId: String) -> Unit,
  onMoveStop: (dayId: String, stopId: String, moveUp: Boolean) -> Unit,
  onUpdateStopTransport: (dayId: String, stopId: String, mode: TransportMode, duration: String) -> Unit,
  onAddPackingItem: (name: String, category: PackingCategory) -> Unit,
  onTogglePackingItem: (itemId: String) -> Unit,
  onDeletePackingItem: (itemId: String) -> Unit,
  onApplyPackingPreset: (preset: String) -> Unit,
) {
  val context = LocalContext.current
  val tokens = WindColors
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val snackbarHostState = remember { SnackbarHostState() }

  val dayCount = trip.days.size.coerceAtLeast(1)
  val initialPage = selectedDayIndex.coerceIn(0, dayCount - 1)
  val dayPagerState = rememberPagerState(initialPage = initialPage, pageCount = { trip.days.size.coerceAtLeast(1) })
  val dayRowState = rememberLazyListState()

  // 仅在外部真正新增天数或主动指定天数时滚动，避免与手势滑动互相打架
  LaunchedEffect(selectedDayIndex, trip.days.size) {
    val target = selectedDayIndex.coerceIn(0, (trip.days.lastIndex).coerceAtLeast(0))
    if (!dayPagerState.isScrollInProgress && dayPagerState.settledPage != target) {
      dayPagerState.animateScrollToPage(target)
    }
  }
  // 使用 settledPage（滑动完全停稳后才通知 ViewModel），彻底消除滑动中途触发整页重组导致的卡顿！
  LaunchedEffect(dayPagerState) {
    snapshotFlow { dayPagerState.settledPage }
      .distinctUntilChanged()
      .collect { settled ->
        if (settled != selectedDayIndex) {
          onSelectDay(settled)
        }
        if (trip.days.isNotEmpty()) {
          dayRowState.animateScrollToItem(settled.coerceIn(0, trip.days.lastIndex))
        }
      }
  }

  val activeDayIndex = dayPagerState.currentPage.coerceIn(0, (trip.days.lastIndex).coerceAtLeast(0))
  val activeDay: TripDay? = trip.days.getOrNull(activeDayIndex)

  var showAddStopSheet by remember { mutableStateOf(false) }
  var editingStop by remember { mutableStateOf<Pair<String, TripStop>?>(null) }
  var navigatingStop by remember { mutableStateOf<TripStop?>(null) }
  var quickTransportStop by remember { mutableStateOf<Pair<String, TripStop>?>(null) }
  var movingStop by remember { mutableStateOf<Pair<String, TripStop>?>(null) }
  var showEditTripSheet by remember { mutableStateOf(false) }
  var showHotelsSheet by remember { mutableStateOf(false) }
  var showPackingSheet by remember { mutableStateOf(false) }
  var showShareSheet by remember { mutableStateOf(false) }
  var showReflectionSheet by remember { mutableStateOf(false) }
  var showDayTitleDialog by remember { mutableStateOf(false) }
  var showDeleteDayDialog by remember { mutableStateOf(false) }
  var lightboxPhoto by remember { mutableStateOf<String?>(null) }

  // 智能导航处理：轻点按偏好直达或弹选择框，长按永远弹完整选择面板
  val smartNavigate: (TripStop) -> Unit = { stop ->
    MapNavigationHelper.navigateWithPreference(
      context = context,
      stop = stop,
      tripDestination = trip.destination,
      preferred = preferredMapApp,
      onOpenChooser = { navigatingStop = stop },
    )
  }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
          .navigationBarsPadding()
          .padding(bottom = 72.dp),
      ) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = if (tokens.isDark) Color(0xFF1F3866) else Color(0xFF1E2E3E),
          contentColor = Color.White,
          actionColor = Color(0xFF7BE4FF),
          shape = RoundedCornerShape(16.dp),
        )
      }
    },
    floatingActionButton = {
      if (activeDay != null) {
        ExtendedFloatingActionButton(
          onClick = { showAddStopSheet = true },
          containerColor = tokens.primary,
          contentColor = if (tokens.isDark) Color(0xFF071B33) else Color.White,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.navigationBarsPadding(),
          icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
          text = { Text("添加景点/酒店", fontWeight = FontWeight.SemiBold) },
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // 顶部一体化通透渐变头部：无缝融入小米 13 状态栏与动态背景
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Transparent,
                tokens.bgTop.copy(alpha = 0.22f),
                tokens.surface.copy(alpha = 0.52f),
              ),
            ),
          ),
      ) {
        TripDetailTopBar(
          trip = trip,
          onBack = onBack,
          onOpenHotels = { showHotelsSheet = true },
          onOpenPacking = { showPackingSheet = true },
          onOpenShare = { showShareSheet = true },
          onOpenThemePicker = onOpenThemePicker,
          onEditTrip = { showEditTripSheet = true },
          onToggleCompleted = {
            val nextCompleted = !trip.isCompleted
            onSetTripCompleted(nextCompleted)
            if (nextCompleted) {
              showReflectionSheet = true
            }
          },
          onOpenReflection = { showReflectionSheet = true },
        )

        DetailToolsStrip(
          trip = trip,
          preferredMapApp = preferredMapApp,
          onOpenHotels = { showHotelsSheet = true },
          onOpenPacking = { showPackingSheet = true },
          onOpenShare = { showShareSheet = true },
          onCompleteOrReflect = {
            if (!trip.isCompleted) {
              onSetTripCompleted(true)
            }
            showReflectionSheet = true
          },
        )

        DaySelectorStrip(
          trip = trip,
          selectedDayIndex = activeDayIndex,
          listState = dayRowState,
          onSelectDay = { idx ->
            scope.launch { dayPagerState.animateScrollToPage(idx) }
          },
          onAddDay = onAddDay,
        )
      }

      // 行程详情页左右滑动切换「Day 1 ⇄ Day 2 ⇄ Day 3」（零离屏页预绘负担 + contentType 复用）
      HorizontalPager(
        state = dayPagerState,
        beyondViewportPageCount = 0,
        key = { idx -> trip.days.getOrNull(idx)?.id ?: idx },
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) { pageIdx ->
        val day = trip.days.getOrNull(pageIdx) ?: return@HorizontalPager
        val nextUnvisited = remember(day.stops) { day.stops.firstOrNull { !it.isVisited } }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          // 已完成旅程：顶部展示可点击编辑的「旅途感悟与相册记忆墙」
          if (trip.isCompleted) {
            item(key = "reflection_banner_${trip.id}_$pageIdx", contentType = "reflection") {
              CompletedReflectionBanner(
                trip = trip,
                onClick = { showReflectionSheet = true },
                onPreviewPhoto = { lightboxPhoto = it },
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }

          // 「下一站去哪」顶部快捷出发卡（有日程站点时自动展示）
          if (day.stops.isNotEmpty() && !trip.isCompleted) {
            item(key = "next_stop_hero_${day.id}", contentType = "next_stop") {
              NextStopHeroCard(
                nextStop = nextUnvisited,
                totalCount = day.stops.size,
                visitedCount = day.stops.count { it.isVisited },
                preferredMapApp = preferredMapApp,
                onNavigateNow = { stop -> smartNavigate(stop) },
                onOpenMapChooser = { stop -> navigatingStop = stop },
                onCheckInNow = { stop ->
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onToggleStopVisited(day.id, stop.id)
                },
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }

          item(key = "day_banner_${day.id}", contentType = "day_header") {
            DayHeaderBanner(
              dayIndex = pageIdx,
              dateText = DateUtils.formatDayFullDate(trip.startDateIso, pageIdx),
              day = day,
              canDeleteDay = trip.days.size > 1,
              onEditTheme = { showDayTitleDialog = true },
              onSortByTime = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSortDayStopsByTime(day.id)
                scope.launch {
                  snackbarHostState.currentSnackbarData?.dismiss()
                  snackbarHostState.showSnackbar("已按时间先后排好 Day ${pageIdx + 1} 日程", duration = SnackbarDuration.Short)
                }
              },
              onDeleteDay = { showDeleteDayDialog = true },
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          if (day.stops.isEmpty()) {
            item(key = "empty_day_${day.id}", contentType = "empty") {
              EmptyDayCard(onAddClick = { showAddStopSheet = true })
            }
          } else {
            itemsIndexed(
              items = day.stops,
              key = { _, stop -> stop.id },
              contentType = { _, stop -> stop.category },
            ) { index, stop ->
              if (index > 0 || stop.transportDuration.isNotEmpty()) {
                TransportConnectorRow(
                  mode = stop.transportMode,
                  duration = stop.transportDuration,
                  isFirstStop = index == 0,
                  onClick = { quickTransportStop = day.id to stop },
                )
              }

              TimelineStopCard(
                stop = stop,
                canMoveUp = index > 0,
                canMoveDown = index < day.stops.lastIndex,
                canMoveAcrossDays = trip.days.size > 1,
                preferredMapApp = preferredMapApp,
                onNavigate = { smartNavigate(stop) },
                onLongPressNavigate = { navigatingStop = stop },
                onToggleVisited = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onToggleStopVisited(day.id, stop.id)
                },
                onEdit = { editingStop = day.id to stop },
                onMoveToDay = { movingStop = day.id to stop },
                onDelete = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onDeleteStopWithUndo(day.id, stop.id) { removedStop, removedIndex ->
                    scope.launch {
                      snackbarHostState.currentSnackbarData?.dismiss()
                      val res = snackbarHostState.showSnackbar(
                        message = "已移除「${removedStop.name}」",
                        actionLabel = "撤销",
                        duration = SnackbarDuration.Short,
                      )
                      if (res == SnackbarResult.ActionPerformed) {
                        onRestoreStopAt(day.id, removedStop, removedIndex)
                      }
                    }
                  }
                },
                onMoveUp = { onMoveStop(day.id, stop.id, true) },
                onMoveDown = { onMoveStop(day.id, stop.id, false) },
              )
            }
          }
        }
      }
    }
  }

  // 添加站点
  if (showAddStopSheet && activeDay != null) {
    StopEditorSheet(
      existingStop = null,
      tripDestination = trip.destination,
      amapWebKey = amapWebKey,
      onOpenAmapSettings = onOpenAmapSettings,
      onDismiss = { showAddStopSheet = false },
      onSave = { newStop ->
        showAddStopSheet = false
        onUpsertStop(activeDay.id, newStop)
      },
    )
  }

  // 编辑站点
  editingStop?.let { (dayId, stopToEdit) ->
    StopEditorSheet(
      existingStop = stopToEdit,
      tripDestination = trip.destination,
      amapWebKey = amapWebKey,
      onOpenAmapSettings = onOpenAmapSettings,
      onDismiss = { editingStop = null },
      onSave = { updated ->
        editingStop = null
        onUpsertStop(dayId, updated)
      },
    )
  }

  // 跨天一键移动站点
  movingStop?.let { (fromDayId, stopToMove) ->
    MoveStopToDayDialog(
      stop = stopToMove,
      trip = trip,
      currentDayId = fromDayId,
      onSelectTargetDay = { targetDayId, targetIdx ->
        onMoveStopToDay(fromDayId, targetDayId, stopToMove.id) {
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val res = snackbarHostState.showSnackbar(
              message = "已将「${stopToMove.name}」移至 Day ${targetIdx + 1}",
              actionLabel = "去查看",
              duration = SnackbarDuration.Short,
            )
            if (res == SnackbarResult.ActionPerformed) {
              dayPagerState.animateScrollToPage(targetIdx)
            }
          }
        }
      },
      onDismiss = { movingStop = null },
    )
  }

  // 一键跳转高德 / 百度完整面板
  navigatingStop?.let { stop ->
    MapNavigationSheet(
      stop = stop,
      tripDestination = trip.destination,
      preferredMapApp = preferredMapApp,
      onSelectPreferredMap = onSelectPreferredMap,
      onDismiss = { navigatingStop = null },
    )
  }

  // 快捷调整出行方式
  quickTransportStop?.let { (dayId, transportTarget) ->
    TransportQuickEditDialog(
      currentMode = transportTarget.transportMode,
      currentDuration = transportTarget.transportDuration,
      onDismiss = { quickTransportStop = null },
      onSave = { mode, duration ->
        quickTransportStop = null
        onUpdateStopTransport(dayId, transportTarget.id, mode, duration)
      },
    )
  }

  if (showHotelsSheet) {
    HotelsOverviewSheet(
      trip = trip,
      onDismiss = { showHotelsSheet = false },
      onNavigateHotel = { hotel -> smartNavigate(hotel) },
    )
  }

  if (showPackingSheet) {
    PackingChecklistSheet(
      trip = trip,
      onAddItem = onAddPackingItem,
      onToggleItem = onTogglePackingItem,
      onDeleteItem = onDeletePackingItem,
      onApplyPreset = onApplyPackingPreset,
      onDismiss = { showPackingSheet = false },
    )
  }

  if (showShareSheet) {
    TripShareSheet(trip = trip, onDismiss = { showShareSheet = false })
  }

  if (showReflectionSheet) {
    TripReflectionSheet(
      trip = trip,
      onDismiss = { showReflectionSheet = false },
      onSave = onUpdateReflection,
    )
  }

  lightboxPhoto?.let { file ->
    PhotoLightboxDialog(fileName = file, onDismiss = { lightboxPhoto = null })
  }

  if (showEditTripSheet) {
    TripEditorSheet(
      existingTrip = trip,
      onDismiss = { showEditTripSheet = false },
      onSave = { title, destination, startDateIso, _, note, coverStyle ->
        showEditTripSheet = false
        onUpdateTripMeta(title, destination, startDateIso, note, coverStyle)
      },
    )
  }

  if (showDayTitleDialog && activeDay != null) {
    var draftTitle by remember(activeDay.id) { mutableStateOf(activeDay.title) }
    AlertDialog(
      onDismissRequest = { showDayTitleDialog = false },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("Day ${activeDayIndex + 1} 今日主题", color = tokens.textPrimary) },
      text = {
        OutlinedTextField(
          value = draftTitle,
          onValueChange = { draftTitle = it },
          label = { Text("如：洱海骑行、古城慢逛（选填）") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = windFieldColors(),
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDayTitleDialog = false
            onUpdateDayTitle(activeDay.id, draftTitle)
          },
        ) { Text("保存", color = tokens.primary, fontWeight = FontWeight.SemiBold) }
      },
      dismissButton = {
        TextButton(onClick = { showDayTitleDialog = false }) { Text("取消", color = tokens.textSecondary) }
      },
    )
  }

  if (showDeleteDayDialog && activeDay != null && trip.days.size > 1) {
    AlertDialog(
      onDismissRequest = { showDeleteDayDialog = false },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("删除 Day ${activeDayIndex + 1}？", color = tokens.textPrimary) },
      text = { Text("这一天的 ${activeDay.stops.size} 个行程节点也会一起删除。", color = tokens.textSecondary) },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDayDialog = false
            onDeleteDay(activeDay.id)
          },
        ) { Text("删除", color = tokens.danger, fontWeight = FontWeight.SemiBold) }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDayDialog = false }) { Text("取消", color = tokens.textSecondary) }
      },
    )
  }
}

/**
 * 「下一站去哪」顶部快捷出发 Hero 卡片（带弹簧动画切换下一站 + 1秒直达导航）
 */
@Composable
private fun NextStopHeroCard(
  nextStop: TripStop?,
  totalCount: Int,
  visitedCount: Int,
  preferredMapApp: PreferredMapApp,
  onNavigateNow: (TripStop) -> Unit,
  onOpenMapChooser: (TripStop) -> Unit,
  onCheckInNow: (TripStop) -> Unit,
) {
  val tokens = WindColors

  AnimatedContent(
    targetState = nextStop,
    transitionSpec = {
      (slideInVertically { it / 3 } + fadeIn()) togetherWith (slideOutVertically { -it / 3 } + fadeOut())
    },
    contentKey = { it?.id ?: "all_done" },
    label = "next_stop_hero",
  ) { stop ->
    if (stop == null) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = tokens.scenicSoft,
        border = BorderStroke(1.dp, tokens.scenicAccent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.scenicAccent, modifier = Modifier.size(22.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("今日全部 $totalCount 站已打卡完成！", style = MaterialTheme.typography.titleSmall, color = tokens.scenicAccent)
            Text("可以左右滑动看看明天的行程，或早点回酒店休息啦", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
          }
        }
      }
    } else {
      val visual = stop.category.visual()
      val navLabel = when (preferredMapApp) {
        PreferredMapApp.AMAP -> "高德出发"
        PreferredMapApp.BAIDU -> "百度出发"
        PreferredMapApp.ASK -> "一键出发"
      }
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = tokens.surface,
        border = BorderStroke(1.2.dp, glassBorderBrush()),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 13.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .background(tokens.primary, CircleShape),
                )
                Text("下一站去哪 · ${stop.time}", style = MaterialTheme.typography.labelLarge, color = tokens.primaryDark)
                Surface(shape = RoundedCornerShape(8.dp), color = visual.container) {
                  Text(
                    text = stop.category.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = visual.accent,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = "已打卡 $visitedCount/$totalCount",
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary,
              )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stop.name,
                style = MaterialTheme.typography.titleLarge,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(stop.transportMode.icon(), contentDescription = null, tint = tokens.primary, modifier = Modifier.size(14.dp))
                Text(
                  text = buildString {
                    append(stop.transportMode.label)
                    if (stop.transportDuration.isNotEmpty()) append(" ${stop.transportDuration}")
                    if (stop.address.isNotEmpty()) append(" · ${stop.address}")
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = tokens.primary,
                modifier = Modifier
                  .weight(1.4f)
                  .windBounceClickable(
                    onClick = { onNavigateNow(stop) },
                    onLongClick = { onOpenMapChooser(stop) },
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Navigation,
                    contentDescription = null,
                    tint = if (tokens.isDark) Color(0xFF071B33) else Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(5.dp))
                  Text(
                    text = navLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (tokens.isDark) Color(0xFF071B33) else Color.White,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(14.dp),
                color = tokens.scenicSoft,
                border = BorderStroke(1.dp, tokens.scenicAccent.copy(alpha = 0.3f)),
                modifier = Modifier
                  .weight(1f)
                  .windBounceClickable { onCheckInNow(stop) },
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.scenicAccent, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("到达打卡", style = MaterialTheme.typography.labelLarge, color = tokens.scenicAccent)
                }
              }
            }
          }
      }
    }
  }
}

@Composable
private fun TripDetailTopBar(
  trip: Trip,
  onBack: () -> Unit,
  onOpenHotels: () -> Unit,
  onOpenPacking: () -> Unit,
  onOpenShare: () -> Unit,
  onOpenThemePicker: () -> Unit,
  onEditTrip: () -> Unit,
  onToggleCompleted: () -> Unit,
  onOpenReflection: () -> Unit,
) {
  val tokens = WindColors
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = Color.Transparent,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 6.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = tokens.textPrimary)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = trip.title,
          style = MaterialTheme.typography.titleLarge,
          color = tokens.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = buildString {
            if (trip.destination.isNotEmpty()) append("${trip.destination} · ")
            append(DateUtils.formatDateRange(trip.startDateIso, trip.totalDays))
          },
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(onClick = onOpenThemePicker) {
        Icon(Icons.Rounded.Palette, contentDescription = "动态主题", tint = tokens.primary)
      }

      Box {
        IconButton(onClick = { menuExpanded = true }) {
          Icon(Icons.Rounded.MoreVert, contentDescription = "更多", tint = tokens.textSecondary)
        }
        DropdownMenu(
          expanded = menuExpanded,
          onDismissRequest = { menuExpanded = false },
          containerColor = tokens.surfaceSolid,
        ) {
          DropdownMenuItem(
            text = { Text(if (trip.isCompleted) "恢复为进行中" else "标记旅程已完成") },
            leadingIcon = {
              Icon(
                if (trip.isCompleted) Icons.Rounded.Replay else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = tokens.primary,
              )
            },
            onClick = {
              menuExpanded = false
              onToggleCompleted()
            },
          )
          DropdownMenuItem(
            text = { Text("编辑旅途感悟与相册墙") },
            leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent) },
            onClick = {
              menuExpanded = false
              onOpenReflection()
            },
          )
          DropdownMenuItem(
            text = { Text("导出 / 分享给朋友") },
            leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
            onClick = {
              menuExpanded = false
              onOpenShare()
            },
          )
          DropdownMenuItem(
            text = { Text("酒店入住卡包") },
            leadingIcon = { Icon(Icons.Rounded.Hotel, contentDescription = null) },
            onClick = {
              menuExpanded = false
              onOpenHotels()
            },
          )
          DropdownMenuItem(
            text = { Text("行前打包清单") },
            leadingIcon = { Icon(Icons.Rounded.Luggage, contentDescription = null) },
            onClick = {
              menuExpanded = false
              onOpenPacking()
            },
          )
          DropdownMenuItem(
            text = { Text("编辑行程信息") },
            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
            onClick = {
              menuExpanded = false
              onEditTrip()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DetailToolsStrip(
  trip: Trip,
  preferredMapApp: PreferredMapApp,
  onOpenHotels: () -> Unit,
  onOpenPacking: () -> Unit,
  onOpenShare: () -> Unit,
  onCompleteOrReflect: () -> Unit,
) {
  val tokens = WindColors
  Surface(
    color = Color.Transparent,
    modifier = Modifier.fillMaxWidth(),
  ) {
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 5.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        ToolChip(
          icon = Icons.Rounded.Hotel,
          label = "住宿卡 (${trip.hotelCount})",
          accent = tokens.hotelAccent,
          container = tokens.hotelSoft,
          onClick = onOpenHotels,
        )
      }
      item {
        ToolChip(
          icon = Icons.Rounded.Luggage,
          label = "清单 (${trip.packedCount}/${trip.packingList.size})",
          accent = tokens.transitAccent,
          container = tokens.transitSoft,
          onClick = onOpenPacking,
        )
      }
      item {
        ToolChip(
          icon = Icons.Rounded.Share,
          label = "导出分享",
          accent = tokens.primaryDark,
          container = tokens.primarySoft,
          onClick = onOpenShare,
        )
      }
      item {
        ToolChip(
          icon = if (trip.isCompleted) Icons.Rounded.AutoStories else Icons.Rounded.CheckCircle,
          label = if (trip.isCompleted) "感悟记忆墙" else "标记完成",
          accent = tokens.scenicAccent,
          container = tokens.scenicSoft,
          onClick = onCompleteOrReflect,
        )
      }
      if (preferredMapApp != PreferredMapApp.ASK) {
        item {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.surface,
            border = BorderStroke(1.dp, tokens.border),
          ) {
            Text(
              text = "默认:${preferredMapApp.label}",
              style = MaterialTheme.typography.labelSmall,
              color = tokens.textSecondary,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ToolChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accent: Color,
  container: Color,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = container,
    modifier = Modifier.windBounceClickable { onClick() },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
      Text(label, style = MaterialTheme.typography.labelMedium, color = accent)
    }
  }
}

@Composable
private fun CompletedReflectionBanner(
  trip: Trip,
  onClick: () -> Unit,
  onPreviewPhoto: (String) -> Unit,
) {
  val tokens = WindColors
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.42f)),
    modifier = Modifier
      .fillMaxWidth()
      .windBounceClickable(pressedScale = 0.985f) { onClick() },
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(18.dp))
            Text("已完成旅程 · 感悟与记忆墙", style = MaterialTheme.typography.titleSmall, color = tokens.hotelAccent)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(trip.rating.coerceIn(1, 5)) {
              Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF5A623), modifier = Modifier.size(15.dp))
            }
          }
        }
        if (trip.photoPaths.isNotEmpty()) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(trip.photoPaths, key = { it }) { file ->
              PhotoMemoryThumbnail(
                fileName = file,
                cornerRadius = 13.dp,
                reqWidth = 280,
                onClick = { onPreviewPhoto(file) },
                modifier = Modifier.size(72.dp),
              )
            }
          }
        }
        if (trip.reflectionTitle.isNotBlank()) {
          Text("「${trip.reflectionTitle}」", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
        }
        if (trip.highlights.isNotBlank()) {
          Text("难忘瞬间：${trip.highlights}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
        Text(
          text = trip.reflection.ifBlank { "轻点这里记录你的旅游心得、感悟与照片 →" },
          style = MaterialTheme.typography.bodySmall,
          color = if (trip.reflection.isBlank()) tokens.textMuted else tokens.textPrimary,
        )
      }
  }
}

@Composable
private fun DaySelectorStrip(
  trip: Trip,
  selectedDayIndex: Int,
  listState: androidx.compose.foundation.lazy.LazyListState,
  onSelectDay: (Int) -> Unit,
  onAddDay: () -> Unit,
) {
  val tokens = WindColors
  Surface(
    color = Color.Transparent,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        itemsIndexed(trip.days, key = { _, day -> day.id }) { index, _ ->
          val selected = index == selectedDayIndex
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (selected) tokens.primary else tokens.surfaceSolid,
            border = if (selected) null else BorderStroke(1.dp, tokens.border),
            modifier = Modifier.windBounceClickable { onSelectDay(index) },
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "Day ${index + 1}",
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                  if (tokens.isDark) Color(0xFF071B33) else Color.White
                } else {
                  tokens.textPrimary
                },
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = DateUtils.formatDayChipDate(trip.startDateIso, index),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                  if (tokens.isDark) Color(0xCC071B33) else Color.White.copy(alpha = 0.88f)
                } else {
                  tokens.textSecondary
                },
              )
            }
          }
        }

        item(key = "add_day_button") {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = tokens.primarySoft,
            border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.35f)),
            modifier = Modifier.windBounceClickable { onAddDay() },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(16.dp))
              Text("加一天", style = MaterialTheme.typography.labelMedium, color = tokens.primaryDark)
            }
          }
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(tokens.border.copy(alpha = 0.7f)),
      )
    }
  }
}

@Composable
private fun DayHeaderBanner(
  dayIndex: Int,
  dateText: String,
  day: TripDay,
  canDeleteDay: Boolean,
  onEditTheme: () -> Unit,
  onSortByTime: () -> Unit,
  onDeleteDay: () -> Unit,
) {
  val tokens = WindColors
  val totalBudget = remember(day.stops) {
    day.stops.mapNotNull { it.budget.toDoubleOrNull() }.sum()
  }
  val hotelCount = day.stops.count { it.category == StopCategory.HOTEL }
  val visitedCount = day.stops.count { it.isVisited }
  val progress = if (day.stops.isEmpty()) 0f else visitedCount.toFloat() / day.stops.size

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, glassBorderBrush()),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (day.stops.isNotEmpty()) {
          CircularProgressBadge(
            progress = progress,
            centerText = "$visitedCount/${day.stops.size}",
            accentColor = tokens.primary,
            trackColor = tokens.primarySoft,
            size = 42.dp,
          )
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .clickable { onEditTheme() },
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text("Day ${dayIndex + 1} · $dateText", style = MaterialTheme.typography.titleSmall, color = tokens.primaryDark)
          Text(
            text = day.title.ifEmpty { "轻点添加今日主题 · 左右滑切天" },
            style = MaterialTheme.typography.bodySmall,
            color = if (day.title.isEmpty()) tokens.textMuted else tokens.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = buildString {
              append("${day.stops.size} 站")
              if (hotelCount > 0) append(" · $hotelCount 住宿")
              if (totalBudget > 0) append(" · 约 ¥${totalBudget.toInt()}")
            },
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textSecondary,
          )
        }

        // 一键按时间自动排序按钮
        if (day.stops.size >= 2) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = tokens.primarySoft,
            modifier = Modifier.windBounceClickable { onSortByTime() },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(Icons.Rounded.SwapVert, contentDescription = "按时间排序", tint = tokens.primaryDark, modifier = Modifier.size(14.dp))
              Text("按时排序", style = MaterialTheme.typography.labelSmall, color = tokens.primaryDark)
            }
          }
        }

        if (canDeleteDay) {
          IconButton(onClick = onDeleteDay, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除这一天", tint = tokens.textMuted, modifier = Modifier.size(18.dp))
          }
        }
      }
  }
}

@Composable
private fun TransportConnectorRow(
  mode: TransportMode,
  duration: String,
  isFirstStop: Boolean,
  onClick: () -> Unit,
) {
  val tokens = WindColors
  val dashColor = tokens.primary.copy(alpha = 0.48f)
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 图形化虚线路径连接线
    Box(
      modifier = Modifier
        .width(28.dp)
        .height(34.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (!isFirstStop) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          drawLine(
            color = dashColor,
            start = Offset(cx, 0f),
            end = Offset(cx, size.height),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f),
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(999.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.30f)),
      modifier = Modifier.windBounceClickable { onClick() },
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(mode.icon(), contentDescription = null, tint = tokens.primary, modifier = Modifier.size(14.dp))
        Text(
          text = buildString {
            append(mode.label)
            if (duration.isNotEmpty()) append(" · $duration")
          },
          style = MaterialTheme.typography.labelSmall,
          color = tokens.primaryDark,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimelineStopCard(
  stop: TripStop,
  canMoveUp: Boolean,
  canMoveDown: Boolean,
  canMoveAcrossDays: Boolean,
  preferredMapApp: PreferredMapApp,
  onNavigate: () -> Unit,
  onLongPressNavigate: () -> Unit,
  onToggleVisited: () -> Unit,
  onEdit: () -> Unit,
  onMoveToDay: () -> Unit,
  onDelete: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val tokens = WindColors
  val visual = stop.category.visual()
  val contentAlpha = if (stop.isVisited) 0.62f else 1f
  val hasHotelCardInfo = stop.category == StopCategory.HOTEL && (
    stop.checkInDate.isNotEmpty() || stop.checkOutDate.isNotEmpty() ||
      stop.roomType.isNotEmpty() || stop.bookingRef.isNotEmpty() || stop.hotelPhone.isNotEmpty()
    )
  val navBtnText = when (preferredMapApp) {
    PreferredMapApp.AMAP -> "高德导航"
    PreferredMapApp.BAIDU -> "百度导航"
    PreferredMapApp.ASK -> "去导航"
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
  ) {
    // 图形化双层光晕时间轴节点
    Box(
      modifier = Modifier
        .width(28.dp)
        .padding(top = 15.dp),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(18.dp)
          .background(visual.accent.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .size(10.dp)
            .background(visual.accent, CircleShape),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = tokens.surface,
      border = if (stop.category == StopCategory.HOTEL) {
        BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.45f))
      } else {
        BorderStroke(1.dp, glassBorderBrush())
      },
      modifier = Modifier
        .weight(1f)
        .padding(vertical = 3.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stop.time,
              style = MaterialTheme.typography.labelLarge,
              color = tokens.primaryDark,
              fontWeight = FontWeight.SemiBold,
            )
            Surface(shape = RoundedCornerShape(8.dp), color = visual.container) {
              Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(visual.icon, contentDescription = null, tint = visual.accent, modifier = Modifier.size(13.dp))
                Text(stop.category.label, style = MaterialTheme.typography.labelSmall, color = visual.accent)
              }
            }
            if (stop.hasCoordinates) {
              Surface(shape = RoundedCornerShape(8.dp), color = tokens.amapSoft) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = tokens.amapAccent, modifier = Modifier.size(11.dp))
                  Text("精准", style = MaterialTheme.typography.labelSmall, color = tokens.amapAccent)
                }
              }
            }
            if (stop.budget.isNotEmpty()) {
              Surface(shape = RoundedCornerShape(8.dp), color = tokens.surfaceSoft) {
                Text(
                  text = "¥${stop.budget}",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textSecondary,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
              }
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onToggleVisited, modifier = Modifier.size(28.dp)) {
              Icon(
                imageVector = if (stop.isVisited) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (stop.isVisited) "已打卡" else "标记打卡",
                tint = if (stop.isVisited) tokens.primary else tokens.textMuted,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .alpha(contentAlpha)
              .combinedClickable(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onNavigate()
                },
                onLongClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onLongPressNavigate()
                },
              ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stop.name,
              style = MaterialTheme.typography.titleMedium,
              color = tokens.textPrimary,
              textDecoration = if (stop.isVisited) TextDecoration.LineThrough else TextDecoration.None,
            )
            if (stop.address.isNotEmpty()) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Rounded.Place, contentDescription = null, tint = tokens.textMuted, modifier = Modifier.size(14.dp))
                Text(
                  text = stop.address,
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            if (stop.note.isNotEmpty()) {
              Text(
                text = stop.note,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          if (hasHotelCardInfo) {
            Surface(
              shape = RoundedCornerShape(13.dp),
              color = tokens.hotelSoft,
              border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.25f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (stop.checkInDate.isNotEmpty() || stop.checkOutDate.isNotEmpty() || stop.roomType.isNotEmpty()) {
                  val infoLine = listOfNotNull(
                    if (stop.checkInDate.isNotEmpty() || stop.checkOutDate.isNotEmpty()) {
                      "住离 ${stop.checkInDate.ifEmpty { "-" }} ~ ${stop.checkOutDate.ifEmpty { "-" }}"
                    } else null,
                    stop.roomType.takeIf { it.isNotEmpty() },
                  ).joinToString(" · ")
                  Text(infoLine, style = MaterialTheme.typography.labelSmall, color = tokens.hotelAccent)
                }
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  if (stop.bookingRef.isNotEmpty()) {
                    Surface(
                      onClick = { MapNavigationHelper.copyAddress(context, stop.bookingRef) },
                      shape = RoundedCornerShape(8.dp),
                      color = tokens.surfaceSolid,
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Text("单号 ${stop.bookingRef}", style = MaterialTheme.typography.labelSmall, color = tokens.textPrimary)
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(12.dp))
                      }
                    }
                  }
                  if (stop.hotelPhone.isNotEmpty()) {
                    Surface(
                      onClick = { MapNavigationHelper.dialPhone(context, stop.hotelPhone) },
                      shape = RoundedCornerShape(8.dp),
                      color = tokens.surfaceSolid,
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                      ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(12.dp))
                        Text("致电", style = MaterialTheme.typography.labelSmall, color = tokens.hotelAccent)
                      }
                    }
                  }
                }
              }
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = tokens.primarySoft,
              modifier = Modifier.combinedClickable(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onNavigate()
                },
                onLongClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onLongPressNavigate()
                },
              ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(Icons.Rounded.Navigation, contentDescription = null, tint = tokens.primaryDark, modifier = Modifier.size(15.dp))
                Text(navBtnText, style = MaterialTheme.typography.labelMedium, color = tokens.primaryDark, fontWeight = FontWeight.SemiBold)
              }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (canMoveAcrossDays) {
              IconButton(onClick = onMoveToDay, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Rounded.DriveFileMove, contentDescription = "移至其他天", tint = tokens.primary, modifier = Modifier.size(17.dp))
              }
            }
            if (canMoveUp) {
              IconButton(onClick = onMoveUp, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "上移", tint = tokens.textMuted, modifier = Modifier.size(16.dp))
              }
            }
            if (canMoveDown) {
              IconButton(onClick = onMoveDown, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.ArrowDownward, contentDescription = "下移", tint = tokens.textMuted, modifier = Modifier.size(16.dp))
              }
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
              Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除", tint = tokens.textMuted, modifier = Modifier.size(16.dp))
            }
          }
        }
    }
  }
}

@Composable
private fun EmptyDayCard(onAddClick: () -> Unit) {
  val tokens = WindColors
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp)
      .windBounceClickable { onAddClick() },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 34.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(Icons.Rounded.Place, contentDescription = null, tint = tokens.primary.copy(alpha = 0.7f), modifier = Modifier.size(32.dp))
      Text("这一天还是空白的", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
      Text(
        "点击添加景点、酒店或美食，也可以直接左右滑动查看其他天的行程。",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
      )
    }
  }
}
