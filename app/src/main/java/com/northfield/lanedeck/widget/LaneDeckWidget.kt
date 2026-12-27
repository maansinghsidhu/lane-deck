package com.northfield.lanedeck.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.lanedeck.MainActivity
import com.northfield.lanedeck.R
import com.northfield.lanedeck.data.local.LaneDeckDatabase
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LaneDeckWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (deckTitle, cssPace, latestSwolf) = withContext(Dispatchers.IO) {
            val dao = LaneDeckDatabase.getInstance(context).dao()
            val activeDeck = dao.getAllDecks().firstOrNull { it.isActive } ?: dao.getAllDecks().firstOrNull()
            val latestCss = dao.getAllCssTests().firstOrNull()
            val swolf = dao.getAllSwolfLogs().firstOrNull()
            Triple(
                activeDeck?.title ?: context.getString(R.string.widget_default_deck),
                latestCss?.let { SwimPhysicsEngine.formatTimeMMSS(it.paceSecondsPer100) } ?: "1:32",
                swolf?.swolfScore?.toString() ?: "--",
            )
        }

        provideContent {
            GlanceTheme {
                WidgetCardContent(
                    deckTitle = deckTitle,
                    cssPace = cssPace,
                    latestSwolf = latestSwolf,
                    labelTitle = context.getString(R.string.app_name),
                    labelCss = context.getString(R.string.widget_css_label),
                    labelSwolf = context.getString(R.string.widget_swolf_label),
                )
            }
        }
    }
}

@Composable
private fun WidgetCardContent(
    deckTitle: String,
    cssPace: String,
    latestSwolf: String,
    labelTitle: String,
    labelCss: String,
    labelSwolf: String,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(android.graphics.Color.parseColor("#06141B")))
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = labelTitle.uppercase(),
            style = TextStyle(
                color = ColorProvider(android.graphics.Color.parseColor("#00A8E8")),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = deckTitle,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(android.graphics.Color.parseColor("#EAF5FA")),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = labelCss,
                    style = TextStyle(
                        color = ColorProvider(android.graphics.Color.parseColor("#A5C4D4")),
                        fontSize = 11.sp,
                    ),
                )
                Text(
                    text = cssPace,
                    style = TextStyle(
                        color = ColorProvider(android.graphics.Color.parseColor("#00A8E8")),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = labelSwolf,
                    style = TextStyle(
                        color = ColorProvider(android.graphics.Color.parseColor("#A5C4D4")),
                        fontSize = 11.sp,
                    ),
                )
                Text(
                    text = latestSwolf,
                    style = TextStyle(
                        color = ColorProvider(android.graphics.Color.parseColor("#FF6B35")),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }
}

class LaneDeckWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LaneDeckWidget()
}
