package com.bengalbytes.calpro.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.bengalbytes.calpro.MainActivity
import com.bengalbytes.calpro.database.CalProDatabase
import kotlinx.coroutines.flow.firstOrNull

class ToDoTasksWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ToDoTasksWidget()
}

class ToDoTasksWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = CalProDatabase.getInstance(context)
        val openTasks = db.taskDao().getOpenTasks().firstOrNull() ?: emptyList()

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .padding(14.dp)
                        .clickable(actionStartActivity<MainActivity>())
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cal Pro • Farm Tasks (${openTasks.size})",
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlanceTheme.colors.primary
                            )
                        )
                    }

                    Spacer(GlanceModifier.height(8.dp))

                    if (openTasks.isEmpty()) {
                        Text(
                            text = "All farm operations completed! 🎉",
                            style = TextStyle(fontSize = 13.sp, color = GlanceTheme.colors.onSurfaceVariant)
                        )
                    } else {
                        openTasks.take(3).forEach { task ->
                            val icon = when (task.category.uppercase()) {
                                "FIELD_OP" -> "🚜"
                                "SPRAY_PHI" -> "🛡️"
                                "FERTILIZER" -> "🧪"
                                "HARVEST" -> "🌾"
                                "FARM_BILL" -> "💳"
                                "EQUIPMENT" -> "🔧"
                                else -> "📋"
                            }
                            Row(
                                modifier = GlanceModifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalAlignment = Alignment.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$icon ${task.title}",
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = GlanceTheme.colors.onSurface
                                    ),
                                    modifier = GlanceModifier.defaultWeight()
                                )
                                if (!task.amount.isNullOrBlank()) {
                                    Text(
                                        text = "${task.currency} ${task.amount}",
                                        style = TextStyle(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = GlanceTheme.colors.primary
                                        )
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
