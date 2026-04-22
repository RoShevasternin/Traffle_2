package com.thexlaris7714.dynxshift6628.nexxora8842.game.actors.treasure_snipes.slot5x3

import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.thexlaris7714.dynxshift6628.nexxora8842.game.actors.slots.SlotItem

class SlotItemContainer(private val itemRegions: List<TextureRegion>) {

    val list = List(12) { SlotItem(itemRegions[it]) }

}