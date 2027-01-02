package com.windtrip.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripStop
import com.windtrip.app.navigation.AmapPoiCandidate
import com.windtrip.app.navigation.AmapPoiSearchHelper
import com.windtrip.app.navigation.AmapSearchResult
import com.windtrip.app.navigation.MapNavigationHelper
import com.windtrip.app.ui.theme.WindColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripEditorSheet(
  existingTrip: Trip?,
  onDismiss: () -> Unit,
  onSave: (title: String, destination: String, startDateIso: String, dayCount: Int, note: String, coverStyle: Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  var title by remember { mutableStateOf(existingTrip?.title ?: "") }
  var destination by remember { mutableStateOf(existingTrip?.destination ?: "") }
  var startDateIso by remember {
    mutableStateOf(existingTrip?.startDateIso ?: DateUtils.toIso(LocalDate.now().plusDays(3)))
  }
  var dayCount by remember { mutableIntStateOf(existingTrip?.totalDays ?: 3) }
  var note by remember { mutableStateOf(existingTrip?.note ?: "") }
  var coverStyle by remember { mutableIntStateOf(existingTrip?.coverStyle ?: 0) }
  var showDatePicker by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = if (existingTrip == null) "新建一趟旅行" else "编辑行程信息",
        style = MaterialTheme.typography.headlineSmall,
        color = tokens.textPrimary,
      )

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("行程名称（如：大理 · 慢游四日）") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = destination,
        onValueChange = { destination = it },
        label = { Text("目的地城市（如：大理、成都、青岛）") },
        supportingText = { Text("用于跳转高德/百度地图及地址联想时精准定位") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = { showDatePicker = true },
          shape = RoundedCornerShape(16.dp),
          color = tokens.surfaceSoft,
          border = BorderStroke(1.dp, tokens.border),
          modifier = Modifier.weight(1f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = tokens.primary,
              modifier = Modifier.size(20.dp),
            )
            Column {
              Text("出发日期", style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
              Text(startDateIso, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            }
          }
        }

        if (existingTrip == null) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = tokens.surfaceSoft,
            border = BorderStroke(1.dp, tokens.border),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = { if (dayCount > 1) dayCount-- },
                modifier = Modifier.size(34.dp),
              ) {
                Icon(Icons.Rounded.Remove, contentDescription = "减少一天", tint = tokens.textSecondary)
              }
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp),
              ) {
                Text("天数", style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
                Text("${dayCount}天", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
              }
              IconButton(
                onClick = { if (dayCount < 30) dayCount++ },
                modifier = Modifier.size(34.dp),
              ) {
                Icon(Icons.Rounded.Add, contentDescription = "增加一天", tint = tokens.primary)
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("行程卡片色调（随当前主题自动配色）", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          tokens.cardCoverPairs.forEachIndexed { index, (startColor, endColor) ->
            val selected = coverStyle.mod(tokens.cardCoverPairs.size) == index
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(startColor, endColor)))
                .then(
                  if (selected) Modifier.border(2.5.dp, tokens.textPrimary, CircleShape)
                  else Modifier,
                )
                .clickable { coverStyle = index },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = "色调 ${index + 1}",
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("行前心情 / 备注（选填）") },
        maxLines = 3,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Button(
        onClick = {
          val finalTitle = title.trim().ifEmpty {
            val city = destination.trim()
            if (city.isNotEmpty()) "$city · ${dayCount}日游" else "未命名旅行"
          }
          onSave(finalTitle, destination.trim(), startDateIso, dayCount, note.trim(), coverStyle)
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text(
          text = if (existingTrip == null) "创建行程" else "保存修改",
          style = MaterialTheme.typography.titleSmall,
        )
      }
    }
  }

  if (showDatePicker) {
    val initialMillis = DateUtils.parseIsoOrToday(startDateIso)
      .atStartOfDay(ZoneOffset.UTC)
      .toInstant()
      .toEpochMilli()
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              val picked = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
              startDateIso = DateUtils.toIso(picked)
            }
            showDatePicker = false
          },
        ) { Text("确定", color = tokens.primary) }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("取消", color = tokens.textSecondary) }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StopEditorSheet(
  existingStop: TripStop?,
  tripDestination: String,
  amapWebKey: String,
  onOpenAmapSettings: () -> Unit,
  onDismiss: () -> Unit,
  onSave: (TripStop) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  val scope = rememberCoroutineScope()

  var category by remember { mutableStateOf(existingStop?.category ?: StopCategory.SCENIC) }
  var name by remember { mutableStateOf(existingStop?.name ?: "") }
  var address by remember { mutableStateOf(existingStop?.address ?: "") }
  var time by remember { mutableStateOf(existingStop?.time ?: "10:00") }
  var transportMode by remember { mutableStateOf(existingStop?.transportMode ?: TransportMode.TAXI) }
  var transportDuration by remember { mutableStateOf(existingStop?.transportDuration ?: "") }
  var budget by remember { mutableStateOf(existingStop?.budget ?: "") }
  var note by remember { mutableStateOf(existingStop?.note ?: "") }
  var latitude by remember { mutableStateOf(existingStop?.latitude) }
  var longitude by remember { mutableStateOf(existingStop?.longitude) }

  // 酒店专属订单卡字段
  var checkInDate by remember { mutableStateOf(existingStop?.checkInDate ?: "") }
  var checkOutDate by remember { mutableStateOf(existingStop?.checkOutDate ?: "") }
  var roomType by remember { mutableStateOf(existingStop?.roomType ?: "") }
  var bookingRef by remember { mutableStateOf(existingStop?.bookingRef ?: "") }
  var hotelPhone by remember { mutableStateOf(existingStop?.hotelPhone ?: "") }

  // 高德 POI 搜索补全状态
  var isSearchingPoi by remember { mutableStateOf(false) }
  var poiCandidates by remember { mutableStateOf<List<AmapPoiCandidate>>(emptyList()) }
  var poiError by remember { mutableStateOf<String?>(null) }

  val quickTimes = listOf("08:30", "10:00", "12:00", "14:30", "17:30", "19:30")

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
      Text(
        text = if (existingStop == null) "添加行程节点" else "编辑行程节点",
        style = MaterialTheme.typography.headlineSmall,
        color = tokens.textPrimary,
      )

      // 类型选择
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("节点类型", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          StopCategory.entries.forEach { item ->
            val visual = item.visual()
            val selected = category == item
            FilterChip(
              selected = selected,
              onClick = { category = item },
              label = { Text(item.label) },
              leadingIcon = {
                Icon(imageVector = visual.icon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              shape = RoundedCornerShape(12.dp),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = visual.container,
                selectedLabelColor = visual.accent,
                selectedLeadingIconColor = visual.accent,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = tokens.border,
                selectedBorderColor = visual.accent.copy(alpha = 0.45f),
              ),
            )
          }
        }
      }

      // 地点名称 + 高德一键补全按钮
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = {
          Text(
            when (category) {
              StopCategory.HOTEL -> "酒店 / 民宿名称（必填）"
              StopCategory.SCENIC -> "景点名称（必填）"
              StopCategory.FOOD -> "餐厅 / 美食名称（必填）"
              else -> "地点名称（必填）"
            },
          )
        },
        placeholder = {
          Text(
            when (category) {
              StopCategory.HOTEL -> "例如：全季酒店(${tripDestination.ifEmpty { "大理" }}古城店)"
              StopCategory.SCENIC -> "例如：喜洲古镇、洱海生态廊道"
              else -> "输入地点名称"
            },
            color = tokens.textMuted,
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      // 高德免费搜索补全精准地址与经纬度条
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = tokens.amapSoft,
        border = BorderStroke(1.dp, tokens.amapAccent.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = tokens.amapAccent, modifier = Modifier.size(16.dp))
              Text(
                text = if (latitude != null && longitude != null) {
                  "已锁定精准坐标 (${"%.4f".format(latitude)}, ${"%.4f".format(longitude)})"
                } else {
                  "高德搜地址补全精准坐标（防重名偏航）"
                },
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textPrimary,
              )
            }

            if (isSearchingPoi) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = tokens.amapAccent,
              )
            } else {
              Surface(
                onClick = {
                  if (amapWebKey.isBlank()) {
                    onOpenAmapSettings()
                  } else {
                    poiError = null
                    isSearchingPoi = true
                    scope.launch {
                      when (val res = AmapPoiSearchHelper.searchPois(amapWebKey, name, tripDestination)) {
                        is AmapSearchResult.Success -> {
                          poiCandidates = res.items
                          poiError = null
                        }
                        is AmapSearchResult.Error -> {
                          poiCandidates = emptyList()
                          poiError = res.message
                        }
                      }
                      isSearchingPoi = false
                    }
                  }
                },
                shape = RoundedCornerShape(10.dp),
                color = tokens.amapAccent,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                  Text(
                    text = if (amapWebKey.isBlank()) "配 Key" else "搜地址",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                  )
                }
              }
            }
          }

          if (poiError != null) {
            Text(poiError!!, style = MaterialTheme.typography.bodySmall, color = tokens.danger)
          }

          if (poiCandidates.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              poiCandidates.take(5).forEach { poi ->
                Surface(
                  onClick = {
                    name = poi.name
                    address = poi.fullAddress
                    latitude = poi.latitude
                    longitude = poi.longitude
                    poiCandidates = emptyList()
                  },
                  shape = RoundedCornerShape(10.dp),
                  color = tokens.surfaceSolid,
                  border = BorderStroke(1.dp, tokens.border),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(poi.name, style = MaterialTheme.typography.labelLarge, color = tokens.textPrimary)
                    Text(
                      text = poi.fullAddress.ifBlank { "坐标：${poi.latitude}, ${poi.longitude}" },
                      style = MaterialTheme.typography.labelSmall,
                      color = tokens.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      OutlinedTextField(
        value = address,
        onValueChange = { address = it },
        label = { Text("详细地址 / 商圈（选填）") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      // 酒店入住 / 订单备注卡专属区块
      if (category == StopCategory.HOTEL) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = tokens.hotelSoft,
          border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.3f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.Hotel, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(18.dp))
              Text("酒店入住 & 订单备注卡（选填）", style = MaterialTheme.typography.titleSmall, color = tokens.hotelAccent)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = checkInDate,
                onValueChange = { checkInDate = it },
                label = { Text("入住日期") },
                placeholder = { Text("05-01", color = tokens.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = windFieldColors(),
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = checkOutDate,
                onValueChange = { checkOutDate = it },
                label = { Text("退房日期") },
                placeholder = { Text("05-03", color = tokens.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = windFieldColors(),
                modifier = Modifier.weight(1f),
              )
            }
            OutlinedTextField(
              value = roomType,
              onValueChange = { roomType = it },
              label = { Text("房型 / 含早（如：海景大床房 · 含双早）") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = windFieldColors(),
              modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = bookingRef,
                onValueChange = { bookingRef = it },
                label = { Text("平台订单号") },
                placeholder = { Text("携程 #...", color = tokens.textMuted) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = windFieldColors(),
                modifier = Modifier.weight(1f),
              )
              OutlinedTextField(
                value = hotelPhone,
                onValueChange = { hotelPhone = it },
                label = { Text("前台电话") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                colors = windFieldColors(),
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // 时间 + 预算
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = time,
          onValueChange = { time = it },
          label = { Text("计划时间") },
          leadingIcon = {
            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = windFieldColors(),
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = budget,
          onValueChange = { budget = it },
          label = { Text("预算 ¥（选填）") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          shape = RoundedCornerShape(16.dp),
          colors = windFieldColors(),
          modifier = Modifier.weight(1f),
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        quickTimes.forEach { preset ->
          Surface(
            onClick = { time = preset },
            shape = RoundedCornerShape(10.dp),
            color = if (time == preset) tokens.primarySoft else tokens.surfaceSoft,
            border = BorderStroke(1.dp, if (time == preset) tokens.primary else tokens.border),
          ) {
            Text(
              text = preset,
              style = MaterialTheme.typography.labelMedium,
              color = if (time == preset) tokens.primaryDark else tokens.textSecondary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      // 出行方式
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("前往此站的出行方式（导航时会自动带入）", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TransportMode.entries.forEach { mode ->
            val selected = transportMode == mode
            FilterChip(
              selected = selected,
              onClick = { transportMode = mode },
              label = { Text(mode.label) },
              leadingIcon = {
                Icon(imageVector = mode.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
              },
              shape = RoundedCornerShape(12.dp),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = tokens.primarySoft,
                selectedLabelColor = tokens.primaryDark,
                selectedLeadingIconColor = tokens.primaryDark,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = tokens.border,
                selectedBorderColor = tokens.primary.copy(alpha = 0.5f),
              ),
            )
          }
        }
      }

      OutlinedTextField(
        value = transportDuration,
        onValueChange = { transportDuration = it },
        label = { Text("预计路程耗时（选填，如：25分钟、打车约15元）") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("备注 / 贴士（选填）") },
        maxLines = 3,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(4.dp))

      Button(
        onClick = {
          val trimmedName = name.trim()
          if (trimmedName.isNotEmpty()) {
            onSave(
              TripStop(
                id = existingStop?.id ?: UUID.randomUUID().toString(),
                name = trimmedName,
                category = category,
                address = address.trim(),
                time = time.trim().ifEmpty { "全天" },
                transportMode = transportMode,
                transportDuration = transportDuration.trim(),
                budget = budget.trim(),
                note = note.trim(),
                isVisited = existingStop?.isVisited ?: false,
                latitude = latitude,
                longitude = longitude,
                checkInDate = checkInDate.trim(),
                checkOutDate = checkOutDate.trim(),
                bookingRef = bookingRef.trim(),
                hotelPhone = hotelPhone.trim(),
                roomType = roomType.trim(),
              ),
            )
          }
        },
        enabled = name.trim().isNotEmpty(),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text(
          text = if (existingStop == null) "添加到日程" else "保存修改",
          style = MaterialTheme.typography.titleSmall,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransportQuickEditDialog(
  currentMode: TransportMode,
  currentDuration: String,
  onDismiss: () -> Unit,
  onSave: (TransportMode, String) -> Unit,
) {
  val tokens = WindColors
  var selectedMode by remember { mutableStateOf(currentMode) }
  var duration by remember { mutableStateOf(currentDuration) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(24.dp),
    title = { Text("调整出行方式", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TransportMode.entries.forEach { mode ->
            val selected = selectedMode == mode
            FilterChip(
              selected = selected,
              onClick = { selectedMode = mode },
              label = { Text(mode.label) },
              leadingIcon = {
                Icon(mode.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
              },
              shape = RoundedCornerShape(12.dp),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = tokens.primarySoft,
                selectedLabelColor = tokens.primaryDark,
                selectedLeadingIconColor = tokens.primaryDark,
              ),
            )
          }
        }
        OutlinedTextField(
          value = duration,
          onValueChange = { duration = it },
          label = { Text("预计耗时（如：20分钟）") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = windFieldColors(),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(selectedMode, duration) }) {
        Text("保存", color = tokens.primary, fontWeight = FontWeight.SemiBold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("取消", color = tokens.textSecondary)
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MapNavigationSheet(
  stop: TripStop,
  tripDestination: String,
  preferredMapApp: PreferredMapApp,
  onSelectPreferredMap: (PreferredMapApp) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val tokens = WindColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val amapInstalled = remember { MapNavigationHelper.isAmapInstalled(context) }
  val baiduInstalled = remember { MapNavigationHelper.isBaiduInstalled(context) }

  var navQuery by remember {
    mutableStateOf(MapNavigationHelper.buildDestinationQuery(stop, tripDestination))
  }
  var navMode by remember { mutableStateOf(stop.transportMode) }
  val navModeChoices = listOf(
    TransportMode.TAXI,
    TransportMode.TRANSIT,
    TransportMode.WALKING,
    TransportMode.CYCLING,
  )
  val visual = stop.category.visual()

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = visual.container,
          modifier = Modifier.size(42.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(visual.icon, contentDescription = null, tint = visual.accent, modifier = Modifier.size(22.dp))
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stop.name,
              style = MaterialTheme.typography.titleLarge,
              color = tokens.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (stop.hasCoordinates) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = tokens.scenicSoft,
              ) {
                Text(
                  text = "精准坐标",
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.scenicAccent,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = stop.address.ifEmpty { "将结合目的地「${tripDestination.ifEmpty { "当前位置" }}」导航" },
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      OutlinedTextField(
        value = navQuery,
        onValueChange = { navQuery = it },
        label = { Text("导航目的地名称（可临时微调）") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("路线规划方式", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          navModeChoices.forEach { mode ->
            val selected = navMode.amapRouteType == mode.amapRouteType
            FilterChip(
              selected = selected,
              onClick = { navMode = mode },
              label = { Text(if (mode == TransportMode.TAXI) "驾车/打车" else mode.label) },
              leadingIcon = {
                Icon(mode.icon(), contentDescription = null, modifier = Modifier.size(16.dp))
              },
              shape = RoundedCornerShape(12.dp),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = tokens.primarySoft,
                selectedLabelColor = tokens.primaryDark,
                selectedLeadingIconColor = tokens.primaryDark,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = tokens.border,
                selectedBorderColor = tokens.primary.copy(alpha = 0.45f),
              ),
            )
          }
        }
      }

      MapLaunchActionCard(
        title = "高德地图 · 路径导航",
        subtitle = buildString {
          append("规划「${if (navMode.amapRouteType == 0) "驾车/打车" else navMode.label}」路线")
          if (stop.hasCoordinates) append(" · 精准经纬度直达")
        },
        installed = amapInstalled,
        accentColor = tokens.amapAccent,
        containerColor = tokens.amapSoft,
        onClick = {
          val q = navQuery.trim().ifEmpty { stop.name }
          MapNavigationHelper.openAmapRoute(context, q, navMode, stop.latitude, stop.longitude)
          onDismiss()
        },
      )

      MapLaunchActionCard(
        title = "百度地图 · 路径导航",
        subtitle = buildString {
          append("规划「${if (navMode.amapRouteType == 0) "驾车/打车" else navMode.label}」路线")
          if (stop.hasCoordinates) append(" · 精准坐标自动纠偏")
        },
        installed = baiduInstalled,
        accentColor = tokens.baiduAccent,
        containerColor = tokens.baiduSoft,
        onClick = {
          val q = navQuery.trim().ifEmpty { stop.name }
          MapNavigationHelper.openBaiduRoute(context, q, navMode, stop.latitude, stop.longitude)
          onDismiss()
        },
      )

      // 快捷设为默认地图（以后轻点直接 1 秒跳转，长按可再打开此弹窗）
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("默认：", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
        PreferredMapApp.entries.forEach { opt ->
          val active = opt == preferredMapApp
          Surface(
            onClick = { onSelectPreferredMap(opt) },
            shape = RoundedCornerShape(999.dp),
            color = if (active) tokens.primarySoft else tokens.surfaceSoft,
            border = BorderStroke(1.dp, if (active) tokens.primary else tokens.border),
          ) {
            Text(
              text = opt.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (active) tokens.primaryDark else tokens.textSecondary,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }
        }
      }

      HorizontalDivider(color = tokens.border)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = {
            val q = navQuery.trim().ifEmpty { stop.name }
            MapNavigationHelper.openAmapPoi(context, q)
            onDismiss()
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, tokens.border),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.amapAccent)
          Spacer(modifier = Modifier.width(4.dp))
          Text("高德查地点", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
        }
        OutlinedButton(
          onClick = {
            val q = navQuery.trim().ifEmpty { stop.name }
            MapNavigationHelper.openBaiduPoi(context, q)
            onDismiss()
          },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, tokens.border),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.baiduAccent)
          Spacer(modifier = Modifier.width(4.dp))
          Text("百度查地点", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
        }
      }

      OutlinedButton(
        onClick = {
          MapNavigationHelper.copyAddress(context, navQuery.trim().ifEmpty { stop.name })
          onDismiss()
        },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.textSecondary)
        Spacer(modifier = Modifier.width(6.dp))
        Text("复制地点名称与地址", style = MaterialTheme.typography.labelLarge, color = tokens.textSecondary)
      }
    }
  }
}

@Composable
private fun MapLaunchActionCard(
  title: String,
  subtitle: String,
  installed: Boolean,
  accentColor: Color,
  containerColor: Color,
  onClick: () -> Unit,
) {
  val tokens = WindColors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = accentColor,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (installed) tokens.scenicSoft else tokens.surfaceSoft,
          ) {
            Text(
              text = if (installed) "已安装" else "网页版",
              style = MaterialTheme.typography.labelSmall,
              color = if (installed) tokens.scenicAccent else tokens.textSecondary,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
      }
    }
  }
}

/**
 * 升级版「本趟住宿订单卡包」：入住/退房、房型、一键复制订单号、一键拨打前台、一键导航
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelsOverviewSheet(
  trip: Trip,
  onDismiss: () -> Unit,
  onNavigateHotel: (TripStop) -> Unit,
) {
  val context = LocalContext.current
  val tokens = WindColors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val hotels = remember(trip) {
    trip.days.flatMapIndexed { index, day ->
      day.stops
        .filter { it.category == StopCategory.HOTEL }
        .map { stop -> index to stop }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(Icons.Rounded.Hotel, contentDescription = null, tint = tokens.hotelAccent)
        Text("本趟酒店入住卡包", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
      }

      if (hotels.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = tokens.surfaceSoft,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "还没有添加酒店或民宿，点击右下角「添加景点/酒店」并选「酒店」，即可填入入住日期、房型和订单号。",
            style = MaterialTheme.typography.bodyMedium,
            color = tokens.textSecondary,
            modifier = Modifier.padding(18.dp),
          )
        }
      } else {
        hotels.forEach { (dayIndex, hotel) ->
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = tokens.surfaceSoft,
            border = BorderStroke(1.dp, tokens.hotelAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(15.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(shape = RoundedCornerShape(8.dp), color = tokens.hotelSoft) {
                  Text(
                    text = "Day ${dayIndex + 1} · ${DateUtils.formatDayChipDate(trip.startDateIso, dayIndex)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.hotelAccent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                if (hotel.checkInDate.isNotEmpty() || hotel.checkOutDate.isNotEmpty()) {
                  Text(
                    text = "${hotel.checkInDate.ifEmpty { "-" }} → ${hotel.checkOutDate.ifEmpty { "-" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary,
                  )
                }
              }

              Text(hotel.name, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)

              if (hotel.roomType.isNotEmpty()) {
                Text("房型：${hotel.roomType}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
              }
              if (hotel.address.isNotEmpty()) {
                Text("地址：${hotel.address}", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
              }
              if (hotel.bookingRef.isNotEmpty()) {
                Surface(
                  onClick = { MapNavigationHelper.copyAddress(context, hotel.bookingRef) },
                  shape = RoundedCornerShape(10.dp),
                  color = tokens.surfaceSolid,
                  border = BorderStroke(1.dp, tokens.border),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text("订单号：${hotel.bookingRef}", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "复制订单号", tint = tokens.primary, modifier = Modifier.size(14.dp))
                  }
                }
              }
              if (hotel.note.isNotEmpty()) {
                Text(hotel.note, style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    onDismiss()
                    onNavigateHotel(hotel)
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("一键导航")
                }
                if (hotel.hotelPhone.isNotEmpty()) {
                  OutlinedButton(
                    onClick = { MapNavigationHelper.dialPhone(context, hotel.hotelPhone) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, tokens.border),
                  ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = tokens.hotelAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("联系前台", color = tokens.textPrimary)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

/**
 * 跨天一键移动站点对话框（临时改计划救星）
 */
@Composable
fun MoveStopToDayDialog(
  stop: TripStop,
  trip: Trip,
  currentDayId: String,
  onSelectTargetDay: (targetDayId: String, targetDayIndex: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val tokens = WindColors
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = tokens.surfaceSolid,
    shape = RoundedCornerShape(24.dp),
    title = { Text("将「${stop.name}」移至哪一天？", style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        trip.days.forEachIndexed { idx, day ->
          val isCurrent = day.id == currentDayId
          Surface(
            onClick = {
              if (!isCurrent) {
                onSelectTargetDay(day.id, idx)
                onDismiss()
              }
            },
            shape = RoundedCornerShape(14.dp),
            color = if (isCurrent) tokens.surfaceSoft else tokens.primaryTint,
            border = BorderStroke(1.dp, if (isCurrent) tokens.border else tokens.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = "Day ${idx + 1} · ${DateUtils.formatDayFullDate(trip.startDateIso, idx)}",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (isCurrent) tokens.textMuted else tokens.textPrimary,
                )
                Text(
                  text = day.title.ifEmpty { "已有 ${day.stops.size} 个行程点" },
                  style = MaterialTheme.typography.labelSmall,
                  color = tokens.textSecondary,
                )
              }
              Text(
                text = if (isCurrent) "当前天" else "移到这里 →",
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrent) tokens.textMuted else tokens.primary,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("取消", color = tokens.textSecondary) }
    },
  )
}
