package com.windtrip.app.data

import com.windtrip.app.model.DateUtils
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.model.Trip
import com.windtrip.app.model.TripDay
import com.windtrip.app.model.TripStop
import java.time.LocalDate
import java.util.UUID

/**
 * 本地离线 AI 行程文本解析器：
 * 支持直接粘贴 豆包 / ChatGPT / DeepSeek / 小红书 等生成的自然语言攻略，自动拆分为每日日程卡片。
 */
object AiItineraryParser {
  val SAMPLE_AI_TEXT = """
    成都3日慢游攻略
    Day 1：熊猫基地与锦里夜色
    - 08:30 成都大熊猫繁育研究基地（地铁35分钟，门票¥55）：早点去能看到活跃的大熊猫吃竹子
    - 12:30 建设巷小吃街（打车20分钟，人均¥60）：尝尝烤苕皮、蛋烘糕和冰粉
    - 15:00 人民公园鹤鸣茶社（地铁25分钟，¥38）：喝一杯盖碗茶感受老成都慢生活
    - 18:30 宽窄巷子（步行15分钟）：青砖黛瓦很适合傍晚拍照
    - 20:30 住：春熙路太古里全季酒店（打车15分钟，¥380）：位置方便，下楼就是美食圈

    Day 2：文殊院、太古里与九眼桥
    - 09:30 文殊院（地铁20分钟）：红墙拍照超出片，顺路买宫廷糕点
    - 13:00 春熙路太古里（地铁15分钟，人均¥120）：逛逛方所书店和爬墙熊猫
    - 19:00 九眼桥安顺廊桥（打车15分钟）：看锦江夜景吹晚风

    Day 3：都江堰一日与返程
    - 09:00 犀浦站乘城际动车前往都江堰（高铁30分钟，¥10）
    - 10:00 都江堰景区（打车15分钟，门票¥80）：看鱼嘴分水堤和南桥蓝眼泪
    - 17:30 成都东站返程（高铁40分钟）
  """.trimIndent()

  private val dayHeaderRegex = Regex(
    """^(?:第\s*([0-9一二三四五六七八九十两]+)\s*[天日]|(?:Day|DAY|D)\s*(\d+))(?:\s*[:：\-—·|/]\s*(.*))?$""",
    RegexOption.IGNORE_CASE,
  )

  private val timeRegex = Regex("""(\d{1,2}[:：]\d{2})(?:\s*[-~～至]\s*\d{1,2}[:：]\d{2})?""")
  private val periodTimeMap = listOf(
    "清晨" to "07:30",
    "早上" to "08:30",
    "上午" to "09:30",
    "中午" to "12:00",
    "午后" to "13:30",
    "下午" to "14:30",
    "傍晚" to "17:30",
    "晚上" to "19:30",
    "夜晚" to "20:00",
  )

  private val budgetRegex = Regex("""(?:[¥￥]\s*(\d+(?:\.\d+)?)|(?:人均|门票|约|预算|费用)\s*[¥￥]?\s*(\d+(?:\.\d+)?)\s*元?|(\d+)\s*元)""")

  private val transportDurationRegex = Regex(
    """(步行|走路|公交|地铁|乘地铁|打车|网约车|出租车|自驾|开车|骑行|骑车|电瓶车|高铁|动车|火车|城际)(?:约|大概|耗时|需)?\s*(\d+\s*(?:分钟|小时|h|min|公里|km)?)?""",
  )

  private val ignoreLineKeywords = listOf(
    "希望这份攻略", "祝你旅途愉快", "温馨提示", "注意事项", "小贴士", "tips", "总结",
  )

