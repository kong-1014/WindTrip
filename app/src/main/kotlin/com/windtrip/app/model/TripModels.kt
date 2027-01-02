package com.windtrip.app.model

import com.windtrip.app.ui.theme.AppThemeMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
enum class StopCategory(val label: String) {
  SCENIC("景点"),
  HOTEL("酒店"),
  FOOD("美食"),
  TRANSIT("交通"),
  OTHER("其他"),
}

@Serializable
enum class TransportMode(
  val label: String,
  val amapRouteType: Int,
  val baiduRouteMode: String,
) {
  WALKING("步行", amapRouteType = 2, baiduRouteMode = "walking"),
  TRANSIT("公交地铁", amapRouteType = 1, baiduRouteMode = "transit"),
  TAXI("打车", amapRouteType = 0, baiduRouteMode = "driving"),
  DRIVING("自驾", amapRouteType = 0, baiduRouteMode = "driving"),
  CYCLING("骑行", amapRouteType = 3, baiduRouteMode = "riding"),
  TRAIN("高铁火车", amapRouteType = 1, baiduRouteMode = "transit"),
}

@Serializable
enum class PreferredMapApp(val label: String, val subtitle: String) {
  ASK("每次询问", "点击导航时弹出高德 / 百度选择面板"),
  AMAP("高德地图", "轻点直接跳高德，长按切换其他地图"),
  BAIDU("百度地图", "轻点直接跳百度，长按切换其他地图"),
}

@Serializable
enum class PackingCategory(val label: String) {
  DOCUMENTS("证件金融"),
  ELECTRONICS("电子数码"),
  CLOTHING("衣物鞋帽"),
  TOILETRIES("洗护药品"),
  OTHER("随身杂物"),
}

@Serializable
data class PackingItem(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val category: PackingCategory = PackingCategory.OTHER,
  val isPacked: Boolean = false,
)

@Serializable
data class TripStop(
  val id: String = UUID.randomUUID().toString(),
  val name: String,
  val category: StopCategory = StopCategory.SCENIC,
  val address: String = "",
  val time: String = "09:30",
  val transportMode: TransportMode = TransportMode.TAXI,
  val transportDuration: String = "",
  val budget: String = "",
  val note: String = "",
  val isVisited: Boolean = false,
  // 精准地理坐标（GCJ-02，高德/百度兼容）
  val latitude: Double? = null,
  val longitude: Double? = null,
  // 酒店入住 / 订单备注卡专属字段
  val checkInDate: String = "",
  val checkOutDate: String = "",
  val bookingRef: String = "",
  val hotelPhone: String = "",
  val roomType: String = "",
) {
  val hasCoordinates: Boolean
    get() = latitude != null && longitude != null

  /**
   * 将时间文本解析为当天分钟数，便于「按时间自动排序」。无法解析的放最后。
   */
  fun sortableMinutes(): Int {
    val clean = time.trim().replace('：', ':')
    val parts = clean.split(":")
    if (parts.size == 2) {
      val h = parts[0].toIntOrNull()
      val m = parts[1].toIntOrNull()
      if (h != null && m != null && h in 0..23 && m in 0..59) {
        return h * 60 + m
      }
    }
    return Int.MAX_VALUE
  }
}

@Serializable
data class TripDay(
  val id: String = UUID.randomUUID().toString(),
  val title: String = "",
  val stops: List<TripStop> = emptyList(),
)

