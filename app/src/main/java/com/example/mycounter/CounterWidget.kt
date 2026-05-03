package com.example.mycounter

import android.content.Context
import com.example.mycounter.utils.getRoundedFullBitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import java.io.File
// Widget chính
object CounterWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {
        provideContent {
            GlanceTheme {
                WaterTrackerContent()
            }
        }
    }

    override val stateDefinition = PreferencesGlanceStateDefinition
}

// UI widget
@Composable
fun WaterTrackerContent() {
    val prefs = currentState<Preferences>()
    val imagePath = prefs[IMAGE_URI_KEY]

    // decode ảnh
    val bitmap = imagePath?.let {
        try {
            BitmapFactory.decodeFile(it)
        } catch (e: Exception) {
            null
        }
    }

    // bo góc + resize
    val finalBitmap = bitmap?.let {
        getRoundedFullBitmap(it, 500, 500)
    }

    Box(
        modifier = GlanceModifier.fillMaxSize()
    ) {

        // 👇 ẢNH FULL WIDGET
        Image(
            provider = if (finalBitmap != null)
                ImageProvider(finalBitmap)
            else
                ImageProvider(R.drawable.ic_demo),
            contentDescription = null,
            modifier = GlanceModifier.fillMaxSize()
        )

        // 👇 OVERLAY NÚT
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Chọn ảnh",
                modifier = GlanceModifier
                    .clickable(actionStartActivity<PickImageActivity>()),
                style = TextStyle(fontSize = 14.sp)
            )
        }
    }
}
// Ảnh mặc định
@Composable
fun DefaultImage() {
    Image(
        provider = ImageProvider(R.drawable.ic_demo),
        contentDescription = "Default Image",
        modifier = GlanceModifier.size(80.dp)
    )
}

