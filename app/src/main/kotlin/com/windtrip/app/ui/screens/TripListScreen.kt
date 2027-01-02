package com.windtrip.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripTimePhase
import com.windtrip.app.ui.components.AiImportSheet
import com.windtrip.app.ui.components.CircularProgressBadge
import com.windtrip.app.ui.components.PhotoLightboxDialog
import com.windtrip.app.ui.components.PhotoMemoryThumbnail
import com.windtrip.app.ui.components.TripEditorSheet
import com.windtrip.app.ui.components.TripReflectionSheet
import com.windtrip.app.ui.components.glassBorderBrush
import com.windtrip.app.ui.components.themedCoverPairFor
import com.windtrip.app.ui.components.themedGlassCoverBrushFor
import com.windtrip.app.ui.components.windBounceClickable
import com.windtrip.app.ui.theme.AppThemeMode
import com.windtrip.app.ui.theme.WindColors
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun TripListScreen(
  trips: List<Trip>,
  currentTheme: AppThemeMode,
  onOpenTrip: (String) -> Unit,
  onOpenThemePicker: () -> Unit,
  onCreateTrip: (title: String, destination: String, startDateIso: String, dayCount: Int, note: String, coverStyle: Int) -> Unit,
  onImportTrip: (Trip) -> Unit,
  onUpdateTrip: (tripId: String, title: String, destination: String, startDateIso: String, note: String, coverStyle: Int) -> Unit,
  onDeleteTrip: (String) -> Unit,
  onSetTripCompleted: (tripId: String, completed: Boolean) -> Unit,
  onUpdateReflection: (
    tripId: String,
    reflectionTitle: String,
    reflection: String,
    highlights: String,
    rating: Int,
    photoPaths: List<String>,
  ) -> Unit,
) {
  val tokens = WindColors
  val scope = rememberCoroutineScope()
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })

  var showCreateSheet by remember { mutableStateOf(false) }
  var showImportSheet by remember { mutableStateOf(false) }
  var editingTrip by remember { mutableStateOf<Trip?>(null) }
  var deletingTrip by remember { mutableStateOf<Trip?>(null) }
  var reflectingTrip by remember { mutableStateOf<Trip?>(null) }
  var lightboxPhoto by remember { mutableStateOf<String?>(null) }

  val activeTrips = remember(trips) { trips.filterNot { it.isCompleted } }
  val completedTrips = remember(trips) { trips.filter { it.isCompleted } }

  Scaffold(
    containerColor = Color.Transparent,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = { showCreateSheet = true },
        containerColor = tokens.primary,
        contentColor = if (tokens.isDark) Color(0xFF071B33) else Color.White,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.navigationBarsPadding(),
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("新建行程", fontWeight = FontWeight.SemiBold) },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // 固定顶栏 + 快捷双卡 + 跟手滑动分段条
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        WindHomeHeader(
          currentTheme = currentTheme,
          onOpenThemePicker = onOpenThemePicker,
          onOpenImport = { showImportSheet = true },
        )

        QuickFeatureRow(
          currentTheme = currentTheme,
          onOpenImport = { showImportSheet = true },
          onOpenThemePicker = onOpenThemePicker,
        )

        SlidingHistorySegmentedBar(
          pagerPositionProvider = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
          selectedPage = pagerState.currentPage,
          activeCount = activeTrips.size,
          completedCount = completedTrips.size,
          onSelectTab = { target ->
            scope.launch { pagerState.animateScrollToPage(target) }
          },
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // 左右滑动丝滑切换「计划与进行中 ⇄ 历史足迹」
      HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
      ) { page ->
        val pageTrips = if (page == 0) activeTrips else completedTrips
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 104.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (pageTrips.isEmpty()) {
            item(key = "empty_page_$page") {
              if (page == 0) {
                EmptyTripsCard(
                  onCreateClick = { showCreateSheet = true },
                  onImportClick = { showImportSheet = true },
                )
              } else {
                EmptyHistoryCard()
              }
            }
          } else {
            items(pageTrips, key = { it.id }) { trip ->
              TripSummaryCard(
                trip = trip,
                onClick = { onOpenTrip(trip.id) },
                onEdit = { editingTrip = trip },
                onDelete = { deletingTrip = trip },
                onToggleCompleted = {
                  val nextCompleted = !trip.isCompleted
                  onSetTripCompleted(trip.id, nextCompleted)
                  if (nextCompleted) {
                    scope.launch { pagerState.animateScrollToPage(1) }
                    reflectingTrip = trip.copy(isCompleted = true)
                  }
                },
                onOpenReflection = { reflectingTrip = trip },
                onPreviewPhoto = { lightboxPhoto = it },
              )
            }
          }
        }
      }
    }
  }

  if (showCreateSheet) {
    TripEditorSheet(
      existingTrip = null,
      onDismiss = { showCreateSheet = false },
      onSave = { title, destination, startDateIso, dayCount, note, coverStyle ->
        showCreateSheet = false
        onCreateTrip(title, destination, startDateIso, dayCount, note, coverStyle)
      },
    )
  }

  if (showImportSheet) {
    AiImportSheet(
      onImportTrip = { imported ->
        scope.launch { pagerState.animateScrollToPage(0) }
        onImportTrip(imported)
      },
      onDismiss = { showImportSheet = false },
    )
  }

  editingTrip?.let { trip ->
    TripEditorSheet(
      existingTrip = trip,
      onDismiss = { editingTrip = null },
      onSave = { title, destination, startDateIso, _, note, coverStyle ->
        editingTrip = null
        onUpdateTrip(trip.id, title, destination, startDateIso, note, coverStyle)
      },
    )
  }

  reflectingTrip?.let { trip ->
    TripReflectionSheet(
      trip = trip,
      onDismiss = { reflectingTrip = null },
      onSave = { reflectionTitle, reflection, highlights, rating, photoPaths ->
        onUpdateReflection(trip.id, reflectionTitle, reflection, highlights, rating, photoPaths)
      },
    )
  }

  lightboxPhoto?.let { file ->
    PhotoLightboxDialog(fileName = file, onDismiss = { lightboxPhoto = null })
  }

  deletingTrip?.let { trip ->
    AlertDialog(
      onDismissRequest = { deletingTrip = null },
      containerColor = tokens.surfaceSolid,
      shape = RoundedCornerShape(24.dp),
      title = { Text("删除行程？", color = tokens.textPrimary) },
      text = {
        Text(
          "确定删除「${trip.title}」吗？行程内的所有景点、酒店、清单与感悟都会一并移除。",
          color = tokens.textSecondary,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            deletingTrip = null
            onDeleteTrip(trip.id)
          },
        ) { Text("删除", color = tokens.danger, fontWeight = FontWeight.SemiBold) }
      },
      dismissButton = {
        TextButton(onClick = { deletingTrip = null }) { Text("保留", color = tokens.textSecondary) }
      },
    )
  }
}