@Serializable
data class Trip(
  val id: String = UUID.randomUUID().toString(),
  val title: String,
  val destination: String,
  val startDateIso: String,
  val note: String = "",
  val coverStyle: Int = 0,
  val days: List<TripDay> = emptyList(),
  val packingList: List<PackingItem> = emptyList(),
  // 历史记录、旅游心得感悟与相册记忆墙
  val isCompleted: Boolean = false,
  val completedAtIso: String = "",
  val reflectionTitle: String = "",
  val reflection: String = "",
  val highlights: String = "",
  val rating: Int = 5,
  val photoPaths: List<String> = emptyList(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  val totalDays: Int get() = days.size.coerceAtLeast(1)
  val totalStops: Int get() = days.sumOf { it.stops.size }
  val visitedStops: Int get() = days.sumOf { day -> day.stops.count { it.isVisited } }
  val scenicCount: Int get() = days.sumOf { day -> day.stops.count { it.category == StopCategory.SCENIC } }
  val hotelCount: Int get() = days.sumOf { day -> day.stops.count { it.category == StopCategory.HOTEL } }
  val packedCount: Int get() = packingList.count { it.isPacked }
}

@Serializable
data class AppSettings(
  val themeMode: AppThemeMode = AppThemeMode.WIND_BREEZE,
  val amapWebKey: String = "",
  val preferredMapApp: PreferredMapApp = PreferredMapApp.ASK,
)

@Serializable
data class WindTripStorage(
  val version: Int = 3,
  val trips: List<Trip> = emptyList(),
  val settings: AppSettings = AppSettings(),
)

enum class TripTimePhase {
  UPCOMING,
  ONGOING,
  ENDED,
}

data class TripTimelineStatus(
  val phase: TripTimePhase,
  val badgeText: String,
  val daysUntilStart: Long,
  val currentDayNumber: Int,
)

object DateUtils {
  private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

  fun parseIsoOrToday(iso: String): LocalDate {
    return runCatching { LocalDate.parse(iso, isoFormatter) }.getOrElse { LocalDate.now() }
  }

  fun toIso(date: LocalDate): String = date.format(isoFormatter)

  fun computeTripStatus(
    startDateIso: String,
    dayCount: Int,
    today: LocalDate = LocalDate.now(),
  ): TripTimelineStatus {
    val start = parseIsoOrToday(startDateIso)
    val safeDays = dayCount.coerceAtLeast(1)
    val end = start.plusDays((safeDays - 1).toLong())
    val diffToStart = ChronoUnit.DAYS.between(today, start)

    return when {
      today.isBefore(start) -> {
        val text = when (diffToStart) {
          1L -> "明天出发"
          else -> "还有 ${diffToStart} 天出发"
        }
        TripTimelineStatus(
          phase = TripTimePhase.UPCOMING,
          badgeText = text,
          daysUntilStart = diffToStart,
          currentDayNumber = 0,
        )
      }
      !today.isAfter(end) -> {
        val dayNum = (ChronoUnit.DAYS.between(start, today).toInt() + 1).coerceIn(1, safeDays)
        TripTimelineStatus(
          phase = TripTimePhase.ONGOING,
          badgeText = "旅途中 · Day $dayNum",
          daysUntilStart = 0L,
          currentDayNumber = dayNum,
        )
      }
      else -> {
        val endedDays = ChronoUnit.DAYS.between(end, today)
        val text = if (endedDays <= 1L) "行程刚结束" else "已结束 ${endedDays} 天"
        TripTimelineStatus(
          phase = TripTimePhase.ENDED,
          badgeText = text,
          daysUntilStart = diffToStart,
          currentDayNumber = safeDays,
        )
      }
    }
  }

  fun formatDateRange(startDateIso: String, dayCount: Int): String {
    val start = parseIsoOrToday(startDateIso)
    val safeDays = dayCount.coerceAtLeast(1)
    val end = start.plusDays((safeDays - 1).toLong())
    val startText = "%04d.%02d.%02d".format(start.year, start.monthValue, start.dayOfMonth)
    val endText = if (start.year == end.year) {
      "%02d.%02d".format(end.monthValue, end.dayOfMonth)
    } else {
      "%04d.%02d.%02d".format(end.year, end.monthValue, end.dayOfMonth)
    }
    return if (safeDays == 1) "$startText · 1天" else "$startText - $endText · ${safeDays}天"
  }

  fun formatDayChipDate(startDateIso: String, dayIndexZeroBased: Int): String {
    val date = parseIsoOrToday(startDateIso).plusDays(dayIndexZeroBased.toLong())
    return "${date.monthValue}月${date.dayOfMonth}日"
  }

  fun formatDayFullDate(startDateIso: String, dayIndexZeroBased: Int): String {
    val date = parseIsoOrToday(startDateIso).plusDays(dayIndexZeroBased.toLong())
    val week = when (date.dayOfWeek) {
      DayOfWeek.MONDAY -> "周一"
      DayOfWeek.TUESDAY -> "周二"
      DayOfWeek.WEDNESDAY -> "周三"
      DayOfWeek.THURSDAY -> "周四"
      DayOfWeek.FRIDAY -> "周五"
      DayOfWeek.SATURDAY -> "周六"
      DayOfWeek.SUNDAY -> "周日"
    }
    return "${date.monthValue}月${date.dayOfMonth}日 $week"
  }
}
