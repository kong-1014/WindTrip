package com.windtrip.app.data

import android.content.Context
import com.windtrip.app.model.AppSettings
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.PackingCategory
import com.windtrip.app.model.PackingItem
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripDay
import com.windtrip.app.model.TripStop
import com.windtrip.app.model.WindTripStorage
import com.windtrip.app.ui.theme.AppThemeMode
import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class TripRepository(context: Context) {
  private val storageFile = File(context.applicationContext.filesDir, "windtrip_data.json")
  private val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  private val _trips = MutableStateFlow<List<Trip>>(emptyList())
  val trips: StateFlow<List<Trip>> = _trips.asStateFlow()

  private val _settings = MutableStateFlow(AppSettings())
  val settings: StateFlow<AppSettings> = _settings.asStateFlow()

  suspend fun loadInitialData() {
    val loaded = withContext(Dispatchers.IO) {
      if (storageFile.exists()) {
        runCatching {
          json.decodeFromString<WindTripStorage>(storageFile.readText(Charsets.UTF_8))
        }.getOrNull()
      } else {
        null
      }
    }

    if (loaded != null) {
      _trips.value = loaded.trips
      _settings.value = loaded.settings
    } else {
      val sample = listOf(createSampleDaliTrip())
      _trips.value = sample
      _settings.value = AppSettings()
      persist()
    }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    _settings.value = _settings.value.copy(themeMode = mode)
    persist()
  }

  suspend fun setAmapWebKey(key: String) {
    _settings.value = _settings.value.copy(amapWebKey = key.trim())
    persist()
  }

  suspend fun setPreferredMapApp(app: PreferredMapApp) {
    _settings.value = _settings.value.copy(preferredMapApp = app)
    persist()
  }

  suspend fun createTrip(
    title: String,
    destination: String,
    startDateIso: String,
    dayCount: Int,
    note: String,
    coverStyle: Int,
  ): Trip {
    val safeDays = dayCount.coerceIn(1, 30)
    val newTrip = Trip(
      id = UUID.randomUUID().toString(),
      title = title.trim(),
      destination = destination.trim(),
      startDateIso = startDateIso,
      note = note.trim(),
      coverStyle = coverStyle,
      days = List(safeDays) { TripDay(id = UUID.randomUUID().toString()) },
      packingList = defaultBasicPackingItems(),
      updatedAtMillis = System.currentTimeMillis(),
    )
    updateAllTrips { listOf(newTrip) + it }
    return newTrip
  }

  suspend fun importTrip(trip: Trip): Trip {
    val normalized = trip.copy(
      id = UUID.randomUUID().toString(),
      packingList = trip.packingList.ifEmpty { defaultBasicPackingItems() },
      updatedAtMillis = System.currentTimeMillis(),
    )
    updateAllTrips { listOf(normalized) + it }
    return normalized
  }

  suspend fun updateTripMeta(
    tripId: String,
    title: String,
    destination: String,
    startDateIso: String,
    note: String,
    coverStyle: Int,
  ) {
    updateTrip(tripId) { trip ->
      trip.copy(
        title = title.trim(),
        destination = destination.trim(),
        startDateIso = startDateIso,
        note = note.trim(),
        coverStyle = coverStyle,
      )
    }
  }

  suspend fun deleteTrip(tripId: String) {
    updateAllTrips { list -> list.filterNot { it.id == tripId } }
  }

  suspend fun setTripCompleted(tripId: String, completed: Boolean) {
    updateTrip(tripId) { trip ->
      trip.copy(
        isCompleted = completed,
        completedAtIso = if (completed) DateUtils.toIso(LocalDate.now()) else "",
      )
    }
  }

  suspend fun updateTripReflection(
    tripId: String,
    reflectionTitle: String,
    reflection: String,
    highlights: String,
    rating: Int,
    photoPaths: List<String>? = null,
  ) {
    updateTrip(tripId) { trip ->
      trip.copy(
        reflectionTitle = reflectionTitle.trim(),
        reflection = reflection.trim(),
        highlights = highlights.trim(),
        rating = rating.coerceIn(1, 5),
        photoPaths = photoPaths ?: trip.photoPaths,
      )
    }
  }

  suspend fun addDay(tripId: String): Int {
    var newDayIndex = 0
    updateTrip(tripId) { trip ->
      val updatedDays = trip.days + TripDay(id = UUID.randomUUID().toString())
      newDayIndex = updatedDays.lastIndex
      trip.copy(days = updatedDays)
    }
    return newDayIndex
  }

  suspend fun deleteDay(tripId: String, dayId: String) {
    updateTrip(tripId) { trip ->
      if (trip.days.size <= 1) trip
      else trip.copy(days = trip.days.filterNot { it.id == dayId })
    }
  }

  suspend fun updateDayTitle(tripId: String, dayId: String, title: String) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id == dayId) day.copy(title = title.trim()) else day
        },
      )
    }
  }

  suspend fun upsertStop(tripId: String, dayId: String, stop: TripStop) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) {
            day
          } else {
            val exists = day.stops.any { it.id == stop.id }
            val updatedStops = if (exists) {
              day.stops.map { if (it.id == stop.id) stop else it }
            } else {
              day.stops + stop
            }
            day.copy(stops = updatedStops)
          }
        },
      )
    }
  }

  suspend fun deleteStop(tripId: String, dayId: String, stopId: String): Pair<TripStop, Int>? {
    var removed: Pair<TripStop, Int>? = null
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) {
            day
          } else {
            val idx = day.stops.indexOfFirst { it.id == stopId }
            if (idx >= 0) {
              removed = day.stops[idx] to idx
            }
            day.copy(stops = day.stops.filterNot { it.id == stopId })
          }
        },
      )
    }
    return removed
  }

  suspend fun restoreStopAt(tripId: String, dayId: String, stop: TripStop, index: Int) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) {
            day
          } else {
            val list = day.stops.toMutableList()
            val safeIdx = index.coerceIn(0, list.size)
            list.add(safeIdx, stop)
            day.copy(stops = list)
          }
        },
      )
    }
  }

  suspend fun moveStopToDay(
    tripId: String,
    fromDayId: String,
    toDayId: String,
    stopId: String,
  ): Boolean {
    if (fromDayId == toDayId) return false
    var moved = false
    updateTrip(tripId) { trip ->
      val sourceDay = trip.days.find { it.id == fromDayId } ?: return@updateTrip trip
      val targetStop = sourceDay.stops.find { it.id == stopId } ?: return@updateTrip trip
      moved = true
      trip.copy(
        days = trip.days.map { day ->
          when (day.id) {
            fromDayId -> day.copy(stops = day.stops.filterNot { it.id == stopId })
            toDayId -> day.copy(stops = day.stops + targetStop)
            else -> day
          }
        },
      )
    }
    return moved
  }

  suspend fun sortDayStopsByTime(tripId: String, dayId: String) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) day
          else day.copy(stops = day.stops.sortedBy { it.sortableMinutes() })
        },
      )
    }
  }

  suspend fun toggleStopVisited(tripId: String, dayId: String, stopId: String) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) day
          else day.copy(
            stops = day.stops.map { stop ->
              if (stop.id == stopId) stop.copy(isVisited = !stop.isVisited) else stop
            },
          )
        },
      )
    }
  }

  suspend fun moveStop(tripId: String, dayId: String, stopId: String, moveUp: Boolean) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) {
            day
          } else {
            val list = day.stops.toMutableList()
            val idx = list.indexOfFirst { it.id == stopId }
            val targetIdx = if (moveUp) idx - 1 else idx + 1
            if (idx in list.indices && targetIdx in list.indices) {
              val item = list.removeAt(idx)
              list.add(targetIdx, item)
            }
            day.copy(stops = list)
          }
        },
      )
    }
  }

  suspend fun updateStopTransport(
    tripId: String,
    dayId: String,
    stopId: String,
    mode: TransportMode,
    duration: String,
  ) {
    updateTrip(tripId) { trip ->
      trip.copy(
        days = trip.days.map { day ->
          if (day.id != dayId) day
          else day.copy(
            stops = day.stops.map { stop ->
              if (stop.id == stopId) {
                stop.copy(transportMode = mode, transportDuration = duration.trim())
              } else {
                stop
              }
            },
          )
        },
      )
    }
  }

  // ---- 行前物品打包清单 ----

  suspend fun addPackingItem(tripId: String, name: String, category: PackingCategory) {
    val clean = name.trim()
    if (clean.isEmpty()) return
    updateTrip(tripId) { trip ->
      trip.copy(
        packingList = trip.packingList + PackingItem(
          id = UUID.randomUUID().toString(),
          name = clean,
          category = category,
          isPacked = false,
        ),
      )
    }
  }

  suspend fun togglePackingItem(tripId: String, itemId: String) {
    updateTrip(tripId) { trip ->
      trip.copy(
        packingList = trip.packingList.map { item ->
          if (item.id == itemId) item.copy(isPacked = !item.isPacked) else item
        },
      )
    }
  }

  suspend fun deletePackingItem(tripId: String, itemId: String) {
    updateTrip(tripId) { trip ->
      trip.copy(packingList = trip.packingList.filterNot { it.id == itemId })
    }
  }

  suspend fun appendPackingPreset(tripId: String, preset: String) {
    val additions = when (preset) {
      "basic" -> defaultBasicPackingItems()
      "sun_photo" -> listOf(
        PackingItem(name = "高倍防晒霜", category = PackingCategory.TOILETRIES),
        PackingItem(name = "墨镜 / 遮阳帽", category = PackingCategory.CLOTHING),
        PackingItem(name = "晴雨折叠伞", category = PackingCategory.OTHER),
        PackingItem(name = "相机 & 备用电池", category = PackingCategory.ELECTRONICS),
        PackingItem(name = "自拍杆 / 三脚架", category = PackingCategory.ELECTRONICS),
      )
      else -> defaultBasicPackingItems()
    }
    updateTrip(tripId) { trip ->
      val existingNames = trip.packingList.map { it.name }.toSet()
      val fresh = additions.filterNot { it.name in existingNames }
      trip.copy(packingList = trip.packingList + fresh)
    }
  }

  private suspend fun updateTrip(tripId: String, transform: (Trip) -> Trip) {
    updateAllTrips { list ->
      list.map { trip ->
        if (trip.id == tripId) transform(trip).copy(updatedAtMillis = System.currentTimeMillis())
        else trip
      }
    }
  }

  private suspend fun updateAllTrips(transform: (List<Trip>) -> List<Trip>) {
    _trips.value = transform(_trips.value)
    persist()
  }

  private suspend fun persist() {
    val snapshot = WindTripStorage(
      version = 3,
      trips = _trips.value,
      settings = _settings.value,
    )
    withContext(Dispatchers.IO) {
      runCatching {
        val payload = json.encodeToString(snapshot)
        val tmpFile = File(storageFile.parentFile, "${storageFile.name}.tmp")
        tmpFile.writeText(payload, Charsets.UTF_8)
        if (storageFile.exists()) {
          storageFile.delete()
        }
        tmpFile.renameTo(storageFile)
      }
    }
  }

  private fun defaultBasicPackingItems(): List<PackingItem> = listOf(
    PackingItem(name = "身份证 / 驾驶证", category = PackingCategory.DOCUMENTS),
    PackingItem(name = "学生证 / 优惠证件", category = PackingCategory.DOCUMENTS),
    PackingItem(name = "充电宝 & 数据线", category = PackingCategory.ELECTRONICS),
    PackingItem(name = "耳机", category = PackingCategory.ELECTRONICS),
    PackingItem(name = "防风外套 & 舒适运动鞋", category = PackingCategory.CLOTHING),
    PackingItem(name = "换洗衣物", category = PackingCategory.CLOTHING),
    PackingItem(name = "护肤品小样 & 润唇膏", category = PackingCategory.TOILETRIES),
    PackingItem(name = "肠胃药 / 晕车贴 / 创可贴", category = PackingCategory.TOILETRIES),
    PackingItem(name = "纸巾 & 湿巾", category = PackingCategory.OTHER),
  )

  private fun createSampleDaliTrip(): Trip {
    val start = LocalDate.now().plusDays(7)
    val startDate = DateUtils.toIso(start)
    val day2Date = DateUtils.toIso(start.plusDays(1))
    val day3Date = DateUtils.toIso(start.plusDays(2))
    return Trip(
      title = "大理 · 去有风的地方",
      destination = "大理",
      startDateIso = startDate,
      note = "示例行程，已内置精准坐标、酒店订单卡与打包清单，点右上角可切换星夜流星等动态主题。",
      coverStyle = 1,
      packingList = defaultBasicPackingItems(),
      days = listOf(
        TripDay(
          title = "古城漫步与洱海日落",
          stops = listOf(
            TripStop(
              name = "大理站",
              category = StopCategory.TRANSIT,
              address = "云南省大理白族自治州大理市巍山路",
              time = "10:00",
              transportMode = TransportMode.TRAIN,
              transportDuration = "动车抵达",
              latitude = 25.5889,
              longitude = 100.2498,
              note = "出站后打车约 30 分钟前往大理古城",
            ),
            TripStop(
              name = "大理古城一隅清风民宿",
              category = StopCategory.HOTEL,
              address = "大理市大理古城南门一塔路附近",
              time = "11:00",
              transportMode = TransportMode.TAXI,
              transportDuration = "30分钟",
              budget = "320",
              latitude = 25.6914,
              longitude = 100.1636,
              checkInDate = startDate,
              checkOutDate = day2Date,
              roomType = "苍山观景大床房 · 含双早",
              bookingRef = "携程 #202705018821",
              hotelPhone = "0872-2666888",
              note = "前台可免费寄存行李，可修改为你实际预订的酒店信息",
            ),
            TripStop(
              name = "洱海生态廊道（才村码头）",
              category = StopCategory.SCENIC,
              address = "大理市才村码头洱海生态廊道",
              time = "15:00",
              transportMode = TransportMode.CYCLING,
              transportDuration = "20分钟",
              budget = "40",
              latitude = 25.7166,
              longitude = 100.1972,
              note = "租一辆单车沿生态廊道慢慢骑，吹风看苍山洱海",
            ),
            TripStop(
              name = "北门菜市场菌子火锅",
              category = StopCategory.FOOD,
              address = "大理古城北门附近",
              time = "18:30",
              transportMode = TransportMode.WALKING,
              transportDuration = "15分钟",
              budget = "140",
              note = "逛完古城顺路吃一顿地道云南菜",
            ),
          ),
        ),
        TripDay(
          title = "喜洲稻田与双廊听风",
          stops = listOf(
            TripStop(
              name = "喜洲古镇转角楼",
              category = StopCategory.SCENIC,
              address = "大理市喜洲镇市上街",
              time = "09:30",
              transportMode = TransportMode.DRIVING,
              transportDuration = "35分钟",
              budget = "30",
              latitude = 25.8513,
              longitude = 100.1340,
              note = "拍稻田麦浪，买一份刚出炉的鲜花饼和喜洲粑粑",
            ),
            TripStop(
              name = "双廊古镇南诏风情岛",
              category = StopCategory.SCENIC,
              address = "大理市双廊镇",
              time = "14:00",
              transportMode = TransportMode.DRIVING,
              transportDuration = "40分钟",
              budget = "50",
              latitude = 25.9102,
              longitude = 100.1924,
              note = "临海咖啡馆坐一会儿，看阳光洒在湖面上",
            ),
            TripStop(
              name = "双廊海景慢居酒店",
              category = StopCategory.HOTEL,
              address = "大理市双廊镇大建旁村",
              time = "17:30",
              transportMode = TransportMode.WALKING,
              transportDuration = "10分钟",
              budget = "480",
              latitude = 25.9082,
              longitude = 100.1971,
              checkInDate = day2Date,
              checkOutDate = day3Date,
              roomType = "一线临海露台房 · 含下午茶",
              bookingRef = "美团 #99104277",
              note = "傍晚在露台看洱海晚霞与星空",
            ),
          ),
        ),
        TripDay(
          title = "有风小院与温柔返程",
          stops = listOf(
            TripStop(
              name = "凤阳邑茶马古道",
              category = StopCategory.SCENIC,
              address = "大理市太和街道凤阳邑村",
              time = "10:00",
              transportMode = TransportMode.TAXI,
              transportDuration = "45分钟",
              latitude = 25.6358,
              longitude = 100.1942,
              note = "电视剧《去有风的地方》取景地，安静又有烟火气",
            ),
            TripStop(
              name = "大理凤仪机场",
              category = StopCategory.TRANSIT,
              address = "大理市凤仪镇机场路",
              time = "16:00",
              transportMode = TransportMode.TAXI,
              transportDuration = "35分钟",
              latitude = 25.6494,
              longitude = 100.3194,
              note = "提前 1.5 小时到达办理值机",
            ),
          ),
        ),
      ),
    )
  }
}
