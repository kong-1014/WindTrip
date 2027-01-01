package com.windtrip.app.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.Trip
import java.util.UUID
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 行程导出与分享工具：
 * 1. 生成排版清爽的纯文本攻略，可直接发微信/QQ/备忘录。
 * 2. 生成「去有风的地方」专属行程备份码，同行朋友粘贴即可完整还原整个行程。
 */
object TripShareHelper {
  private const val BUNDLE_START = "---WINDTRIP_SHARE_START---"
  private const val BUNDLE_END = "---WINDTRIP_SHARE_END---"

  private val shareJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = false
  }

  fun formatReadableItinerary(trip: Trip): String = buildString {
    appendLine("✈️ 【${trip.title}】")
    if (trip.destination.isNotEmpty()) {
      appendLine("📍 目的地：${trip.destination}")
    }
    appendLine("📅 日期：${DateUtils.formatDateRange(trip.startDateIso, trip.totalDays)}")
    if (trip.note.isNotEmpty()) {
      appendLine("📝 备注：${trip.note}")
    }
    appendLine()

    trip.days.forEachIndexed { dayIndex, day ->
      val dateStr = DateUtils.formatDayFullDate(trip.startDateIso, dayIndex)
      val themeStr = if (day.title.isNotEmpty()) " · ${day.title}" else ""
      appendLine("━━ Day ${dayIndex + 1} ($dateStr)$themeStr ━━")
      if (day.stops.isEmpty()) {
        appendLine("  （暂未安排站点）")
      } else {
        day.stops.forEachIndexed { idx, stop ->
          val icon = when (stop.category) {
            StopCategory.SCENIC -> "🏞️"
            StopCategory.HOTEL -> "🏨"
            StopCategory.FOOD -> "🍜"
            StopCategory.TRANSIT -> "🚄"
            StopCategory.OTHER -> "📌"
          }
          val transportText = if (idx > 0 || stop.transportDuration.isNotEmpty()) {
            val dur = if (stop.transportDuration.isNotEmpty()) " ${stop.transportDuration}" else ""
            "  ↓ ${stop.transportMode.label}$dur"
          } else {
            ""
          }
          if (transportText.isNotEmpty()) appendLine(transportText)

          append("$icon ${stop.time} ${stop.name}")
          if (stop.budget.isNotEmpty()) append("（¥${stop.budget}）")
          appendLine()

          if (stop.address.isNotEmpty()) appendLine("   地址：${stop.address}")
          if (stop.category == StopCategory.HOTEL) {
            val hotelDetails = buildList {
              if (stop.checkInDate.isNotEmpty() || stop.checkOutDate.isNotEmpty()) {
                add("住离：${stop.checkInDate.ifEmpty { "-" }} 至 ${stop.checkOutDate.ifEmpty { "-" }}")
              }
              if (stop.roomType.isNotEmpty()) add("房型：${stop.roomType}")
              if (stop.bookingRef.isNotEmpty()) add("订单：${stop.bookingRef}")
              if (stop.hotelPhone.isNotEmpty()) add("电话：${stop.hotelPhone}")
            }
            if (hotelDetails.isNotEmpty()) {
              appendLine("   住宿：${hotelDetails.joinToString(" | ")}")
            }
          }
          if (stop.note.isNotEmpty()) appendLine("   贴士：${stop.note}")
        }
      }
      appendLine()
    }

    if (trip.packingList.isNotEmpty()) {
      appendLine("🎒 行前打包清单（已备 ${trip.packedCount}/${trip.packingList.size}）：")
      trip.packingList.forEach { item ->
        appendLine("  ${if (item.isPacked) "☑" else "☐"} ${item.name}（${item.category.label}）")
      }
      appendLine()
    }

    if (trip.isCompleted && (trip.reflection.isNotBlank() || trip.reflectionTitle.isNotBlank() || trip.highlights.isNotBlank())) {
      appendLine("📖 旅途心得感悟（${"★".repeat(trip.rating.coerceIn(1, 5))}）：")
      if (trip.reflectionTitle.isNotBlank()) appendLine("  「${trip.reflectionTitle}」")
      if (trip.highlights.isNotBlank()) appendLine("  难忘瞬间：${trip.highlights}")
      if (trip.reflection.isNotBlank()) appendLine("  ${trip.reflection}")
      appendLine()
    }

    append("—— 由「去有风的地方」App 生成")
  }

  fun encodeTripBundle(trip: Trip): String {
    val json = shareJson.encodeToString(trip)
    return buildString {
      appendLine("✈️ 我用「去有风的地方」分享了一份行程【${trip.title}】，复制整段消息打开 App →「导入行程」即可同步：")
      appendLine(BUNDLE_START)
      appendLine(json)
      append(BUNDLE_END)
    }
  }

  fun decodeTripBundle(rawText: String): Trip? {
    val payload = if (rawText.contains(BUNDLE_START) && rawText.contains(BUNDLE_END)) {
      rawText.substringAfter(BUNDLE_START).substringBefore(BUNDLE_END).trim()
    } else {
      val trimmed = rawText.trim()
      if (trimmed.startsWith("{") && trimmed.endsWith("}")) trimmed else return null
    }
    return runCatching {
      val parsed = shareJson.decodeFromString<Trip>(payload)
      parsed.copy(
        id = UUID.randomUUID().toString(),
        days = parsed.days.map { day ->
          day.copy(
            id = UUID.randomUUID().toString(),
            stops = day.stops.map { stop -> stop.copy(id = UUID.randomUUID().toString()) },
          )
        },
        packingList = parsed.packingList.map { it.copy(id = UUID.randomUUID().toString()) },
        updatedAtMillis = System.currentTimeMillis(),
      )
    }.getOrNull()
  }

  fun shareSystemText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, subject)
      putExtra(Intent.EXTRA_TEXT, text)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val chooser = Intent.createChooser(intent, "分享行程给同行朋友").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }

  fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
  }
}
