package com.ibfix.sixtytwo.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.ibfix.sixtytwo.R
import com.ibfix.sixtytwo.domain.Calc
import com.ibfix.sixtytwo.domain.Csv
import com.ibfix.sixtytwo.domain.DayType
import com.ibfix.sixtytwo.domain.He
import com.ibfix.sixtytwo.domain.MonthSummary
import java.io.File
import java.time.YearMonth

/** דוח חודשי כתמונה אחת מעוצבת בסגנון האפליקציה */
object ReportImage {
    private const val W = 1080
    private const val BG = 0xFF14121F.toInt()
    private const val CARD = 0xFF1E1B2E.toInt()
    private const val TRACK = 0xFF2A263D.toInt()
    private const val MINT = 0xFF3DDC97.toInt()
    private const val CORAL = 0xFFFF6B5E.toInt()
    private const val GOLD = 0xFFFFC857.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val SUB = 0xFFC9C2E0.toInt()

    fun render(context: Context, m: MonthSummary): Bitmap {
        val black = ResourcesCompat.getFont(context, R.font.heebo_black) ?: Typeface.DEFAULT_BOLD
        val bold = ResourcesCompat.getFont(context, R.font.heebo_bold) ?: Typeface.DEFAULT_BOLD
        val regular = ResourcesCompat.getFont(context, R.font.heebo_medium) ?: Typeface.DEFAULT
        val rows = m.days.filter { !it.future && (it.isWorkDay || it.hasData) }
        val rowH = 118
        val headerH = 1040
        val h = headerH + rows.size * rowH + 160
        val bmp = Bitmap.createBitmap(W, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(BG)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        // זוהר רדיאלי מאחורי הטבעת
        p.shader = RadialGradient(W / 2f, 560f, 520f, intArrayOf(0x40FFC857, 0x00FFC857), null, Shader.TileMode.CLAMP)
        c.drawCircle(W / 2f, 560f, 520f, p)
        p.shader = null

        // סימן אחוז ענק כמעט שקוף
        val deco = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = black; textSize = 900f; color = 0x0AFFFFFF }
        c.drawText("%", -120f, 900f, deco)

        rtl(c, "62 אחוז · דוח חודשי", W - 70f, 70f, W - 140, bold, 40f, SUB)
        rtl(c, He.monthTitle(YearMonth.of(m.year, m.month)), W - 70f, 125f, W - 140, black, 72f, WHITE)

        // טבעת
        val cx = W / 2f; val cy = 580f; val r = 270f; val sw = 46f
        p.style = Paint.Style.STROKE; p.strokeWidth = sw; p.color = TRACK
        c.drawCircle(cx, cy, r, p)
        val prog = (m.percent / 100.0).toFloat().coerceIn(0f, 1f)
        if (prog > 0f) {
            p.strokeCap = Paint.Cap.ROUND
            p.shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, MINT, GOLD, Shader.TileMode.CLAMP)
            c.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -90f, 360f * prog, false, p)
            p.shader = null
        }
        p.style = Paint.Style.FILL
        percentCentered(c, Calc.displayPercent(m.percent).toString(), cx, cy + 50f, black, 170f)
        center(c, "${He.hours(m.accumulatedMillis)} מתוך ${He.hours(m.standardMillis)} שעות", cx, cy + 120f, regular, 40f, SUB)

        // כרטיס יתרה
        val by = 920f
        p.color = CARD
        c.drawRoundRect(RectF(60f, by, W - 60f, by + 100f), 48f, 48f, p)
        rtl(c, "יתרה", W - 100f, by + 22f, 400, bold, 42f, SUB)
        val pos = m.balanceMillis >= 0
        val balTxt = "${He.signedPercent(m.balancePercent)}%   ${if (pos) "+" else "-"}${He.hm(m.balanceMillis)}"
        val bp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = black; textSize = 50f; color = if (pos) MINT else CORAL }
        c.drawText(balTxt, 100f, by + 68f, bp)

        // ימים
        var y = headerH.toFloat()
        for (d in rows) {
            p.color = if (d.missed) 0x22FF6B5E else CARD
            c.drawRoundRect(RectF(60f, y, W - 60f, y + rowH - 16f), 44f, 44f, p)
            rtl(c, He.shortDate(d.date), W - 100f, y + 14f, 420, black, 40f, WHITE)
            val sub = when {
                d.type != DayType.WORK -> d.type.label
                d.shifts.isNotEmpty() -> d.shifts.joinToString("  ·  ") { s -> "${He.clock(s.start)}–${s.end?.let { He.clock(it) } ?: "…"}" }
                d.missed -> "לא נרשם"
                else -> ""
            }
            rtl(c, sub, W - 100f, y + 58f, 600, regular, 32f, if (d.missed) CORAL else SUB)
            // טבעת קטנה
            val rcx = 150f; val rcy = y + (rowH - 16f) / 2; val rr = 38f
            p.style = Paint.Style.STROKE; p.strokeWidth = 9f; p.color = TRACK
            c.drawCircle(rcx, rcy, rr, p)
            val dp = (d.percent / 100.0).toFloat().coerceIn(0f, 1f)
            if (dp > 0f) {
                p.strokeCap = Paint.Cap.ROUND
                p.color = when { d.missed -> CORAL; d.type != DayType.WORK -> SUB; dp >= 1f -> GOLD; else -> MINT }
                c.drawArc(RectF(rcx - rr, rcy - rr, rcx + rr, rcy + rr), -90f, 360f * dp, false, p)
            }
            p.style = Paint.Style.FILL
            center(c, "${Calc.displayPercent(d.percent)}%", rcx, rcy + 9f, black, 24f, WHITE)
            rtl(c, He.hm(d.creditedMillis), 470f, y + 34f, 200, bold, 36f, WHITE)
            y += rowH
        }
        center(c, "נוצר באפליקציית 62 אחוז", W / 2f, h - 60f, regular, 30f, 0xFF6E6886.toInt())
        return bmp
    }

    private fun rtl(c: Canvas, text: String, right: Float, top: Float, width: Int, tf: Typeface, size: Float, color: Int) {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size; this.color = color }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setMaxLines(1)
            .build()
        c.save()
        c.translate(right - width, top)
        layout.draw(c)
        c.restore()
    }

    private fun center(c: Canvas, text: String, x: Float, baseline: Float, tf: Typeface, size: Float, color: Int) {
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size; this.color = color; textAlign = Paint.Align.CENTER }
        c.drawText(text, x, baseline, tp)
    }

    private fun percentCentered(c: Canvas, num: String, x: Float, baseline: Float, tf: Typeface, size: Float) {
        val a = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size; color = WHITE }
        val b = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = size * 0.6f; color = GOLD }
        val wa = a.measureText(num); val wb = b.measureText("%")
        val start = x - (wa + wb) / 2
        c.drawText(num, start, baseline, a)
        c.drawText("%", start + wa, baseline, b)
    }

    private fun shareDir(context: Context) = File(context.cacheDir, "share").apply { mkdirs() }

    fun shareImage(context: Context, m: MonthSummary) {
        val f = File(shareDir(context), "62-ahuz-${YearMonth.of(m.year, m.month)}.png")
        f.outputStream().use { render(context, m).compress(Bitmap.CompressFormat.PNG, 100, it) }
        share(context, f, "image/png")
    }

    fun shareCsv(context: Context, m: MonthSummary) {
        val f = File(shareDir(context), "62-ahuz-${YearMonth.of(m.year, m.month)}.csv")
        f.writeText(Csv.month(m))
        share(context, f, "text/csv")
    }

    private fun share(context: Context, f: File, mime: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
        val send = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "שיתוף הדוח").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
