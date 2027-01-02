package com.windtrip.app.navigation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.windtrip.app.model.PreferredMapApp
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.TripStop
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object MapNavigationHelper {
  const val AMAP_PACKAGE = "com.autonavi.minimap"
  const val BAIDU_PACKAGE = "com.baidu.BaiduMap"
  private const val APP_NAME = "去有风的地方"

  fun isAmapInstalled(context: Context): Boolean = isPackageInstalled(context, AMAP_PACKAGE)

  fun isBaiduInstalled(context: Context): Boolean = isPackageInstalled(context, BAIDU_PACKAGE)

  private fun isPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
          packageName,
          PackageManager.PackageInfoFlags.of(0L),
        )
      } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(packageName, 0)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  /**
   * 组合出更精准的地图搜索/导航关键词：
   * 1. 若用户填写了详细地址，优先保留「地址 + 地点名」（若地址已包含名称则不重复）。
   * 2. 若未填地址且目的地城市名不在地点名里，自动补上目的地城市前缀，避免异地重名搜偏。
   */
  fun buildDestinationQuery(stop: TripStop, tripDestination: String): String {
    val cleanName = stop.name.trim()
    val cleanAddress = stop.address.trim()
    val cleanCity = tripDestination.trim()

    if (cleanAddress.isNotEmpty()) {
      return when {
        cleanName.isEmpty() -> cleanAddress
        cleanAddress.contains(cleanName, ignoreCase = true) -> cleanAddress
        cleanName.contains(cleanAddress, ignoreCase = true) -> cleanName
        else -> "$cleanAddress $cleanName"
      }
    }

    if (cleanCity.isNotEmpty() && !cleanName.contains(cleanCity, ignoreCase = true)) {
      return "$cleanCity $cleanName"
    }
    return cleanName
  }

  /**
   * 高德路径规划 URI：若已补全 GCJ-02 精准经纬度，直接传入 dlat & dlon 实现 100% 精确定位。
   */
  fun buildAmapRouteUri(
    query: String,
    mode: TransportMode,
    latitude: Double? = null,
    longitude: Double? = null,
  ): String {
    val encodedName = encode(query)
    val encodedApp = encode(APP_NAME)
    val coordPart = if (latitude != null && longitude != null) {
      "&dlat=$latitude&dlon=$longitude"
    } else {
      ""
    }
    return "androidamap://route/plan/?sourceApplication=$encodedApp$coordPart&dname=$encodedName&dev=0&t=${mode.amapRouteType}"
  }

  fun buildAmapPoiUri(query: String): String {
    val encodedQuery = encode(query)
    val encodedApp = encode(APP_NAME)
    return "androidamap://poi?sourceApplication=$encodedApp&keywords=$encodedQuery&dev=0"
  }

  fun buildAmapWebUri(query: String, latitude: Double? = null, longitude: Double? = null): String {
    return if (latitude != null && longitude != null) {
      "https://uri.amap.com/marker?position=$longitude,$latitude&name=${encode(query)}"
    } else {
      "https://uri.amap.com/search?keyword=${encode(query)}"
    }
  }

  /**
   * 百度路径规划 URI：若已补全 GCJ-02 经纬度，配合 coord_type=gcj02 自动零偏差转换。
   */
  fun buildBaiduRouteUri(
    query: String,
    mode: TransportMode,
    latitude: Double? = null,
    longitude: Double? = null,
  ): String {
    val destinationParam = if (latitude != null && longitude != null) {
      "name:${encode(query)}|latlng:$latitude,$longitude"
    } else {
      encode(query)
    }
    return "baidumap://map/direction?destination=$destinationParam&mode=${mode.baiduRouteMode}&coord_type=gcj02&src=andr.windtrip.app"
  }

  fun buildBaiduPoiUri(query: String): String {
    val encodedQuery = encode(query)
    return "baidumap://map/place/search?query=$encodedQuery&src=andr.windtrip.app"
  }

  fun buildBaiduWebUri(query: String): String {
    return "https://api.map.baidu.com/geocoder?address=${encode(query)}&output=html&src=windtrip"
  }

  fun openAmapRoute(
    context: Context,
    query: String,
    mode: TransportMode,
    latitude: Double? = null,
    longitude: Double? = null,
  ) {
    if (isAmapInstalled(context)) {
      val opened = launchUri(context, buildAmapRouteUri(query, mode, latitude, longitude), AMAP_PACKAGE)
      if (!opened) {
        launchUri(context, buildAmapPoiUri(query), AMAP_PACKAGE)
      }
    } else {
      Toast.makeText(context, "未检测到高德地图，正在打开高德网页版", Toast.LENGTH_SHORT).show()
      launchUri(context, buildAmapWebUri(query, latitude, longitude))
    }
  }

  fun openAmapPoi(context: Context, query: String) {
    if (isAmapInstalled(context)) {
      launchUri(context, buildAmapPoiUri(query), AMAP_PACKAGE)
    } else {
      Toast.makeText(context, "未检测到高德地图，正在打开高德网页版", Toast.LENGTH_SHORT).show()
      launchUri(context, buildAmapWebUri(query))
    }
  }

  fun openBaiduRoute(
    context: Context,
    query: String,
    mode: TransportMode,
    latitude: Double? = null,
    longitude: Double? = null,
  ) {
    if (isBaiduInstalled(context)) {
      val opened = launchUri(context, buildBaiduRouteUri(query, mode, latitude, longitude), BAIDU_PACKAGE)
      if (!opened) {
        launchUri(context, buildBaiduPoiUri(query), BAIDU_PACKAGE)
      }
    } else {
      Toast.makeText(context, "未检测到百度地图，正在打开百度网页版", Toast.LENGTH_SHORT).show()
      launchUri(context, buildBaiduWebUri(query))
    }
  }

  fun openBaiduPoi(context: Context, query: String) {
    if (isBaiduInstalled(context)) {
      launchUri(context, buildBaiduPoiUri(query), BAIDU_PACKAGE)
    } else {
      Toast.makeText(context, "未检测到百度地图，正在打开百度网页版", Toast.LENGTH_SHORT).show()
      launchUri(context, buildBaiduWebUri(query))
    }
  }

  fun dialPhone(context: Context, phone: String) {
    val clean = phone.trim()
    if (clean.isEmpty()) return
    val ok = launchUri(context, "tel:$clean")
    if (!ok) {
      copyAddress(context, clean)
    }
  }

  fun copyAddress(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("旅行地点", text))
    Toast.makeText(context, "已复制：$text", Toast.LENGTH_SHORT).show()
  }

  /**
   * 按用户的「默认导航地图」偏好执行智能跳转：
   * 若已设高德或百度为默认，轻点 1 秒直达导航；否则回调弹出完整地图选择面板。
   */
  fun navigateWithPreference(
    context: Context,
    stop: TripStop,
    tripDestination: String,
    preferred: PreferredMapApp,
    onOpenChooser: () -> Unit,
  ) {
    val query = buildDestinationQuery(stop, tripDestination)
    when (preferred) {
      PreferredMapApp.AMAP -> {
        Toast.makeText(context, "正在用高德地图导航（长按可切换地图）", Toast.LENGTH_SHORT).show()
        openAmapRoute(context, query, stop.transportMode, stop.latitude, stop.longitude)
      }
      PreferredMapApp.BAIDU -> {
        Toast.makeText(context, "正在用百度地图导航（长按可切换地图）", Toast.LENGTH_SHORT).show()
        openBaiduRoute(context, query, stop.transportMode, stop.latitude, stop.longitude)
      }
      PreferredMapApp.ASK -> onOpenChooser()
    }
  }

  private fun launchUri(context: Context, uriString: String, targetPackage: String? = null): Boolean {
    return try {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (targetPackage != null) {
          setPackage(targetPackage)
        }
      }
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  private fun encode(value: String): String {
    return URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")
  }
}
