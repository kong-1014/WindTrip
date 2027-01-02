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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Luggage
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.windtrip.app.data.AiItineraryParser
import com.windtrip.app.data.TripShareHelper
import com.windtrip.app.model.PackingCategory
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.Trip
import com.windtrip.app.ui.theme.AppThemeMode
import com.windtrip.app.ui.theme.WindColors

/**
 * 动态主题与外观切换弹窗（含 5 种主题 + 高德免费搜索 Key 配置入口）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemePickerSheet(
  currentTheme: AppThemeMode,
  preferredMapApp: PreferredMapApp,
  amapWebKey: String,
  onSelectTheme: (AppThemeMode) -> Unit,
  onSelectPreferredMap: (PreferredMapApp) -> Unit,
  onOpenAmapSettings: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors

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
          color = tokens.primarySoft,
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = tokens.primary)
          }
        }
        Column {
          Text("动态主题与外观", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
          Text("每种主题都带有专属动态背景，切换立即生效", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
      }

      AppThemeMode.entries.forEach { mode ->
        val selected = mode == currentTheme
        Surface(
          onClick = { onSelectTheme(mode) },
          shape = RoundedCornerShape(18.dp),
          color = if (selected) tokens.primarySoft else tokens.surfaceSoft,
          border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) tokens.primary else tokens.border,
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // 动态色块预览球
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                  Brush.linearGradient(
                    listOf(Color(mode.previewStart), Color(mode.previewEnd)),
                  ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (mode.isDark) Icons.Rounded.NightsStay else Icons.Rounded.WbSunny,
                contentDescription = null,
                tint = if (mode.isDark) Color(0xFFBBE1FF) else Color(mode.accentHex),
                modifier = Modifier.size(20.dp),
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(mode.title, style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                if (mode == AppThemeMode.STARLIGHT_METEOR) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF214A82),
                  ) {
                    Text(
                      text = "流星夜空",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFBEE3FF),
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                  }
                }
              }
              Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
            }

            if (selected) {
              Surface(
                shape = CircleShape,
                color = tokens.primary,
                modifier = Modifier.size(26.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "已选中",
                    tint = if (tokens.isDark) Color(0xFF071B33) else Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }

      HorizontalDivider(color = tokens.border)

      // 默认导航地图设置（一键直达，长按切换）
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("默认导航地图（轻点直达，长按切换）", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PreferredMapApp.entries.forEach { option ->
            val selected = option == preferredMapApp
            Surface(
              onClick = { onSelectPreferredMap(option) },
              shape = RoundedCornerShape(14.dp),
              color = if (selected) tokens.primary else tokens.surfaceSoft,
              border = if (selected) null else BorderStroke(1.dp, tokens.border),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = option.label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) {
                    if (tokens.isDark) Color(0xFF071B33) else Color.White
                  } else {
                    tokens.textSecondary
                  },
                )
              }
            }
          }
        }
        Text(
          text = preferredMapApp.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary,
        )
      }

      HorizontalDivider(color = tokens.border)

      // 高德免费搜索 Key 配置入口
      Surface(
        onClick = {
          onDismiss()
          onOpenAmapSettings()
        },
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceSoft,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.amapSoft,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Key, contentDescription = null, tint = tokens.amapAccent, modifier = Modifier.size(20.dp))
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("高德免费地点补全设置", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(
              text = if (amapWebKey.isBlank()) "未配置 Key（可选，配置后可自动补全地址与经纬度）" else "已配置高德 Web 服务 Key，编辑景点时可一键搜索",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary,
            )
          }
        }
      }
    }
  }
}

/**
 * 免费高德开放平台 Web 服务 Key 配置弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmapKeySettingsSheet(
  currentKey: String,
  onSaveKey: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  var draftKey by remember { mutableStateOf(currentKey) }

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
      Text("高德免费搜索补全配置", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
      Text(
        text = "配置免费个人「高德 Web 服务 Key」后，在编辑景点/酒店时点击「高德搜地址」，就能自动补全精准门牌地址与经纬度，避免同名景点导航偏掉。",
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary,
      )

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = tokens.surfaceSoft,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text("3 步免费获取（个人完全免费）：", style = MaterialTheme.typography.labelLarge, color = tokens.primaryDark)
          Text("1. 打开 lbs.amap.com 登录并免费注册个人开发者", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
          Text("2. 控制台 → 应用管理 → 创建新应用 → 添加 Key", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
          Text("3. 服务平台选「Web服务」，把生成的 Key 粘贴到下面", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
          TextButton(
            onClick = {
              TripShareHelper.copyToClipboard(
                context,
                "高德开放平台",
                "https://lbs.amap.com",
                "已复制高德开放平台网址：https://lbs.amap.com",
              )
            },
          ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("复制高德开放平台网址")
          }
        }
      }

      OutlinedTextField(
        value = draftKey,
        onValueChange = { draftKey = it },
        label = { Text("高德 Web 服务 Key（仅保存在本机）") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (currentKey.isNotBlank()) {
          OutlinedButton(
            onClick = {
              onSaveKey("")
              onDismiss()
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, tokens.border),
            modifier = Modifier.weight(1f),
          ) {
            Text("清除 Key", color = tokens.danger)
          }
        }
        Button(
          onClick = {
            onSaveKey(draftKey.trim())
            onDismiss()
          },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
          modifier = Modifier.weight(1.5f),
        ) {
          Text("保存设置")
        }
      }
    }
  }
}

/**
 * AI 行程文本一键导入 + 同行朋友分享备份码导入弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiImportSheet(
  onImportTrip: (Trip) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  var tabIndex by remember { mutableIntStateOf(0) } // 0 = AI攻略文本, 1 = 朋友分享备份码
  var rawText by remember { mutableStateOf("") }
  var customTitle by remember { mutableStateOf("") }
  var customDestination by remember { mutableStateOf("") }

  val parsedPreview = remember(rawText, customTitle, customDestination, tabIndex) {
    if (rawText.isBlank()) {
      null
    } else if (tabIndex == 0) {
      AiItineraryParser.parseToTrip(
        rawText = rawText,
        overrideTitle = customTitle,
        overrideDestination = customDestination,
      )
    } else {
      TripShareHelper.decodeTripBundle(rawText)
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = tokens.primarySoft,
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tokens.primary)
          }
        }
        Column {
          Text("智能导入行程", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
          Text("粘贴豆包/ChatGPT 攻略，或导入同行朋友的分享码", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
      }

      // 模式切换胶囊
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("AI 攻略文本导入", "朋友分享备份码").forEachIndexed { idx, label ->
          val active = tabIndex == idx
          Surface(
            onClick = {
              tabIndex = idx
              rawText = ""
            },
            shape = RoundedCornerShape(14.dp),
            color = if (active) tokens.primary else tokens.surfaceSoft,
            border = if (active) null else BorderStroke(1.dp, tokens.border),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier = Modifier.padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) {
                  if (tokens.isDark) Color(0xFF071B33) else Color.White
                } else {
                  tokens.textSecondary
                },
              )
            }
          }
        }
      }

      if (tabIndex == 0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("粘贴攻略全文（支持 Day 1 / 第一天 格式）", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
          TextButton(onClick = { rawText = AiItineraryParser.SAMPLE_AI_TEXT }) {
            Text("填入示例试试", color = tokens.primary, style = MaterialTheme.typography.labelMedium)
          }
        }
      } else {
        Text("把同行朋友发给你的整段分享码粘贴在下面：", style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
      }

      OutlinedTextField(
        value = rawText,
        onValueChange = { rawText = it },
        placeholder = {
          Text(
            if (tabIndex == 0) {
              "例如：\nDay 1：西湖与河坊街\n- 09:00 西湖断桥（地铁20分钟）\n- 19:00 住：湖滨银泰全季酒店（¥420）"
            } else {
              "粘贴包含 ---WINDTRIP_SHARE_START--- 的完整消息"
            },
            color = tokens.textMuted,
          )
        },
        minLines = 5,
        maxLines = 9,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      if (tabIndex == 0) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = customTitle,
            onValueChange = { customTitle = it },
            label = { Text("自定义标题（选填）") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = windFieldColors(),
            modifier = Modifier.weight(1.3f),
          )
          OutlinedTextField(
            value = customDestination,
            onValueChange = { customDestination = it },
            label = { Text("城市（选填）") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = windFieldColors(),
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 实时解析预览卡片
      if (parsedPreview != null) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = tokens.primarySoft,
          border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "✅ 识别成功：${parsedPreview.title}",
              style = MaterialTheme.typography.titleSmall,
              color = tokens.primaryDark,
            )
            Text(
              text = buildString {
                if (parsedPreview.destination.isNotEmpty()) append("目的地「${parsedPreview.destination}」 · ")
                append("共 ${parsedPreview.totalDays} 天 · ${parsedPreview.totalStops} 个站点")
                if (parsedPreview.hotelCount > 0) append("（含 ${parsedPreview.hotelCount} 家酒店）")
              },
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary,
            )
          }
        }
      } else if (rawText.isNotBlank()) {
        Text(
          text = if (tabIndex == 0) "暂未识别到有效日程，请确保文本包含景点或 Day 1 / 第一天 分段" else "未识别到有效的行程备份码，请检查是否复制完整",
          style = MaterialTheme.typography.bodySmall,
          color = tokens.danger,
        )
      }

      Button(
        onClick = {
          parsedPreview?.let {
            onImportTrip(it)
            onDismiss()
          }
        },
        enabled = parsedPreview != null,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text("一键生成行程", style = MaterialTheme.typography.titleSmall)
      }
    }
  }
}

/**
 * 行前物品打包清单弹窗
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PackingChecklistSheet(
  trip: Trip,
  onAddItem: (name: String, category: PackingCategory) -> Unit,
  onToggleItem: (itemId: String) -> Unit,
  onDeleteItem: (itemId: String) -> Unit,
  onApplyPreset: (preset: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  var newItemName by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(PackingCategory.OTHER) }
  val progress = if (trip.packingList.isEmpty()) 0f else trip.packedCount.toFloat() / trip.packingList.size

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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.primarySoft,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Luggage, contentDescription = null, tint = tokens.primary)
            }
          }
          Column {
            Text("行前打包清单", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
            Text(
              text = "已准备 ${trip.packedCount} / ${trip.packingList.size} 件物品",
              style = MaterialTheme.typography.bodySmall,
              color = tokens.textSecondary,
            )
          }
        }
      }

      if (trip.packingList.isNotEmpty()) {
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape),
          color = tokens.primary,
          trackColor = tokens.primarySoft,
        )
      }

      // 快捷模板补入
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = { onApplyPreset("basic") },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, tokens.border),
        ) {
          Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.primary)
          Spacer(modifier = Modifier.width(4.dp))
          Text("补入基础必带", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
        }
        OutlinedButton(
          onClick = { onApplyPreset("sun_photo") },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, tokens.border),
        ) {
          Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.hotelAccent)
          Spacer(modifier = Modifier.width(4.dp))
          Text("防晒摄影清单", style = MaterialTheme.typography.labelMedium, color = tokens.textPrimary)
        }
      }

      // 新增物品输入栏
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = newItemName,
          onValueChange = { newItemName = it },
          placeholder = { Text("添加物品（如：相机、转换插头）", color = tokens.textMuted) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = windFieldColors(),
          modifier = Modifier.weight(1f),
        )
        Surface(
          onClick = {
            if (newItemName.isNotBlank()) {
              onAddItem(newItemName, selectedCategory)
              newItemName = ""
            }
          },
          shape = RoundedCornerShape(14.dp),
          color = if (newItemName.isNotBlank()) tokens.primary else tokens.surfaceSoft,
          modifier = Modifier.size(50.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = "添加",
              tint = if (newItemName.isNotBlank()) {
                if (tokens.isDark) Color(0xFF071B33) else Color.White
              } else {
                tokens.textMuted
              },
            )
          }
        }
      }

      // 分类标签选择
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        PackingCategory.entries.forEach { cat ->
          val active = selectedCategory == cat
          FilterChip(
            selected = active,
            onClick = { selectedCategory = cat },
            label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
            shape = RoundedCornerShape(10.dp),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = tokens.primarySoft,
              selectedLabelColor = tokens.primaryDark,
            ),
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = active,
              borderColor = tokens.border,
              selectedBorderColor = tokens.primary.copy(alpha = 0.5f),
            ),
          )
        }
      }

      // 按分类展示清单
      if (trip.packingList.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = tokens.surfaceSoft,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "清单还是空的，点击上方「补入基础必带」一键生成常用旅行物品清单吧！",
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        PackingCategory.entries.forEach { cat ->
          val itemsInCat = trip.packingList.filter { it.category == cat }
          if (itemsInCat.isNotEmpty()) {
            Text(
              text = "${cat.label}（${itemsInCat.count { it.isPacked }}/${itemsInCat.size}）",
              style = MaterialTheme.typography.labelLarge,
              color = tokens.primaryDark,
              modifier = Modifier.padding(top = 4.dp),
            )
            itemsInCat.forEach { item ->
              Surface(
                onClick = { onToggleItem(item.id) },
                shape = RoundedCornerShape(14.dp),
                color = tokens.surfaceSoft,
                border = BorderStroke(1.dp, tokens.border),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = if (item.isPacked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (item.isPacked) tokens.primary else tokens.textMuted,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.isPacked) tokens.textMuted else tokens.textPrimary,
                    textDecoration = if (item.isPacked) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f),
                  )
                  IconButton(
                    onClick = { onDeleteItem(item.id) },
                    modifier = Modifier.size(28.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "删除",
                      tint = tokens.textMuted,
                      modifier = Modifier.size(17.dp),
                    )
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
 * 行程导出与分享给同行朋友弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripShareSheet(
  trip: Trip,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors
  val readableText = remember(trip) { TripShareHelper.formatReadableItinerary(trip) }
  val syncBundle = remember(trip) { TripShareHelper.encodeTripBundle(trip) }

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
          color = tokens.primarySoft,
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = tokens.primary)
          }
        }
        Column {
          Text("导出与分享行程", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
          Text("轻松发到微信群，或让同行朋友一键导入同步", style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
      }

      // 方式 1：文字版攻略分享
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.surfaceSoft,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("📄 精美文字版攻略（适合发微信/QQ）", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
          Text(
            text = readableText,
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                TripShareHelper.shareSystemText(context, trip.title, readableText)
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("系统分享")
            }
            OutlinedButton(
              onClick = {
                TripShareHelper.copyToClipboard(context, trip.title, readableText, "已复制文字版行程攻略")
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, tokens.border),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.primary)
              Spacer(modifier = Modifier.width(6.dp))
              Text("复制全文", color = tokens.textPrimary)
            }
          }
        }
      }

      // 方式 2：同行同步备份码
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.primarySoft.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text("🔗 同行好友一键同步码（含景点/酒店/坐标/清单）", style = MaterialTheme.typography.titleSmall, color = tokens.primaryDark)
          Text(
            text = "同行朋友装好「去有风的地方」后，复制这段同步码在首页点「导入」即可完整克隆这趟行程。",
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                TripShareHelper.copyToClipboard(context, "行程同步码", syncBundle, "已复制行程同步码，快发给同行朋友吧")
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("复制同步码")
            }
            OutlinedButton(
              onClick = {
                TripShareHelper.shareSystemText(context, "${trip.title} 同步码", syncBundle)
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, tokens.primary.copy(alpha = 0.4f)),
              modifier = Modifier.weight(1f),
            ) {
              Text("发给好友", color = tokens.primaryDark)
            }
          }
        }
      }
    }
  }
}
