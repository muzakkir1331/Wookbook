package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class WorkbookActivity(
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val accentColor: Color,
    val containerColor: Color
) {
    FINGER_PAINT(
        titleRes = R.string.activity_finger_paint,
        descRes = R.string.activity_finger_paint_desc,
        accentColor = Color(0xFFE86A58),
        containerColor = Color(0xFFFFEFEA)
    ),
    ANIMAL_SOUNDBOARD(
        titleRes = R.string.activity_animals,
        descRes = R.string.activity_animals_desc,
        accentColor = Color(0xFFF09D2B),
        containerColor = Color(0xFFFFF5DC)
    ),
    SLOW_BUBBLE_POP(
        titleRes = R.string.activity_bubbles,
        descRes = R.string.activity_bubbles_desc,
        accentColor = Color(0xFF4299E1),
        containerColor = Color(0xFFE7F4FF)
    ),
    PEEK_A_BOO(
        titleRes = R.string.activity_peekaboo,
        descRes = R.string.activity_peekaboo_desc,
        accentColor = Color(0xFF49A878),
        containerColor = Color(0xFFE6F8EE)
    )
}

enum class CatFriend(
    @StringRes val nameRes: Int,
    @StringRes val soundTextRes: Int,
    @StringRes val hidingSpotRes: Int,
    @DrawableRes val drawableRes: Int,
    val cardBackground: Color,
    val cardBorder: Color,
    val badgeColor: Color,
    val doorPrimaryColor: Color,
    val doorAccentColor: Color
) {
    TABBY(
        nameRes = R.string.cat_tabby_name,
        soundTextRes = R.string.cat_tabby_sound,
        hidingSpotRes = R.string.peekaboo_hiding_box,
        drawableRes = R.drawable.img_cat_tabby_1796451382657,
        cardBackground = Color(0xFFFFF3C7),
        cardBorder = Color(0xFFF3BA42),
        badgeColor = Color(0xFFE8862E),
        doorPrimaryColor = Color(0xFFD9A673),
        doorAccentColor = Color(0xFFB57F4C)
    ),
    TUXEDO(
        nameRes = R.string.cat_tuxedo_name,
        soundTextRes = R.string.cat_tuxedo_sound,
        hidingSpotRes = R.string.peekaboo_hiding_yarn,
        drawableRes = R.drawable.img_cat_tuxedo_1796451383179,
        cardBackground = Color(0xFFE1F2FF),
        cardBorder = Color(0xFF6CB4EC),
        badgeColor = Color(0xFF3E88C7),
        doorPrimaryColor = Color(0xFF7CB7E8),
        doorAccentColor = Color(0xFFFF8BA7)
    ),
    CALICO(
        nameRes = R.string.cat_calico_name,
        soundTextRes = R.string.cat_calico_sound,
        hidingSpotRes = R.string.peekaboo_hiding_window,
        drawableRes = R.drawable.img_cat_calico_1796451383862,
        cardBackground = Color(0xFFE3F8EA),
        cardBorder = Color(0xFF65C98D),
        badgeColor = Color(0xFF359E63),
        doorPrimaryColor = Color(0xFF7CCBA0),
        doorAccentColor = Color(0xFFFFE58F)
    ),
    SIAMESE(
        nameRes = R.string.cat_siamese_name,
        soundTextRes = R.string.cat_siamese_sound,
        hidingSpotRes = R.string.peekaboo_hiding_blanket,
        drawableRes = R.drawable.img_cat_siamese_1796451385215,
        cardBackground = Color(0xFFF5E9FF),
        cardBorder = Color(0xFFB98CE8),
        badgeColor = Color(0xFF8C5CC4),
        doorPrimaryColor = Color(0xFFC39BE8),
        doorAccentColor = Color(0xFFFFF0FA)
    )
}

enum class PaintBrushColor(
    @StringRes val labelRes: Int,
    val swatchColor: Color,
    val isRainbow: Boolean = false
) {
    BERRY(R.string.paint_color_berry, Color(0xFFEF5D60)),
    TANGERINE(R.string.paint_color_tangerine, Color(0xFFFF9843)),
    SUNSHINE(R.string.paint_color_sunshine, Color(0xFFF8CA3B)),
    MEADOW(R.string.paint_color_meadow, Color(0xFF4CB979)),
    SKY(R.string.paint_color_sky, Color(0xFF4AA3E8)),
    GRAPE(R.string.paint_color_grape, Color(0xFF9C72E8)),
    RAINBOW(R.string.paint_color_rainbow, Color(0xFFFF7AA2), isRainbow = true)
}
