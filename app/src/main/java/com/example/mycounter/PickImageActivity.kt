package com.example.mycounter

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

val IMAGE_URI_KEY = stringPreferencesKey("image_uri")

class PickImageActivity : ComponentActivity() {

    private val launcher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {

            val path = saveImageToInternal(applicationContext, it)

            CoroutineScope(Dispatchers.IO).launch {

                val manager = GlanceAppWidgetManager(applicationContext)
                val ids = manager.getGlanceIds(CounterWidget::class.java)

                ids.forEach { id ->
                    updateAppWidgetState(
                        applicationContext,
                        PreferencesGlanceStateDefinition,
                        id
                    ) { prefs ->
                        prefs.toMutablePreferences().apply {
                            this[IMAGE_URI_KEY] = path // 👉 lưu PATH, không phải URI
                        }
                    }
                    CounterWidget.update(applicationContext, id)
                }
            }
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launcher.launch(arrayOf("image/*"))
    }
}

private fun saveImageToInternal(context: Context, uri: Uri): String {
    val inputStream = context.contentResolver.openInputStream(uri)
    val file = File(context.filesDir, "widget_image.png")

    inputStream.use { input ->
        FileOutputStream(file).use { output ->
            input?.copyTo(output)
        }
    }
    return file.absolutePath
}