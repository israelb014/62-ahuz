package com.ibfix.sixtytwo.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** אייקונים וקטוריים קוויים, משורטטים ידנית ברשת 24x24 */
object Ic {
    private fun line(name: String, vararg paths: String): ImageVector {
        val b = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        for (p in paths) {
            b.addPath(
                pathData = addPathNodes(p),
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return b.build()
    }

    val Gear = line(
        "gear",
        "M12,8.5a3.5,3.5 0,1 0,0 7a3.5,3.5 0,1 0,0 -7z",
        "M19.4,15a1.7,1.7 0,0 0,0.3 1.8l0.1,0.1a2,2 0,1 1,-2.8 2.8l-0.1,-0.1a1.7,1.7 0,0 0,-1.8 -0.3a1.7,1.7 0,0 0,-1 1.5V21a2,2 0,1 1,-4 0v-0.1a1.7,1.7 0,0 0,-1.1 -1.5a1.7,1.7 0,0 0,-1.8 0.3l-0.1,0.1a2,2 0,1 1,-2.8 -2.8l0.1,-0.1a1.7,1.7 0,0 0,0.3 -1.8a1.7,1.7 0,0 0,-1.5 -1H3a2,2 0,1 1,0 -4h0.1a1.7,1.7 0,0 0,1.5 -1.1a1.7,1.7 0,0 0,-0.3 -1.8l-0.1,-0.1a2,2 0,1 1,2.8 -2.8l0.1,0.1a1.7,1.7 0,0 0,1.8 0.3H9a1.7,1.7 0,0 0,1 -1.5V3a2,2 0,1 1,4 0v0.1a1.7,1.7 0,0 0,1 1.5a1.7,1.7 0,0 0,1.8 -0.3l0.1,-0.1a2,2 0,1 1,2.8 2.8l-0.1,0.1a1.7,1.7 0,0 0,-0.3 1.8V9a1.7,1.7 0,0 0,1.5 1H21a2,2 0,1 1,0 4h-0.1a1.7,1.7 0,0 0,-1.5 1z",
    )
    val Grid = line(
        "grid",
        "M4,4h6v6h-6z", "M14,4h6v6h-6z", "M4,14h6v6h-6z", "M14,14h6v6h-6z",
    )
    val Check = line("check", "M5,12.5l4.5,4.5L19,7.5")
    val ChevronRight = line("chev_r", "M9,5l7,7l-7,7")
    val ChevronLeft = line("chev_l", "M15,5l-7,7l7,7")
    val Back = line("back", "M5,12h14", "M13,6l6,6l-6,6")
    val Calendar = line("calendar", "M4,6h16v14h-16z", "M4,10h16", "M8,3v4", "M16,3v4", "M8,14h2", "M14,14h2", "M8,17h2")
    val History = line("history", "M3,12a9,9 0,1 0,3 -6.7", "M3,4v4h4", "M12,7v5l3,2")
    val Share = line("share", "M12,3v12", "M7,8l5,-5l5,5", "M5,13v6a2,2 0,0 0,2 2h10a2,2 0,0 0,2 -2v-6")
    val Info = line("info", "M12,3a9,9 0,1 0,0 18a9,9 0,1 0,0 -18z", "M12,11v6", "M12,7.5v0.5")
    val Plus = line("plus", "M12,5v14", "M5,12h14")
    val Minus = line("minus", "M5,12h14")
    val Trash = line("trash", "M4,7h16", "M10,11v6", "M14,11v6", "M6,7l1,13h10l1,-13", "M9,7V4h6v3")
    val Clock = line("clock", "M12,3a9,9 0,1 0,0 18a9,9 0,1 0,0 -18z", "M12,7v5l3,3")
    val Download = line("download", "M12,3v12", "M7,10l5,5l5,-5", "M5,21h14")
    val Upload = line("upload", "M12,15V3", "M7,8l5,-5l5,5", "M5,21h14")
    val Heart = line("heart", "M12,20s-7,-4.4 -7,-10a4,4 0,0 1,7 -2.6a4,4 0,0 1,7 2.6c0,5.6 -7,10 -7,10z")
    val Image = line("image", "M4,5h16v14h-16z", "M4,16l5,-5l4,4l2,-2l5,5", "M15.5,9.5a1,1 0,1 0,0.01 0z")
    val Table = line("table", "M4,5h16v14h-16z", "M4,10h16", "M4,15h16", "M10,5v14")
    val Close = line("close", "M6,6l12,12", "M18,6l-12,12")
    val Refresh = line("refresh", "M20,11a8,8 0,0 0,-14.6 -4.5L4,8", "M4,4v4h4", "M4,13a8,8 0,0 0,14.6 4.5L20,16", "M20,20v-4h-4")
    val Bell = line("bell", "M6,16V11a6,6 0,0 1,12 0v5l2,2H4z", "M10,20a2,2 0,0 0,4 0")
    val Question = line(
        "question",
        "M12,3a9,9 0,1 0,0 18a9,9 0,1 0,0 -18z",
        "M9.3,9.2a2.8,2.8 0,0 1,5.4 0.9c0,1.9 -2.7,2.5 -2.7,4.2",
        "M12,17.6v0.4",
    )
    val Percent = line("percent", "M19,5L5,19", "M7,4.5a2.5,2.5 0,1 0,0.01 0z", "M17,14.5a2.5,2.5 0,1 0,0.01 0z")
}
