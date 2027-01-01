package com.windtrip.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.Trip
import com.windtrip.app.ui.components.AiImportSheet
import com.windtrip.app.ui.components.FrostedCardSheenEffect
import com.windtrip.app.ui.components.TripCardCoverEffect
import com.windtrip.app.ui.components.TripEditorSheet
import com.windtrip.app.ui.components.TripReflectionSheet
import com.windtrip.app.ui.components.themedCoverBrushFor
import com.windtrip.app.ui.components.themedCoverPairFor
import com.windtrip.app.ui.theme.AppThemeMode
import com.windtrip.app.ui.theme.WindColors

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
  onUpdateReflection: (tripId: String, reflectionTitle: String, reflection: String, highlights: String, rating: Int) -> Unit,
) {
  val tokens = WindColors
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = 进行中/计划, 1 = 历史足迹
  var showCreateSheet by remember { mutableStateOf(false) }
  var showImportSheet by remember { mutableStateOf(false) }
  var editingTrip by remember { mutableStateOf<Trip?>(null) }
  var deletingTrip by remember { mutableStateOf<Trip?>(null) }
  var reflectingTrip by remember { mutableStateOf<Trip?>(null) }

  val activeTrips = remember(trips) { trips.filterNot { it.isCompleted } }
  val completedTrips = remember(trips) { trips.filter { it.isCompleted } }
  val displayedTrips = if (selectedTab == 0) activeTrips else completedTrips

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
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 98.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        WindHomeHeader(
          currentTheme = currentTheme,
          onOpenThemePicker = onOpenThemePicker,
          onOpenImport = { showImportSheet = true },
        )
      }

      // 快捷功能玻璃双卡（AI攻略导入 + 动态主题切换）
      item {
        QuickFeatureRow(
          currentTheme = currentTheme,
          onOpenImport = { showImportSheet = true },
          onOpenThemePicker = onOpenThemePicker,
        )
      }

      // 分段切换栏：计划与进行中 vs 历史足迹
      item {
        HistorySegmentedBar(
          selectedTab = selectedTab,
          activeCount = activeTrips.size,
          completedCount = completedTrips.size,
          onSelectTab = { selectedTab = it },
        )
      }

      if (displayedTrips.isEmpty()) {
        item {
          if (selectedTab == 0) {
            EmptyTripsCard(
              onCreateClick = { showCreateSheet = true },
              onImportClick = { showImportSheet = true },
            )
          } else {
            EmptyHistoryCard()
          }
        }
      } else {
        items(displayedTrips, key = { it.id }) { trip ->
          TripSummaryCard(
            trip = trip,
            onClick = { onOpenTrip(trip.id) },
            onEdit = { editingTrip = trip },
            onDelete = { deletingTrip = trip },
            onToggleCompleted = {
              val nextCompleted = !trip.isCompleted
              onSetTripCompleted(trip.id, nextCompleted)
              if (nextCompleted) {
                selectedTab = 1
                reflectingTrip = trip.copy(isCompleted = true)
              }
            },
            onOpenReflection = { reflectingTrip = trip },
          )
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
        selectedTab = 0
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
      onSave = { reflectionTitle, reflection, highlights, rating ->
        onUpdateReflection(trip.id, reflectionTitle, reflection, highlights, rating)
      },
    )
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
      // 随当前主题联动的纸飞机徽章
      val (badgeStart, badgeEnd) = themedCoverPairFor(0)
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(15.dp))
          .background(
            Brush.linearGradient(listOf(badgeStart, badgeEnd)),
          ),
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
          text = "${currentTheme.title} · 把心动的风景排成温柔的日程",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Surface(
        onClick = onOpenImport,
        shape = RoundedCornerShape(13.dp),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = "AI 攻略导入",
            tint = tokens.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Surface(
        onClick = onOpenThemePicker,
        shape = RoundedCornerShape(13.dp),
        color = tokens.surface,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = "切换动态主题",
            tint = tokens.primary,
            modifier = Modifier.size(20.dp),
          )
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
      onClick = onOpenImport,
      shape = RoundedCornerShape(18.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, tokens.border),
      modifier = Modifier.weight(1f),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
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
      onClick = onOpenThemePicker,
      shape = RoundedCornerShape(18.dp),
      color = tokens.surface,
      border = BorderStroke(1.dp, tokens.border),
      modifier = Modifier.weight(1f),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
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
          Text("动态主题", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
          Text(currentTheme.title, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
        }
      }
    }
  }
}

