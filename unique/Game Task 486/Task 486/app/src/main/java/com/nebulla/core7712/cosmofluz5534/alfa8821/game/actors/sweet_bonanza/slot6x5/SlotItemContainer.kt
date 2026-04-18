package com.nebulla.core7712.cosmofluz5534.alfa8821.game.actors.sweet_bonanza.slot6x5

import com.badlogic.gdx.graphics.g2d.TextureRegion
import com.nebulla.core7712.cosmofluz5534.alfa8821.game.actors.slots.SlotItem

class SlotItemContainer(private val itemRegions: List<TextureRegion>) {

//    val wild = SlotItem(itemRegions[26])
    val list = List(20) { SlotItem(itemRegions[it]) }

}