@Composable
private fun WindHomeHeader(
  currentTheme: AppThemeMode,
  onOpenThemePicker: () -> Unit,
  onOpenImport: () -> Unit,
) {
  val tokens = WindColors
  val (badgeStart, badgeEnd) = themedCoverPairFor(0)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(top = 12.dp, bottom = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(15.dp))
          .background(Brush.linearGradient(listOf(badgeStart, badgeEnd))),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Send,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier
            .size(22.dp)
            .rotate(-28f),
        )
      }
      Column {
        Text(
          text = "去有风的地方",
          style = MaterialTheme.typography.headlineMedium,
          color = tokens.textPrimary,
        )
        Text(
          text = "${currentTheme.title} · 左右滑动可切换历史足迹",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Surface(
        shape = RoundedCornerShape(13.dp),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier
          .size(40.dp)
          .windBounceClickable { onOpenImport() },
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI 攻略导入", tint = tokens.primary, modifier = Modifier.size(20.dp))
        }
      }
      Surface(
        shape = RoundedCornerShape(13.dp),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier
          .size(40.dp)
          .windBounceClickable { onOpenThemePicker() },
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Palette, contentDescription = "切换动态主题", tint = tokens.primary, modifier = Modifier.size(20.dp))
        }
      }
    }
  }
}

