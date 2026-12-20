package dev.frost819.newbv.core.focus

import androidx.compose.ui.graphics.Color

/** 电视遥控器焦点的统一视觉参数。 */
object TvFocus {
    /** 聚焦时轻微放大，焦点切换不改变布局尺寸。 */
    const val SCALE = 1.04f

    /** 聚焦背景及卡片边框的品牌蓝。 */
    val Blue = Color(0xFF35588F)

    /** 品牌蓝底上的前景色。 */
    val OnBlue = Color(0xFFF7FAFF)
}