  fun parseToTrip(
    rawText: String,
    overrideTitle: String = "",
    overrideDestination: String = "",
    startDateIso: String = DateUtils.toIso(LocalDate.now().plusDays(3)),
    coverStyle: Int = 0,
  ): Trip? {
    val lines = rawText.lines()
      .map { cleanMarkdownLine(it) }
      .filter { it.isNotBlank() }

    if (lines.isEmpty()) return null

    var inferredTitle = ""
    val days = mutableListOf<MutableDay>()
    var currentDay: MutableDay? = null

    for (line in lines) {
      val lower = line.lowercase()
      if (ignoreLineKeywords.any { lower.startsWith(it) }) continue

      val dayMatch = dayHeaderRegex.find(line)
      if (dayMatch != null) {
        val dayTheme = dayMatch.groupValues.getOrNull(3).orEmpty().trim()
        currentDay = MutableDay(title = dayTheme)
        days += currentDay
        continue
      }

      // 第一天出现前的短标题行当作行程标题
      if (currentDay == null) {
        if (inferredTitle.isEmpty() && line.length <= 28 && !timeRegex.containsMatchIn(line)) {
          inferredTitle = line.trimEnd('：', ':')
          continue
        } else {
          currentDay = MutableDay(title = "")
          days += currentDay
        }
      }

      val stop = parseLineToStop(line)
      if (stop != null) {
        currentDay.stops += stop
      }
    }

    val nonEmptyDays = days.filter { it.stops.isNotEmpty() || it.title.isNotEmpty() }
    if (nonEmptyDays.isEmpty()) return null

    val finalDest = overrideDestination.trim().ifEmpty {
      inferDestination(inferredTitle, rawText)
    }
    val finalTitle = overrideTitle.trim().ifEmpty {
      inferredTitle.ifEmpty {
        if (finalDest.isNotEmpty()) "$finalDest · ${nonEmptyDays.size}日游" else "AI 导入行程"
      }
    }

    return Trip(
      id = UUID.randomUUID().toString(),
      title = finalTitle,
      destination = finalDest,
      startDateIso = startDateIso,
      note = "由 AI 攻略文本一键解析生成，可自由编辑或点任意站点跳转导航。",
      coverStyle = coverStyle,
      days = nonEmptyDays.map {
        TripDay(
          id = UUID.randomUUID().toString(),
          title = it.title,
          stops = it.stops,
        )
      },
      updatedAtMillis = System.currentTimeMillis(),
    )
  }

  private fun parseLineToStop(rawLine: String): TripStop? {
    var working = rawLine.trim()
    if (working.length < 2) return null

    // 提取时间
    var extractedTime = ""
    val timeMatch = timeRegex.find(working)
    if (timeMatch != null) {
      extractedTime = timeMatch.groupValues[1].replace('：', ':')
      working = working.removeRange(timeMatch.range).trim()
    } else {
      for ((kw, defaultClock) in periodTimeMap) {
        if (working.startsWith(kw)) {
          extractedTime = defaultClock
          working = working.removePrefix(kw).trimStart(':', '：', '-', '—', ' ', '·')
          break
        }
      }
    }

    // 提取预算
    var extractedBudget = ""
    val budgetMatch = budgetRegex.find(working)
    if (budgetMatch != null) {
      extractedBudget = budgetMatch.groupValues.drop(1).firstOrNull { it.isNotBlank() }.orEmpty()
    }

    // 提取交通方式与预计耗时
    var mode = TransportMode.TAXI
    var duration = ""
    val transMatch = transportDurationRegex.find(working)
    if (transMatch != null) {
      val modeWord = transMatch.groupValues[1]
      val durWord = transMatch.groupValues[2].trim()
      mode = mapTransportMode(modeWord)
      duration = durWord
    }

    // 自动判断分类
    val category = inferCategory(rawLine)

    // 清理前缀如「住：」「入住：」「午餐：」「前往：」
    working = working.replace(
      Regex("""^(?:住|入住|住宿|酒店|早餐|午餐|晚餐|美食|景点|游玩|前往|出发|乘车|交通)\s*[:：\-—]\s*"""),
      "",
    ).trim()

    // 拆分地点名称与备注
    var namePart = working
    var notePart = ""

    // 先按冒号/破折号拆出备注
    val colonIdx = listOf(working.indexOf('：'), working.indexOf(':'), working.indexOf('—'))
      .filter { it in 2..28 }
      .minOrNull()
    if (colonIdx != null) {
      namePart = working.substring(0, colonIdx).trim()
      notePart = working.substring(colonIdx + 1).trim()
    }

    // 把括号里的交通/门票补充信息移到备注，保留干净的地点名称便于地图导航
    val parenRegex = Regex("""[（(]([^）)]+)[）)]""")
    val parenContents = parenRegex.findAll(namePart).map { it.groupValues[1].trim() }.toList()
    if (parenContents.isNotEmpty()) {
      val stripped = namePart.replace(parenRegex, "").trim()
      if (stripped.length >= 2) {
        namePart = stripped
        val extra = parenContents.joinToString(" · ")
        notePart = if (notePart.isEmpty()) extra else "$extra；$notePart"
      }
    }

    // 若地点名仍然过长，按逗号截断后半段为备注
    val commaIdx = listOf(namePart.indexOf('，'), namePart.indexOf(',')).filter { it in 2..22 }.minOrNull()
    if (commaIdx != null) {
      val extra = namePart.substring(commaIdx + 1).trim()
      namePart = namePart.substring(0, commaIdx).trim()
      notePart = if (notePart.isEmpty()) extra else "$extra；$notePart"
    }

    namePart = namePart.trim(' ', '-', '—', '·', '。', '，', ',')
    if (namePart.isEmpty()) return null

    return TripStop(
      id = UUID.randomUUID().toString(),
      name = namePart,
      category = category,
      time = extractedTime.ifEmpty { defaultTimeForCategory(category) },
      transportMode = mode,
      transportDuration = duration,
      budget = extractedBudget,
      note = notePart,
    )
  }

