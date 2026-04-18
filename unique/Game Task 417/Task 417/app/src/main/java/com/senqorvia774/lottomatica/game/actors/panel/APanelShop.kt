package com.senqorvia774.lottomatica.game.actors.panel

import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.senqorvia774.lottomatica.game.utils.actor.addActors
import com.senqorvia774.lottomatica.game.utils.actor.setOnClickListener
import com.senqorvia774.lottomatica.game.utils.advanced.AdvancedGroup
import com.senqorvia774.lottomatica.game.utils.advanced.AdvancedScreen
import com.senqorvia774.lottomatica.game.utils.gdxGame
import com.senqorvia774.lottomatica.util.BillingManager

class APanelShop(override val screen: AdvancedScreen): AdvancedGroup() {

    private val aItem_1k_Img = Image(gdxGame.assetsAll.SHOP_1K)
    private val aItem_1m_Img = Image(gdxGame.assetsAll.SHOP_1M)

    override fun addActorsOnGroup() {
        addListMenuItemImg()
    }

    // ------------------------------------------------------------------------
    // Add Actors
    // ------------------------------------------------------------------------

    private fun addListMenuItemImg() {
        addActors(aItem_1k_Img, aItem_1m_Img)
        aItem_1k_Img.setBounds(0f, 0f, 549f, 536f)
        aItem_1m_Img.setBounds(620f, 0f, 632f, 549f)

        // Кнопка 1k (1.99$)
        aItem_1k_Img.setOnClickListener { buy(BillingManager.Product.COINS_1K) }

        // Кнопка 1m (19.99$)
        aItem_1m_Img.setOnClickListener { buy(BillingManager.Product.COINS_1M) }
    }

    // ------------------------------------------------------------------------
    // Logic
    // ------------------------------------------------------------------------

    // В кожній кнопці покупки — викликаємо через MainActivity
    private fun buy(product: BillingManager.Product) {
        val activity = gdxGame.activity
        activity.runOnUiThread {
            activity.billingManager.purchase(activity, product)
        }
    }

}