@Composable
private fun HistorySegmentedBar(
  selectedTab: Int,
  activeCount: Int,
  completedCount: Int,
  onSelectTab: (Int) -> Unit,
) {
  val tokens = WindColors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      SegmentPill(
        selected = selectedTab == 0,
        icon = Icons.Rounded.FlightTakeoff,
        label = "计划与进行中 ($activeCount)",
        onClick = { onSelectTab(0) },
        modifier = Modifier.weight(1f),
      )
      SegmentPill(
        selected = selectedTab == 1,
        icon = Icons.Rounded.AutoStories,
        label = "历史足迹 ($completedCount)",
        onClick = { onSelectTab(1) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun SegmentPill(
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = WindColors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(13.dp),
    color = if (selected) tokens.primary else Color.Transparent,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) {
          if (tokens.isDark) Color(0xFF071B33) else Color.White
        } else {
          tokens.textSecondary
        },
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) {
          if (tokens.isDark) Color(0xFF071B33) else Color.White
        } else {
          tokens.textSecondary
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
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
) {
  val tokens = WindColors
  var menuExpanded by remember { mutableStateOf(false) }
  val (_, coverEnd) = themedCoverPairFor(trip.coverStyle)
  val progress = if (trip.totalStops > 0) trip.visitedStops.toFloat() / trip.totalStops else 0f

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(24.dp),
    color = tokens.surface,
    border = BorderStroke(1.dp, tokens.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // 随当前全局主题联动的柔和封面顶条 + 专属卡片动态特效
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(themedCoverBrushFor(trip.coverStyle)),
      ) {
        TripCardCoverEffect(
          themeMode = tokens.mode,
          seed = trip.id.hashCode(),
          modifier = Modifier.matchParentSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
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
              if (trip.isCompleted) {
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color(0xCC14293F),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                  ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF7BE8BE), modifier = Modifier.size(12.dp))
                    Text("已完成足迹", style = MaterialTheme.typography.labelSmall, color = Color.White)
                  }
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
                  text = { Text("编辑旅游心得感悟") },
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
      }

      // 下半部分：统计 / 进度 / 历史心得感悟预览 + 轻盈玻璃流光
      Box(modifier = Modifier.fillMaxWidth()) {
        FrostedCardSheenEffect(
          themeMode = tokens.mode,
          seed = trip.id.hashCode() + 101,
          modifier = Modifier.matchParentSize(),
        )
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
        // 已完成旅程：展示旅游心得感悟卡片
        if (trip.isCompleted) {
          Surface(
            onClick = onOpenReflection,
            shape = RoundedCornerShape(16.dp),
            color = tokens.hotelSoft,
            border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(5.dp),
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
                  Text("旅途心得感悟", style = MaterialTheme.typography.labelLarge, color = tokens.hotelAccent)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  repeat(trip.rating.coerceIn(1, 5)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF5A623), modifier = Modifier.size(14.dp))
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
                  trip.highlights.ifBlank { "轻点这里写下这趟旅程的心情、故事与难忘瞬间……" }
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

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatPill(Icons.Rounded.Landscape, "${trip.scenicCount} 景点", tokens.scenicAccent, tokens.scenicSoft)
          StatPill(Icons.Rounded.Hotel, "${trip.hotelCount} 酒店", tokens.hotelAccent, tokens.hotelSoft)
          if (trip.packingList.isNotEmpty()) {
            StatPill(Icons.Rounded.Luggage, "${trip.packedCount}/${trip.packingList.size}", tokens.transitAccent, tokens.transitSoft)
          }
          Spacer(modifier = Modifier.weight(1f))
          Text(
            text = if (trip.totalStops == 0) "待安排" else "${trip.visitedStops}/${trip.totalStops}",
            style = MaterialTheme.typography.labelMedium,
            color = tokens.textSecondary,
          )
        }

        if (trip.totalStops > 0 && !trip.isCompleted) {
          LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(CircleShape),
            color = if (tokens.isDark) tokens.primary else coverEnd,
            trackColor = tokens.surfaceSoft,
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
        "一趟旅程结束后，点行程卡片右上角「⋮ → 标记为已完成」，就能珍藏在这里并写下你的旅游心得与感悟。",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
      )
    }
  }
}
