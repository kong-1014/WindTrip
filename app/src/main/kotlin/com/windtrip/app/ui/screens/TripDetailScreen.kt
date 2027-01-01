package com.windtrip.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Call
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.PackingCategory
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripDay
import com.windtrip.app.model.TripStop
import com.windtrip.app.navigation.MapNavigationHelper
import com.windtrip.app.ui.components.FrostedCardSheenEffect
import com.windtrip.app.ui.components.HotelsOverviewSheet
import com.windtrip.app.ui.components.MapNavigationSheet
import com.windtrip.app.ui.components.PackingChecklistSheet
import com.windtrip.app.ui.components.StopEditorSheet
import com.windtrip.app.ui.components.TransportQuickEditDialog
import com.windtrip.app.ui.components.TripEditorSheet
import com.windtrip.app.ui.components.TripReflectionSheet
import com.windtrip.app.ui.components.TripShareSheet
import com.windtrip.app.ui.components.icon
import com.windtrip.app.ui.components.visual
import com.windtrip.app.ui.components.windFieldColors
import com.windtrip.app.ui.theme.WindColors

@Composable
fun TripDetailScreen(
  trip: Trip,
  selectedDayIndex: Int,
  amapWebKey: String,
  onBack: () -> Unit,
  onOpenThemePicker: () -> Unit,
  onOpenAmapSettings: () -> Unit,
  onSelectDay: (Int) -> Unit,
  onAddDay: () -> Unit,
  onDeleteDay: (dayId: String) -> Unit,
  onUpdateDayTitle: (dayId: String, title: String) -> Unit,
  onUpdateTripMeta: (title: String, destination: String, startDateIso: String, note: String, coverStyle: Int) -> Unit,
  onSetTripCompleted: (Boolean) -> Unit,
  onUpdateReflection: (reflectionTitle: String, reflection: String, highlights: String, rating: Int) -> Unit,
  onUpsertStop: (dayId: String, stop: TripStop) -> Unit,
  onDeleteStop: (dayId: String, stopId: String) -> Unit,
  onToggleStopVisited: (dayId: String, stopId: String) -> Unit,
  onMoveStop: (dayId: String, stopId: String, moveUp: Boolean) -> Unit,
  onUpdateStopTransport: (dayId: String, stopId: String, mode: TransportMode, duration: String) -> Unit,
  onAddPackingItem: (name: String, category: PackingCategory) -> Unit,
  onTogglePackingItem: (itemId: String) -> Unit,
  onDeletePackingItem: (itemId: String) -> Unit,
  onApplyPackingPreset: (preset: String) -> Unit,
) {
  val tokens = WindColors
  val safeDayIndex = selectedDayIndex.coerceIn(0, (trip.days.lastIndex).coerceAtLeast(0))
  val activeDay: TripDay? = trip.days.getOrNull(safeDayIndex)

  var showAddStopSheet by remember { mutableStateOf(false) }
  var editingStop by remember { mutableStateOf<TripStop?>(null) }
  var navigatingStop by remember { mutableStateOf<TripStop?>(null) }
  var quickTransportStop by remember { mutableStateOf<TripStop?>(null) }
  var deletingStop by remember { mutableStateOf<TripStop?>(null) }
  var showEditTripSheet by remember { mutableStateOf(false) }
  var showHotelsSheet by remember { mutableStateOf(false) }
  var showPackingSheet by remember { mutableStateOf(false) }
  var showShareSheet by remember { mutableStateOf(false) }
  var showReflectionSheet by remember { mutableStateOf(false) }
  var showDayTitleDialog by remember { mutableStateOf(false) }
  var showDeleteDayDialog by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
      // 顶部一体化通透渐变头部：直接延伸到状态栏下方，动态背景自然透出，消除通知栏色差断层
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                Color.Transparent,
                tokens.bgTop.copy(alpha = 0.25f),
                tokens.surface.copy(alpha = 0.58f),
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

        // 快捷工具胶囊条（住宿卡包 / 打包清单 / 分享 / 写心得）
        DetailToolsStrip(
          trip = trip,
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

        // 横向日期切换胶囊条
        DaySelectorStrip(
          trip = trip,
          selectedDayIndex = safeDayIndex,
          onSelectDay = onSelectDay,
          onAddDay = onAddDay,
        )
      }

      if (activeDay != null) {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
          verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          // 已完成旅程：顶部展示可点击编辑的「旅途心得感悟卡」
          if (trip.isCompleted) {
            item(key = "reflection_banner_${trip.id}") {
              CompletedReflectionBanner(
                trip = trip,
                onClick = { showReflectionSheet = true },
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }

          item(key = "day_banner_${activeDay.id}") {
            DayHeaderBanner(
              dayIndex = safeDayIndex,
              dateText = DateUtils.formatDayFullDate(trip.startDateIso, safeDayIndex),
              day = activeDay,
              canDeleteDay = trip.days.size > 1,
              onEditTheme = { showDayTitleDialog = true },
              onDeleteDay = { showDeleteDayDialog = true },
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          if (activeDay.stops.isEmpty()) {
            item(key = "empty_day_${activeDay.id}") {
              EmptyDayCard(onAddClick = { showAddStopSheet = true })
            }
          } else {
            itemsIndexed(
              items = activeDay.stops,
              key = { _, stop -> stop.id },
            ) { index, stop ->
              if (index > 0 || stop.transportDuration.isNotEmpty()) {
                TransportConnectorRow(
                  mode = stop.transportMode,
                  duration = stop.transportDuration,
                  isFirstStop = index == 0,
                  onClick = { quickTransportStop = stop },
                )
              }

              TimelineStopCard(
                stop = stop,
                canMoveUp = index > 0,
                canMoveDown = index < activeDay.stops.lastIndex,
                onNavigate = { navigatingStop = stop },
                onToggleVisited = { onToggleStopVisited(activeDay.id, stop.id) },
                onEdit = { editingStop = stop },
                onDelete = { deletingStop = stop },
                onMoveUp = { onMoveStop(activeDay.id, stop.id, true) },
                onMoveDown = { onMoveStop(activeDay.id, stop.id, false) },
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
  val stopToEdit = editingStop
  if (stopToEdit != null && activeDay != null) {
    StopEditorSheet(
      existingStop = stopToEdit,
      tripDestination = trip.destination,
      amapWebKey = amapWebKey,
      onOpenAmapSettings = onOpenAmapSettings,
      onDismiss = { editingStop = null },
      onSave = { updated ->
        editingStop = null
        onUpsertStop(activeDay.id, updated)
      },
    )
  }

  // 一键跳转高德 / 百度导航
  navigatingStop?.let { stop ->
    MapNavigationSheet(
      stop = stop,
      tripDestination = trip.destination,
      onDismiss = { navigatingStop = null },
    )
  }

  // 快捷调整出行方式
  val transportTarget = quickTransportStop
  if (transportTarget != null && activeDay != null) {
    TransportQuickEditDialog(
      currentMode = transportTarget.transportMode,
      currentDuration = transportTarget.transportDuration,
      onDismiss = { quickTransportStop = null },
      onSave = { mode, duration ->
        quickTransportStop = null
        onUpdateStopTransport(activeDay.id, transportTarget.id, mode, duration)
      },
    )
  }

  // 酒店入住卡包
  if (showHotelsSheet) {
    HotelsOverviewSheet(
      trip = trip,
      onDismiss = { showHotelsSheet = false },
      onNavigateHotel = { hotel -> navigatingStop = hotel },
    )
  }

  // 行前打包清单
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

  // 导出分享
  if (showShareSheet) {
    TripShareSheet(
      trip = trip,
      onDismiss = { showShareSheet = false },
    )
  }

  // 旅游心得感悟编辑
  if (showReflectionSheet) {
    TripReflectionSheet(
      trip = trip,
      onDismiss = { showReflectionSheet = false },
      onSave = onUpdateReflection,
    )
  }

  // 编辑行程元信息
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

  // 编辑今日主题
  if (showDayTitleDialog && activeDay != null) {
    var draftTitle by remember(activeDay.id) { mutableStateOf(activeDay.title) }
    AlertDialog(
      onDismissRequest = { showDayTitleDialog = false },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("Day ${safeDayIndex + 1} 今日主题", color = tokens.textPrimary) },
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

  // 删除地点确认
  val stopToDelete = deletingStop
  if (stopToDelete != null && activeDay != null) {
    AlertDialog(
      onDismissRequest = { deletingStop = null },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("移除该地点？", color = tokens.textPrimary) },
      text = { Text("确定从今天日程中移除「${stopToDelete.name}」吗？", color = tokens.textSecondary) },
      confirmButton = {
        TextButton(
          onClick = {
            deletingStop = null
            onDeleteStop(activeDay.id, stopToDelete.id)
          },
        ) { Text("移除", color = tokens.danger, fontWeight = FontWeight.SemiBold) }
      },
      dismissButton = {
        TextButton(onClick = { deletingStop = null }) { Text("取消", color = tokens.textSecondary) }
      },
    )
  }

  // 删除当前天确认
  if (showDeleteDayDialog && activeDay != null && trip.days.size > 1) {
    AlertDialog(
      onDismissRequest = { showDeleteDayDialog = false },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("删除 Day ${safeDayIndex + 1}？", color = tokens.textPrimary) },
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
            text = { Text("编辑旅途心得感悟") },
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
          label = if (trip.isCompleted) "旅途感悟" else "标记完成",
          accent = tokens.scenicAccent,
          container = tokens.scenicSoft,
          onClick = onCompleteOrReflect,
        )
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
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = container,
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
) {
  val tokens = WindColors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.42f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      FrostedCardSheenEffect(
        themeMode = tokens.mode,
        seed = trip.id.hashCode() + 333,
        modifier = Modifier.matchParentSize(),
      )
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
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
          Text("已完成旅程 · 心得感悟", style = MaterialTheme.typography.titleSmall, color = tokens.hotelAccent)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          repeat(trip.rating.coerceIn(1, 5)) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF5A623), modifier = Modifier.size(15.dp))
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
        text = trip.reflection.ifBlank { "轻点这里记录你的旅游心得、感悟与故事 →" },
        style = MaterialTheme.typography.bodySmall,
        color = if (trip.reflection.isBlank()) tokens.textMuted else tokens.textPrimary,
      )
    }
    }
  }
}

@Composable
private fun DaySelectorStrip(
  trip: Trip,
  selectedDayIndex: Int,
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        itemsIndexed(trip.days, key = { _, day -> day.id }) { index, _ ->
          val selected = index == selectedDayIndex
          Surface(
            onClick = { onSelectDay(index) },
            shape = RoundedCornerShape(16.dp),
            color = if (selected) tokens.primary else tokens.surfaceSolid,
            border = if (selected) null else BorderStroke(1.dp, tokens.border),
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
            onClick = onAddDay,
            shape = RoundedCornerShape(16.dp),
            color = tokens.primarySoft,
            border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.35f)),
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
          .background(tokens.border),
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
  onDeleteDay: () -> Unit,
) {
  val tokens = WindColors
  val totalBudget = remember(day.stops) {
    day.stops.mapNotNull { it.budget.toDoubleOrNull() }.sum()
  }
  val hotelCount = day.stops.count { it.category == StopCategory.HOTEL }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      FrostedCardSheenEffect(
        themeMode = tokens.mode,
        seed = day.id.hashCode() + 77,
        modifier = Modifier.matchParentSize(),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .clickable { onEditTheme() },
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text("Day ${dayIndex + 1} · $dateText", style = MaterialTheme.typography.titleSmall, color = tokens.primaryDark)
        Text(
          text = day.title.ifEmpty { "轻点添加今日主题（如：环海慢游）" },
          style = MaterialTheme.typography.bodySmall,
          color = if (day.title.isEmpty()) tokens.textMuted else tokens.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = buildString {
            append("${day.stops.size} 个行程点")
            if (hotelCount > 0) append(" · $hotelCount 家住宿")
            if (totalBudget > 0) append(" · 预计 ¥${totalBudget.toInt()}")
          },
          style = MaterialTheme.typography.labelSmall,
          color = tokens.textSecondary,
        )
      }

      if (canDeleteDay) {
        IconButton(onClick = onDeleteDay, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除这一天", tint = tokens.textMuted, modifier = Modifier.size(18.dp))
        }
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
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .width(26.dp)
        .height(34.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (!isFirstStop) {
        Box(
          modifier = Modifier
            .width(2.dp)
            .height(34.dp)
            .background(tokens.primary.copy(alpha = 0.35f)),
        )
      }
    }

    Surface(
      onClick = onClick,
      shape = RoundedCornerShape(999.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.30f)),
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

@Composable
private fun TimelineStopCard(
  stop: TripStop,
  canMoveUp: Boolean,
  canMoveDown: Boolean,
  onNavigate: () -> Unit,
  onToggleVisited: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
) {
  val context = LocalContext.current
  val tokens = WindColors
  val visual = stop.category.visual()
  val contentAlpha = if (stop.isVisited) 0.62f else 1f
  val hasHotelCardInfo = stop.category == StopCategory.HOTEL && (
    stop.checkInDate.isNotEmpty() || stop.checkOutDate.isNotEmpty() ||
      stop.roomType.isNotEmpty() || stop.bookingRef.isNotEmpty() || stop.hotelPhone.isNotEmpty()
    )

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
  ) {
    Column(
      modifier = Modifier
        .width(26.dp)
        .padding(top = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier
          .size(11.dp)
          .background(visual.accent, CircleShape),
      )
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = tokens.surface,
      border = BorderStroke(
        width = 1.dp,
        color = if (stop.category == StopCategory.HOTEL) tokens.hotelAccent.copy(alpha = 0.4f) else tokens.border,
      ),
      modifier = Modifier
        .weight(1f)
        .padding(vertical = 3.dp),
    ) {
      Box(modifier = Modifier.fillMaxWidth()) {
        FrostedCardSheenEffect(
          themeMode = tokens.mode,
          seed = stop.id.hashCode(),
          modifier = Modifier.matchParentSize(),
        )
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
        // 顶行：时间 + 分类 + 精准坐标标 + 预算 + 打卡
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

        // 标题、地址与备注（点击直接弹导航）
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .alpha(contentAlpha)
            .clickable { onNavigate() },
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

        // 酒店入住 / 订单备注专属内嵌卡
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

        // 底行：去导航 + 排序 + 编辑 + 删除
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            onClick = onNavigate,
            shape = RoundedCornerShape(12.dp),
            color = tokens.primarySoft,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(Icons.Rounded.Navigation, contentDescription = null, tint = tokens.primaryDark, modifier = Modifier.size(15.dp))
              Text("去导航", style = MaterialTheme.typography.labelMedium, color = tokens.primaryDark, fontWeight = FontWeight.SemiBold)
            }
          }

          Spacer(modifier = Modifier.weight(1f))

          if (canMoveUp) {
            IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Rounded.ArrowUpward, contentDescription = "上移", tint = tokens.textMuted, modifier = Modifier.size(17.dp))
            }
          }
          if (canMoveDown) {
            IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
              Icon(Icons.Rounded.ArrowDownward, contentDescription = "下移", tint = tokens.textMuted, modifier = Modifier.size(17.dp))
            }
          }
          IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = tokens.textSecondary, modifier = Modifier.size(17.dp))
          }
          IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "删除", tint = tokens.textMuted, modifier = Modifier.size(17.dp))
          }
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
    onClick = onAddClick,
    shape = RoundedCornerShape(20.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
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
        "点击添加景点、酒店或美食，支持高德搜索补全坐标并一键导航。",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
      )
    }
  }
}