@Composable
private fun QuickFeatureRow(
  currentTheme: AppThemeMode,
  onOpenImport: () -> Unit,
  onOpenThemePicker: () -> Unit,
) {
  val tokens = WindColors
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, glassBorderBrush()),
      modifier = Modifier
        .weight(1f)
        .windBounceClickable { onOpenImport() },
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(11.dp),
          color = tokens.primarySoft,
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.primary, modifier = Modifier.size(18.dp))
          }
        }
        Column {
          Text("AI 攻略导入", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
          Text("粘贴文本一键拆日程", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(18.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, glassBorderBrush()),
      modifier = Modifier
        .weight(1f)
        .windBounceClickable { onOpenThemePicker() },
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
              Brush.linearGradient(
                listOf(Color(currentTheme.previewStart), Color(currentTheme.previewEnd)),
              ),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = if (currentTheme.isDark) Color(0xFFBEE3FF) else Color(currentTheme.accentHex),
            modifier = Modifier.size(18.dp),
          )
        }
        Column {
          Text("主题与导航", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
          Text(currentTheme.title, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
        }
      }
    }
  }
}

/**
 * 跟手实时滑动的磨砂玻璃分段指示条（延迟到 Layout 阶段读取偏移，滑动期间零重组）
 */
@Composable
private fun SlidingHistorySegmentedBar(
  pagerPositionProvider: () -> Float,
  selectedPage: Int,
  activeCount: Int,
  completedCount: Int,
  onSelectTab: (Int) -> Unit,
) {
  val tokens = WindColors

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, glassBorderBrush()),
    modifier = Modifier
      .fillMaxWidth()
      .height(44.dp),
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp),
    ) {
      val halfWidth = maxWidth / 2f

      // 丝滑跟随手势移动的底层胶囊高亮（仅在 Layout 阶段读取，零重组）
      Box(
        modifier = Modifier
          .offset {
            val pos = pagerPositionProvider().coerceIn(0f, 1f)
            IntOffset((halfWidth.toPx() * pos).roundToInt(), 0)
          }
          .width(halfWidth)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(tokens.primary),
      )

      Row(modifier = Modifier.fillMaxSize()) {
        SegmentLabel(
          selected = selectedPage == 0,
          icon = Icons.Rounded.FlightTakeoff,
          label = "计划与进行中 ($activeCount)",
          onClick = { onSelectTab(0) },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        )
        SegmentLabel(
          selected = selectedPage == 1,
          icon = Icons.Rounded.AutoStories,
          label = "历史足迹 ($completedCount)",
          onClick = { onSelectTab(1) },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun SegmentLabel(
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = WindColors
  val contentColor = if (selected) {
    if (tokens.isDark) Color(0xFF071B33) else Color.White
  } else {
    tokens.textSecondary
  }
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .windBounceClickable(pressedScale = 0.98f) { onClick() },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun TripSummaryCard(
  trip: Trip,
  onClick: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onToggleCompleted: () -> Unit,
  onOpenReflection: () -> Unit,
  onPreviewPhoto: (String) -> Unit,
) {
  val tokens = WindColors
  var menuExpanded by remember { mutableStateOf(false) }
  val (_, coverEnd) = themedCoverPairFor(trip.coverStyle)
  val progress = if (trip.totalStops > 0) trip.visitedStops.toFloat() / trip.totalStops else 0f
  val status = remember(trip.startDateIso, trip.totalDays) {
    DateUtils.computeTripStatus(trip.startDateIso, trip.totalDays)
  }

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = tokens.surface,
    border = BorderStroke(1.2.dp, glassBorderBrush()),
    modifier = Modifier
      .fillMaxWidth()
      .windBounceClickable(pressedScale = 0.98f) { onClick() },
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 纯净半透明彩色玻璃顶条：无卡片内动画，透出底层动态星空流星 / 樱花瓣 / 流云
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(themedGlassCoverBrushFor(trip.coverStyle))
          .padding(horizontal = 18.dp, vertical = 16.dp),
      ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (trip.destination.isNotEmpty()) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.24f),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(Icons.Rounded.Place, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                      Text(trip.destination, style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                  }
                }

                // 倒计时 / 旅途中 / 已完成 状态徽章
                val statusPillBg = when {
                  trip.isCompleted -> Color(0xCC13293F)
                  status.phase == TripTimePhase.ONGOING -> Color(0xCC187A5B)
                  status.phase == TripTimePhase.ENDED -> Color(0xCC5E4026)
                  else -> Color.White.copy(alpha = 0.22f)
                }
                val statusIcon = when {
                  trip.isCompleted -> Icons.Rounded.CheckCircle
                  status.phase == TripTimePhase.ONGOING -> Icons.Rounded.AutoAwesome
                  status.phase == TripTimePhase.ENDED -> Icons.Rounded.NightsStay
                  else -> Icons.Rounded.Schedule
                }
                Surface(shape = RoundedCornerShape(999.dp), color = statusPillBg) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(
                      imageVector = statusIcon,
                      contentDescription = null,
                      tint = if (trip.isCompleted) Color(0xFF7BE8BE) else Color.White,
                      modifier = Modifier.size(12.dp),
                    )
                    Text(
                      text = if (trip.isCompleted) "已完成足迹" else status.badgeText,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                    )
                  }
                }
              }

              Text(
                text = trip.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
                Text(
                  text = DateUtils.formatDateRange(trip.startDateIso, trip.totalDays),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.92f),
                )
              }
            }

            Box {
              IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "更多操作", tint = Color.White)
              }
              DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = tokens.surfaceSolid,
              ) {
                DropdownMenuItem(
                  text = { Text(if (trip.isCompleted) "恢复为进行中" else "标记为已完成（归入足迹）") },
                  leadingIcon = {
                    Icon(
                      imageVector = if (trip.isCompleted) Icons.Rounded.Replay else Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = tokens.primary,
                    )
                  },
                  onClick = {
                    menuExpanded = false
                    onToggleCompleted()
                  },
                )
                if (trip.isCompleted) {
                  DropdownMenuItem(
                    text = { Text("编辑感悟与相册墙") },
                    leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent) },
                    onClick = {
                      menuExpanded = false
                      onOpenReflection()
                    },
                  )
                }
                DropdownMenuItem(
                  text = { Text("编辑行程信息") },
                  leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                  onClick = {
                    menuExpanded = false
                    onEdit()
                  },
                )
                DropdownMenuItem(
                  text = { Text("删除行程", color = tokens.danger) },
                  leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = tokens.danger) },
                  onClick = {
                    menuExpanded = false
                    onDelete()
                  },
                )
              }
            }
          }
      }

      // 细微玻璃高光分隔线
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(0.8.dp)
          .background(Color.White.copy(alpha = if (tokens.isDark) 0.14f else 0.45f)),
      )

      // 卡片下半部分（纯净半透明玻璃底，直接透视背景动效）
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
          // 行程日期已过但尚未归档：温柔提醒归档写感悟
          if (!trip.isCompleted && status.phase == TripTimePhase.ENDED) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = tokens.hotelSoft,
              border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.35f)),
              modifier = Modifier
                .fillMaxWidth()
                .windBounceClickable { onToggleCompleted() },
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(16.dp))
                  Text(
                    text = "这趟旅程已结束，要归档并记录感悟吗？",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textPrimary,
                  )
                }
                Text("去归档 →", style = MaterialTheme.typography.labelMedium, color = tokens.hotelAccent, fontWeight = FontWeight.SemiBold)
              }
            }
          }

          // 已完成旅程：展示相册记忆墙 + 旅游心得感悟
          if (trip.isCompleted) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = tokens.hotelSoft,
              border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.28f)),
              modifier = Modifier
                .fillMaxWidth()
                .windBounceClickable { onOpenReflection() },
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(15.dp))
                    Text("旅途心得与记忆墙", style = MaterialTheme.typography.labelLarge, color = tokens.hotelAccent)
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(trip.rating.coerceIn(1, 5)) {
                      Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF5A623), modifier = Modifier.size(14.dp))
                    }
                  }
                }

                if (trip.photoPaths.isNotEmpty()) {
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(trip.photoPaths, key = { it }) { file ->
                      PhotoMemoryThumbnail(
                        fileName = file,
                        cornerRadius = 12.dp,
                        reqWidth = 240,
                        onClick = { onPreviewPhoto(file) },
                        modifier = Modifier.size(64.dp),
                      )
                    }
                  }
                }

                if (trip.reflectionTitle.isNotBlank()) {
                  Text(
                    text = "「${trip.reflectionTitle}」",
                    style = MaterialTheme.typography.titleSmall,
                    color = tokens.textPrimary,
                  )
                }
                Text(
                  text = trip.reflection.ifBlank {
                    trip.highlights.ifBlank { "轻点这里写下心情感悟，并挑几张旅途照片贴在这里……" }
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = if (trip.reflection.isBlank() && trip.highlights.isBlank()) tokens.textMuted else tokens.textSecondary,
                  maxLines = 3,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          } else if (trip.note.isNotEmpty()) {
            Text(
              text = trip.note,
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }

          // 底部信息条 + 图形化环形打卡进度
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                StatPill(Icons.Rounded.Landscape, "${trip.scenicCount} 景点", tokens.scenicAccent, tokens.scenicSoft)
                StatPill(Icons.Rounded.Hotel, "${trip.hotelCount} 酒店", tokens.hotelAccent, tokens.hotelSoft)
                if (trip.packingList.isNotEmpty()) {
                  StatPill(Icons.Rounded.Luggage, "${trip.packedCount}/${trip.packingList.size}", tokens.transitAccent, tokens.transitSoft)
                }
              }
            }

            if (trip.totalStops > 0) {
              CircularProgressBadge(
                progress = progress,
                centerText = "${trip.visitedStops}/${trip.totalStops}",
                accentColor = if (tokens.isDark) tokens.primary else coverEnd,
                trackColor = tokens.surfaceSoft,
                size = 44.dp,
              )
            }
          }
      }
    }
  }
}

