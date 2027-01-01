package com.windtrip.app.navigation

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class AmapPoiCandidate(
  val name: String,
  val address: String,
  val district: String,
  val latitude: Double,
  val longitude: Double,
) {
  val fullAddress: String
    get() = when {
      address.isBlank() -> district
      district.isBlank() -> address
      address.startsWith(district) -> address
      else -> "$district$address"
    }
}

sealed interface AmapSearchResult {
  data class Success(val items: List<AmapPoiCandidate>) : AmapSearchResult
  data class Error(val message: String) : AmapSearchResult
}

/**
 * 免费高德开放平台 Web 服务地点检索（POI Search）：
 * 根据关键词 + 目的地城市自动补全精准地址与 GCJ-02 经纬度，避免异地重名导航偏掉。
 */
object AmapPoiSearchHelper {
  private val json = Json { ignoreUnknownKeys = true }

  suspend fun searchPois(
    apiKey: String,
    keyword: String,
    city: String = "",
  ): AmapSearchResult = withContext(Dispatchers.IO) {
    val cleanKey = apiKey.trim()
    val cleanKeyword = keyword.trim()
    if (cleanKey.isEmpty()) {
      return@withContext AmapSearchResult.Error("尚未填写高德 Web 服务 Key，请先点击下方配置免费 Key")
    }
    if (cleanKeyword.isEmpty()) {
      return@withContext AmapSearchResult.Error("请先输入景点或酒店名称")
    }

    runCatching {
      val encodedKey = URLEncoder.encode(cleanKey, StandardCharsets.UTF_8.name())
      val encodedKw = URLEncoder.encode(cleanKeyword, StandardCharsets.UTF_8.name())
      val cityParam = if (city.isNotBlank()) {
        "&city=${URLEncoder.encode(city.trim(), StandardCharsets.UTF_8.name())}&citylimit=false"
      } else {
        ""
      }
      val urlStr = "https://restapi.amap.com/v3/place/text?key=$encodedKey&keywords=$encodedKw$cityParam&offset=8&page=1&extensions=base"
      val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 8000
        readTimeout = 8000
      }

      val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      conn.disconnect()

      val root = json.parseToJsonElement(body).jsonObject
      val status = root["status"]?.jsonPrimitive?.content ?: "0"
      if (status != "1") {
        val info = root["info"]?.jsonPrimitive?.content ?: "请求失败"
        return@withContext AmapSearchResult.Error("高德接口返回：$info（请确认使用「Web服务」类型 Key）")
      }

      val pois = root["pois"]?.jsonArray.orEmpty().mapNotNull { element ->
        val obj = element.jsonObject
        val name = obj["name"]?.jsonPrimitive?.content.orEmpty()
        val location = obj["location"]?.jsonPrimitive?.content.orEmpty()
        val parts = location.split(",")
        val lng = parts.getOrNull(0)?.toDoubleOrNull()
        val lat = parts.getOrNull(1)?.toDoubleOrNull()
        if (name.isBlank() || lat == null || lng == null) return@mapNotNull null

        val cityName = obj["cityname"]?.jsonPrimitive?.content.orEmpty()
        val adName = obj["adname"]?.jsonPrimitive?.content.orEmpty()
        val rawAddr = obj["address"]?.let {
          runCatching { it.jsonPrimitive.content }.getOrDefault("")
        }.orEmpty()
        val district = listOf(cityName, adName).filter { it.isNotBlank() }.distinct().joinToString("")

        AmapPoiCandidate(
          name = name,
          address = rawAddr,
          district = district,
          latitude = lat,
          longitude = lng,
        )
      }

      if (pois.isEmpty()) {
        AmapSearchResult.Error("没有找到「$cleanKeyword」相关地点，试试换个关键词")
      } else {
        AmapSearchResult.Success(pois)
      }
    }.getOrElse { ex ->
      AmapSearchResult.Error("网络连接失败：${ex.localizedMessage ?: "请检查手机网络"}")
    }
  }
}
