package com.raully.raullyos11

import android.app.Activity
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 24)
    private val blue = Color.rgb(59, 166, 255)
    private val white = Color.rgb(239, 246, 255)
    private val muted = Color.rgb(153, 177, 207)
    private val handler by lazy { android.os.Handler(mainLooper) }
    private var splashView: BootView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        showBoot()
    }

    private fun showBoot() {
        val view = BootView(this)
        splashView = view
        setContentView(view)
        view.animateBoot()
        handler.postDelayed({ if (!isFinishing) showDesktop() }, 2800L)
    }

    private fun showDesktop() {
        splashView = null
        val root = FrameLayout(this).apply {
            setBackgroundColor(bg)
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(8, 14, 28), Color.rgb(11, 31, 58), Color.rgb(7, 12, 22))
            )
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(34), dp(24), dp(24))
        }
        val date = SimpleDateFormat("EEEE, d MMMM", Locale("pt", "BR")).format(Date())
        val time = SimpleDateFormat("HH:mm", Locale("pt", "BR")).format(Date())
        content.addView(label(time, 42, white, true))
        content.addView(label(date.replaceFirstChar { it.uppercase() }, 15, muted, false).apply {
            setPadding(0, 0, 0, dp(22))
        })
        content.addView(label("RAULLY OS 11", 25, white, true))
        content.addView(label("Seu espaço. Seu jeito.", 14, muted, false).apply {
            setPadding(0, 0, 0, dp(22))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.argb(45, 71, 157, 255), 22)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        card.addView(label("Bem-vindo ao RAULLY OS 11", 17, white, true))
        card.addView(label("Android continua no controle do aparelho.", 13, muted, false).apply {
            setPadding(0, dp(7), 0, 0)
        })
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(18) })

        val heading = label("APLICATIVOS", 12, blue, true).apply { setPadding(2, dp(4), 0, dp(12)) }
        content.addView(heading)
        val scroll = ScrollView(this)
        val appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val apps = getLaunchableApps()
        if (apps.isEmpty()) {
            appList.addView(label("Nenhum aplicativo encontrado.", 14, muted, false))
        } else {
            apps.chunked(3).forEach { rowApps ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                rowApps.forEach { info ->
                    val appTile = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        gravity = Gravity.CENTER
                        background = rounded(Color.argb(34, 174, 206, 255), 18)
                        setPadding(dp(8), dp(12), dp(8), dp(10))
                        isClickable = true
                        isFocusable = true
                        setOnClickListener {
                            try { startActivity(packageManager.getLaunchIntentForPackage(info.packageName)) }
                            catch (_: Exception) { Toast.makeText(this@MainActivity, "Não foi possível abrir o app.", Toast.LENGTH_SHORT).show() }
                        }
                    }
                    val icon = android.widget.ImageView(this).apply {
                        setImageDrawable(info.loadIcon(packageManager))
                        contentDescription = info.loadLabel(packageManager)
                    }
                    appTile.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
                    appTile.addView(label(info.loadLabel(packageManager).toString(), 11, white, false).apply {
                        gravity = Gravity.CENTER
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setPadding(0, dp(7), 0, 0)
                    })
                    row.addView(appTile, LinearLayout.LayoutParams(0, dp(91), 1f).apply {
                        setMargins(dp(4), dp(4), dp(4), dp(4))
                    })
                }
                repeat(3 - rowApps.size) {
                    row.addView(View(this), LinearLayout.LayoutParams(0, dp(91), 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
                }
                appList.addView(row)
            }
        }
        scroll.addView(appList)
        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val settings = Button(this).apply {
            text = "Escolher launcher padrão / voltar ao original"
            setTextColor(white)
            background = rounded(Color.rgb(23, 45, 73), 18)
            setOnClickListener { openHomeSettings() }
        }
        content.addView(settings, LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(12) })
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
    }

    @Suppress("DEPRECATION")
    private fun getLaunchableApps(): List<android.content.pm.ApplicationInfo> {
        return packageManager.getInstalledApplications(0)
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
    }

    private fun openHomeSettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = getSystemService(RoleManager::class.java)
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                    startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME), 11)
                    return
                }
            }
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) }
            catch (_: Exception) { Toast.makeText(this, "Abra Configurações > Apps > Apps padrão > App de início.", Toast.LENGTH_LONG).show() }
        } catch (_: Exception) {
            Toast.makeText(this, "Abra Configurações > Apps > Apps padrão > App de início.", Toast.LENGTH_LONG).show()
        }
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        typeface = if (bold) Typeface.create("sans-serif-medium", Typeface.BOLD) else Typeface.create("sans-serif", Typeface.NORMAL)
    }

    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        splashView = null
        super.onDestroy()
    }
}

private class BootView(context: android.content.Context) : View(context) {
    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER; typeface = Typeface.create("sans-serif", Typeface.BOLD) }
    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(177, 204, 235); textAlign = Paint.Align.CENTER; textSize = 15f }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bar = RectF()
    private var progress = 0f
    private var pulse = 0f
    private var animator: android.animation.ValueAnimator? = null

    fun animateBoot() {
        animator?.cancel()
        animator = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2500L
            addUpdateListener {
                progress = it.animatedValue as Float
                pulse = (Math.sin(progress * Math.PI * 8) * .5 + .5).toFloat()
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        canvas.drawColor(Color.rgb(7, 12, 23))
        glowPaint.shader = LinearGradient(0f, 0f, w, h, Color.rgb(8, 30, 59), Color.rgb(7, 12, 23), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, glowPaint)
        glowPaint.shader = null
        val cx = w / 2f; val cy = h * .43f
        glowPaint.color = Color.argb((25 + pulse * 45).toInt(), 55, 157, 255)
        canvas.drawCircle(cx, cy, 88f + pulse * 8, glowPaint)
        glowPaint.color = Color.rgb(69, 174, 255)
        glowPaint.style = Paint.Style.STROKE; glowPaint.strokeWidth = 2f
        canvas.drawCircle(cx, cy, 63f + pulse * 5, glowPaint)
        glowPaint.style = Paint.Style.FILL
        titlePaint.textSize = 29f
        canvas.drawText("RAULLY OS 11", cx, cy + 10f, titlePaint)
        bodyPaint.textSize = 15f
        canvas.drawText("Iniciando RAULLY OS 11", cx, cy + 115f, bodyPaint)
        val bw = (w * .66f).coerceAtMost(330f); val bh = 6f
        bar.set(cx - bw / 2, cy + 145f, cx + bw / 2, cy + 145f + bh)
        barPaint.color = Color.argb(65, 125, 174, 224)
        canvas.drawRoundRect(bar, 8f, 8f, barPaint)
        barPaint.shader = LinearGradient(bar.left, 0f, bar.right, 0f, Color.rgb(43, 131, 255), Color.rgb(112, 207, 255), Shader.TileMode.CLAMP)
        val filled = RectF(bar.left, bar.top, bar.left + bw * progress, bar.bottom)
        canvas.drawRoundRect(filled, 8f, 8f, barPaint)
        barPaint.shader = null
        bodyPaint.textSize = 12f
        canvas.drawText("ANDROID • AMBIENTE PERSONALIZADO", cx, cy + 190f, bodyPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }
}