@Composable
private fun StatPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  color: Color,
  bg: Color,
) {
  Surface(shape = RoundedCornerShape(10.dp), color = bg) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
      Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
    }
  }
}

@Composable
private fun EmptyTripsCard(
  onCreateClick: () -> Unit,
  onImportClick: () -> Unit,
) {
  val tokens = WindColors
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 12.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 34.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = tokens.primarySoft,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            tint = tokens.primary,
            modifier = Modifier
              .size(28.dp)
              .rotate(-28f),
          )
        }
      }
      Text("还没有进行中的旅行", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
      Text(
        "可以手动新建行程，或直接把豆包 / ChatGPT 生成的攻略粘贴进来一键拆成日程。",
        style = MaterialTheme.typography.bodyMedium,
        color = tokens.textSecondary,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onCreateClick) {
          Text("新建行程", color = tokens.primary, fontWeight = FontWeight.SemiBold)
        }
        TextButton(onClick = onImportClick) {
          Text("AI 攻略导入", color = tokens.primaryDark, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun EmptyHistoryCard() {
  val tokens = WindColors
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 12.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 34.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = tokens.hotelSoft,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(28.dp))
        }
      }
      Text("历史足迹还是空的", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
      Text(
        "一趟旅程结束后，点行程卡片右上角「⋮ → 标记为已完成」，就能珍藏在这里，贴上旅途照片并写下感悟。",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
      )
    }
  }
}
