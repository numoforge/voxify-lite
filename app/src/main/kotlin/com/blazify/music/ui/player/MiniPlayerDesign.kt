/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 *
 * Voxify Lite ships exactly one mini-player layout: the modern rounded pill.
 */

package com.blazify.music.ui.player

import androidx.annotation.StringRes
import com.blazify.music.R

enum class MiniPlayerDesign(
    val id: String, // stable, persisted — never rename
    @StringRes val nameRes: Int,
) {
    MODERN("modern", R.string.mini_player_design_modern), // current rounded pill (tap art to play)
    ;

    companion object {
        fun fromId(id: String?): MiniPlayerDesign = entries.firstOrNull { it.id == id } ?: MODERN
    }
}