  private fun cleanMarkdownLine(line: String): String {
    return line
      .trim()
      .replace(Regex("""^#+\s*"""), "")
      .replace(Regex("""^[-*•·▪︎✅📍🏨🏞️🍜🚄🚕🚶]+\s*"""), "")
      .replace(Regex("""^\d+[.、]\s+(?!\d{2})"""), "")
      .replace("**", "")
      .replace("__", "")
      .replace("`", "")
      .trim()
  }

  private fun inferCategory(text: String): StopCategory {
    val hotelWords = listOf("酒店", "民宿", "客栈", "青旅", "度假村", "入住", "住宿", "住：", "住:")
    val foodWords = listOf("早餐", "午餐", "晚餐", "夜宵", "美食", "小吃", "火锅", "餐厅", "饭店", "茶社", "咖啡", "烧烤", "菜市场")
    val transitWords = listOf("机场", "航班", "高铁", "动车", "火车站", "东站", "南站", "北站", "西站", "返程", "抵达", "乘城际")
    return when {
      hotelWords.any { text.contains(it) } -> StopCategory.HOTEL
      foodWords.any { text.contains(it) } -> StopCategory.FOOD
      transitWords.any { text.contains(it) } -> StopCategory.TRANSIT
      else -> StopCategory.SCENIC
    }
  }

  private fun mapTransportMode(word: String): TransportMode = when {
    word.contains("步") || word.contains("走") -> TransportMode.WALKING
    word.contains("地铁") || word.contains("公交") -> TransportMode.TRANSIT
    word.contains("打车") || word.contains("出租") || word.contains("网约") -> TransportMode.TAXI
    word.contains("自驾") || word.contains("开车") -> TransportMode.DRIVING
    word.contains("骑") || word.contains("电瓶") -> TransportMode.CYCLING
    word.contains("高铁") || word.contains("动车") || word.contains("火车") || word.contains("城际") -> TransportMode.TRAIN
    else -> TransportMode.TAXI
  }

  private fun defaultTimeForCategory(category: StopCategory): String = when (category) {
    StopCategory.HOTEL -> "18:00"
    StopCategory.FOOD -> "12:30"
    StopCategory.TRANSIT -> "09:00"
    else -> "10:00"
  }

  private fun inferDestination(title: String, fullText: String): String {
    val popularCities = listOf(
      "大理", "丽江", "昆明", "西双版纳", "香格里拉", "成都", "重庆", "西安", "北京", "上海",
      "杭州", "苏州", "南京", "厦门", "青岛", "三亚", "桂林", "长沙", "武汉", "广州", "深圳",
      "珠海", "威海", "烟台", "泉州", "福州", "扬州", "洛阳", "敦煌", "拉萨", "林芝", "新疆",
      "伊犁", "喀什", "哈尔滨", "延吉", "长白山", "香港", "澳门", "台北", "东京", "大阪", "京都",
    )
    popularCities.firstOrNull { title.contains(it) }?.let { return it }
    popularCities.firstOrNull { fullText.contains(it) }?.let { return it }
    return ""
  }

  private data class MutableDay(
    val title: String,
    val stops: MutableList<TripStop> = mutableListOf(),
  )
}
