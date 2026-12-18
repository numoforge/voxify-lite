/**
 * Blazify Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 *
 * Voxify Lite ships exactly one player layout: large cover, Dark Premium.
 */

package com.blazify.music.ui.player

import androidx.annotation.StringRes
import com.blazify.music.R

enum class PlayerDesign(
    val id: String,          // stable, persisted — never rename
    @StringRes val nameRes: Int,
) {
    CLASSIC("classic", R.string.player_design_classic),
    ;

    companion object {
        fun fromId(id: String?): PlayerDesign = entries.firstOrNull { it.id == id } ?: CLASSIC
    }
}
