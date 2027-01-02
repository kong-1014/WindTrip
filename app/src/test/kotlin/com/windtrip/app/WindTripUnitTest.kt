package com.windtrip.app

import com.windtrip.app.data.AiItineraryParser
import com.windtrip.app.data.TripShareHelper
import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.TripStop
import com.windtrip.app.model.TripTimePhase
import com.windtrip.app.navigation.MapNavigationHelper
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WindTripUnitTest {

  @Test
  fun destinationQuery_prependsCityWhenAddressEmpty() {
    val stop = TripStop(name = "喜洲古镇", category = StopCategory.SCENIC)
    assertEquals("大理 喜洲古镇", MapNavigationHelper.buildDestinationQuery(stop, "大理"))
  }

  @Test
  fun destinationQuery_doesNotDuplicateCity() {
    val stop = TripStop(name = "大理古城南门", category = StopCategory.HOTEL)
    assertEquals("大理古城南门", MapNavigationHelper.buildDestinationQuery(stop, "大理"))
  }

  @Test
  fun mapUris_includePreciseCoordinatesWhenPresent() {
    val amapCoord = MapNavigationHelper.buildAmapRouteUri(
      query = "喜洲古镇",
      mode = TransportMode.DRIVING,
      latitude = 25.8513,
      longitude = 100.1340,
    )
    val baiduCoord = MapNavigationHelper.buildBaiduRouteUri(
      query = "喜洲古镇",
      mode = TransportMode.WALKING,
      latitude = 25.8513,
      longitude = 100.1340,
    )
    assertTrue(amapCoord.contains("dlat=25.8513&dlon=100.134"))
    assertTrue(amapCoord.contains("&t=0"))
    assertTrue(baiduCoord.contains("latlng:25.8513,100.134"))
    assertTrue(baiduCoord.contains("mode=walking"))
    assertTrue(baiduCoord.contains("coord_type=gcj02"))
  }

  @Test
  fun aiItineraryParser_parsesSampleMultiDayText() {
    val trip = AiItineraryParser.parseToTrip(AiItineraryParser.SAMPLE_AI_TEXT)
    assertNotNull(trip)
    assertEquals("成都", trip!!.destination)
    assertEquals(3, trip.days.size)
    assertTrue(trip.totalStops >= 9)
    assertTrue(trip.hotelCount >= 1)
    assertEquals(TransportMode.TRANSIT, trip.days[0].stops[0].transportMode)
  }

  @Test
  fun tripShareHelper_roundTripsBundleAndIncludesReflection() {
    val parsed = AiItineraryParser.parseToTrip(AiItineraryParser.SAMPLE_AI_TEXT)!!
      .copy(
        isCompleted = true,
        reflectionTitle = "成都慢生活很巴适",
        reflection = "喝茶看熊猫吃火锅，三天完全不想回家。",
        highlights = "鹤鸣茶社盖碗茶",
        rating = 5,
      )
    val readable = TripShareHelper.formatReadableItinerary(parsed)
    assertTrue(readable.contains("旅途心得感悟"))
    assertTrue(readable.contains("成都慢生活很巴适"))

    val bundle = TripShareHelper.encodeTripBundle(parsed)
    val decoded = TripShareHelper.decodeTripBundle(bundle)
    assertNotNull(decoded)
    assertEquals(parsed.title, decoded!!.title)
    assertEquals(parsed.days.size, decoded.days.size)
    assertEquals(parsed.reflection, decoded.reflection)
    assertTrue(decoded.isCompleted)
  }

  @Test
  fun tripTimelineStatus_computesUpcomingOngoingAndEnded() {
    val today = LocalDate.of(2027, 5, 2)
    val upcoming = DateUtils.computeTripStatus("2027-05-07", 3, today)
    assertEquals(TripTimePhase.UPCOMING, upcoming.phase)
    assertEquals("还有 5 天出发", upcoming.badgeText)

    val ongoing = DateUtils.computeTripStatus("2027-05-01", 3, today)
    assertEquals(TripTimePhase.ONGOING, ongoing.phase)
    assertEquals("旅途中 · Day 2", ongoing.badgeText)

    val ended = DateUtils.computeTripStatus("2027-04-25", 3, today)
    assertEquals(TripTimePhase.ENDED, ended.phase)
  }

  @Test
  fun stopSortableMinutes_ordersChronologically() {
    val stops = listOf(
      TripStop(name = "晚餐", time = "19:30"),
      TripStop(name = "全天", time = "全天"),
      TripStop(name = "早茶", time = "08:30"),
      TripStop(name = "午后", time = "14:00"),
    ).sortedBy { it.sortableMinutes() }
    assertEquals(listOf("早茶", "午后", "晚餐", "全天"), stops.map { it.name })
  }

  @Test
  fun dateRangeFormatting_isCleanAndAccurate() {
    assertEquals("2027.05.01 - 05.03 · 3天", DateUtils.formatDateRange("2027-05-01", 3))
    assertEquals("2027.05.01 · 1天", DateUtils.formatDateRange("2027-05-01", 1))
    assertEquals("5月2日", DateUtils.formatDayChipDate("2027-05-01", 1))
  }
}
