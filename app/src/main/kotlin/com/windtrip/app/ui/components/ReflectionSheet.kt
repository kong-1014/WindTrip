package com.windtrip.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.windtrip.app.model.Trip
import com.windtrip.app.ui.theme.WindColors

/**
 * 旅游心得与感悟手账编辑弹窗（用于已完成的历史旅程）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripReflectionSheet(
  trip: Trip,
  onDismiss: () -> Unit,
  onSave: (reflectionTitle: String, reflection: String, highlights: String, rating: Int) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val tokens = WindColors

  var rating by remember { mutableIntStateOf(trip.rating.coerceIn(1, 5)) }
  var reflectionTitle by remember { mutableStateOf(trip.reflectionTitle) }
  var highlights by remember { mutableStateOf(trip.highlights) }
  var reflection by remember { mutableStateOf(trip.reflection) }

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
          color = tokens.hotelSoft,
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = tokens.hotelAccent)
          }
        }
        Column {
          Text("旅途心得与感悟", style = MaterialTheme.typography.headlineSmall, color = tokens.textPrimary)
          Text(
            text = "为「${trip.title}」留下属于此刻的回忆",
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary,
          )
        }
      }

      // 记忆星级评分
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = tokens.surfaceSoft,
        border = BorderStroke(1.dp, tokens.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("旅途心动指数", style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (star in 1..5) {
              Icon(
                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = "${star}星",
                tint = if (star <= rating) Color(0xFFF5A623) else tokens.textMuted,
                modifier = Modifier
                  .size(28.dp)
                  .clickable { rating = star },
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = reflectionTitle,
        onValueChange = { reflectionTitle = it },
        label = { Text("一句话心情标题（选填）") },
        placeholder = { Text("例如：风吹过洱海，慢下来的三天很治愈", color = tokens.textMuted) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = highlights,
        onValueChange = { highlights = it },
        label = { Text("最难忘的瞬间 / 踩坑避雷（选填）") },
        placeholder = { Text("例如：才村码头的日落、喜洲刚出炉的鲜花饼超赞", color = tokens.textMuted) },
        maxLines = 3,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = reflection,
        onValueChange = { reflection = it },
        label = { Text("旅游心得感悟（自由记录心情与故事）") },
        placeholder = { Text("写下旅途中遇到的人、看到的风景，或者给以后自己的小提示……", color = tokens.textMuted) },
        minLines = 4,
        maxLines = 8,
        shape = RoundedCornerShape(16.dp),
        colors = windFieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(2.dp))

      Button(
        onClick = {
          onSave(reflectionTitle, reflection, highlights, rating)
          onDismiss()
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
      ) {
        Text("保存旅途感悟", style = MaterialTheme.typography.titleSmall)
      }
    }
  }
}
