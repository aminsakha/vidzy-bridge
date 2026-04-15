package ir.kidzyland.story.view.activity.api_log.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.story.view.activity.api_log.ui.model.ApiLogRowModel

@Composable
fun ApiLogRow(data: ApiLogRowModel, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.Top,
                modifier =
                    Modifier.fillMaxWidth()
                        .height(IntrinsicSize.Max)
                        .background(getBackgroundColor(data.isSuccessful))
                        .padding(horizontal = 8.dp, vertical = 12.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxHeight().padding(end = 8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = data.statusCode.toString(),
                            color = Color.Black,
                            style =
                                TextStyle(
                                    textDirection = TextDirection.Ltr,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                ),
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text(
                            text = data.method,
                            color = Color.Black,
                            style =
                                TextStyle(
                                    textDirection = TextDirection.Ltr,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                ),
                            modifier = Modifier,
                        )
                    }
                    Text(
                        text = data.time,
                        color = Color.DarkGray,
                        style = TextStyle(textDirection = TextDirection.Ltr, fontSize = 12.sp),
                        modifier = Modifier,
                    )
                }

                Text(
                    text = data.url,
                    color = Color.Black,
                    style = TextStyle(textDirection = TextDirection.Ltr, fontSize = 12.sp),
                    modifier = Modifier,
                )
            }
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .height(1.dp)
                        .background(getStatusColor(data.isSuccessful))
            )
        }
    }
}

@Composable
private fun getStatusColor(isSuccessful: Boolean): Color {
    return if (isSuccessful) Color(0xFF4CAF50) else Color(0xFFF44336)
}

@Composable
private fun getBackgroundColor(isSuccessful: Boolean): Color {
    return if (isSuccessful) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
}
