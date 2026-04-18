package com.phantomm.core8845.shadovflux7716.gammma5531.game.actors.slots

import com.badlogic.gdx.graphics.g2d.TextureRegion

//data class SpinResult(
//    val winSlotItemSet: Set<SlotItem>?,
//)

data class SlotItem(
    val region: TextureRegion,
)

enum class FillStrategy {
    MIX, WIN
}