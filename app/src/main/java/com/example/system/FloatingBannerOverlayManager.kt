package com.example.system

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.data.model.BannerPosition
import com.example.data.model.StylePreset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FloatingBannerOverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentBanner: View? = null
    private var dismissRunnable: Runnable? = null

    fun showBanner(
        preset: StylePreset,
        position: BannerPosition,
        appName: String,
        title: String,
        body: String,
        targetPackage: String,
        durationSeconds: Int,
        hapticsEnabled: Boolean,
        showPreview: Boolean
    ) {
        if (!Settings.canDrawOverlays(context) || windowManager == null) return

        mainHandler.post {
            dismissCurrent()

            val density = context.resources.displayMetrics.density
            fun dp(v: Float) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, context.resources.displayMetrics).toInt()

            val container = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(preset.surfaceHex.toInt(), preset.surfaceAltHex.toInt())
                ).apply {
                    cornerRadius = dp(preset.cornerDp.toFloat()).toFloat()
                    setStroke(dp(1.2f).coerceAtLeast(1), preset.borderHex.toInt())
                }
                elevation = dp(preset.shadowDp.toFloat()).toFloat()
            }

            val iconView = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(40f), dp(40f)).apply {
                    marginEnd = dp(12f)
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                val appIcon = runCatching { context.packageManager.getApplicationIcon(targetPackage) }.getOrNull()
                if (appIcon != null) {
                    setImageDrawable(appIcon)
                } else {
                    setImageResource(android.R.drawable.sym_def_app_icon)
                }
            }
            container.addView(iconView)

            val textCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val headerRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val titleText = TextView(context).apply {
                text = if (title.isNotBlank()) title else appName
                setTextColor(preset.textHex.toInt())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            headerRow.addView(titleText)

            val timeText = TextView(context).apply {
                text = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                setTextColor(Color.argb(180, Color.red(preset.textHex.toInt()), Color.green(preset.textHex.toInt()), Color.blue(preset.textHex.toInt())))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            }
            headerRow.addView(timeText)
            textCol.addView(headerRow)

            val messageText = TextView(context).apply {
                text = if (showPreview) body.ifBlank { appName } else "Preview hidden for privacy"
                setTextColor(Color.argb(215, Color.red(preset.textHex.toInt()), Color.green(preset.textHex.toInt()), Color.blue(preset.textHex.toInt())))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                setPadding(0, dp(2f), 0, 0)
            }
            textCol.addView(messageText)
            container.addView(textCol)

            val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            val horizontalMargin = when (position) {
                BannerPosition.FLOATING_PILL -> dp(24f)
                BannerPosition.CENTER_COMPACT -> dp(20f)
                BannerPosition.TOP -> dp(12f)
            }
            val topY = when (position) {
                BannerPosition.TOP -> dp(14f)
                BannerPosition.FLOATING_PILL -> dp(28f)
                BannerPosition.CENTER_COMPACT -> dp(52f)
            }

            val params = WindowManager.LayoutParams(
                (context.resources.displayMetrics.widthPixels - horizontalMargin * 2).coerceAtLeast((240 * density).toInt()),
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                y = topY
            }

            container.setOnClickListener {
                runCatching {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)
                        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (launchIntent != null) context.startActivity(launchIntent)
                }
                dismissCurrent()
            }

            container.setOnLongClickListener {
                dismissCurrent()
                true
            }

            runCatching {
                windowManager?.addView(container, params)
                if (hapticsEnabled) {
                    container.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                }
                currentBanner = container
                val r = Runnable { dismissCurrent() }
                dismissRunnable = r
                mainHandler.postDelayed(r, durationSeconds.coerceIn(2, 10) * 1000L)
            }
        }
    }

    fun dismissCurrent() {
        dismissRunnable?.let { mainHandler.removeCallbacks(it) }
        dismissRunnable = null
        currentBanner?.let { view ->
            runCatching { windowManager?.removeView(view) }
            currentBanner = null
        }
    }
}
