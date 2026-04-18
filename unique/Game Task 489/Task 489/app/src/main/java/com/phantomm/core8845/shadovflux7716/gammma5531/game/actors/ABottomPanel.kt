package com.phantomm.core8845.shadovflux7716.gammma5531.game.actors

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.utils.Align
import com.phantomm.core8845.shadovflux7716.gammma5531.game.actors.button.AButton
import com.phantomm.core8845.shadovflux7716.gammma5531.game.actors.checkbox.ACheckBox
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.GameColor
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.HEIGHT_UI
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.TIME_ANIM_ALPHA
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.WIDTH_UI
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.actor.animShow
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.actor.disable
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.actor.enable
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.actor.setBounds
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.advanced.AdvancedGroup
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.advanced.AdvancedScreen
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.font.FontParameter
import com.phantomm.core8845.shadovflux7716.gammma5531.game.utils.runGDX
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ABottomPanel(override val screen: AdvancedScreen): AdvancedGroup() {

    private val assets = screen.game.allAssets

    private val parameter = FontParameter().setCharacters(FontParameter.CharType.ALL)
    private val font60    = screen.fontGeneratorRoboto_Regular.generateFont(parameter.setSize(60))
    private val font20    = screen.fontGeneratorSlotCity_Black.generateFont(parameter.setSize(20))

    private val text1 = "Place your bets!"
    private val text2 = "Good luck!"

    private val STAKE_STEP = 1
    private val STAKE_MAX  = 10
    private val STAKE_MIN  = 2

    private val stakeFlow = MutableStateFlow(STAKE_MIN)

    // Actor
    private val textLbl    = Label(text1, Label.LabelStyle(font60, Color.WHITE))
    private val creditImg  = Image(assets.credit)
    private val balanceLbl = Label("$" + screen.game.balance.balanceFlow.value, Label.LabelStyle(font20, GameColor.a_D2A86F))
    private val stakeLbl   = Label("$" + stakeFlow.value, Label.LabelStyle(font20, GameColor.a_D2A86F))
    private val soundCBox  = ACheckBox(screen, ACheckBox.Static.Type.VALUE)
    private val infoBtn    = AButton(screen, AButton.Static.Type.INFO)
    private val minusBtn   = AButton(screen, AButton.Static.Type.MINUS)
    private val plusBtn    = AButton(screen, AButton.Static.Type.PLUS)
    private val spinBtn    = ASpinBtn(screen)

    private val infoPanel  = AInfoPanel(screen).apply { color.a = 0f }

    // Field
    private val clickableList = listOf(infoBtn, minusBtn, plusBtn)

    var spinBlock: suspend () -> Boolean = { false }

    override fun addActorsOnGroup() {
        addActor(Image(assets.bottom_panel).also { it.setSize(1920f, 270f) })//Image(screen.drawerUtil.getRegion(Color.valueOf("5D0062").apply { a = 0.55f })))
        addTextLbl()
        addCreditImg()
        addSoundCBox()
        addInfoBtn()
        addMinusPlusBtn()
        addSpinBtn()

        addInfoPanel()
    }

    // ------------------------------------------------------------------------
    // Add Actors
    // ------------------------------------------------------------------------

    private fun addTextLbl() {
//        addActor(textLbl)
//        textLbl.apply {
//            setBounds(592f, 42f, 627f, 70f)
//            setAlignment(Align.center)
//        }
    }

    private fun addCreditImg() {
        //addActor(creditImg)
        //creditImg.setBounds(322f, 42f, 69f, 55f)

        addActors(balanceLbl, stakeLbl)
        balanceLbl.setBounds(417f, 73f, 130f, 24f)
        stakeLbl.setBounds(417f, 41f, 130f, 24f)

        coroutine?.launch {
            launch {
                screen.game.balance.balanceFlow.collect {
                    runGDX { balanceLbl.setText("$$it") }
                }
            }
            launch {
                stakeFlow.collect { stake -> runGDX { stakeLbl.setText("$$stake") } }
            }
        }
    }

    private fun addSoundCBox() {
        addActor(soundCBox)
        soundCBox.setBounds(213f, 42f, 60f, 60f)

        if (screen.game.soundUtil.isPause.not()) soundCBox.check(false)

        soundCBox.setOnCheckListener {
            if (it) {
                screen.game.musicUtil.volumeLevelFlow.value = 100f
                screen.game.soundUtil.isPause = false
            } else {
                screen.game.musicUtil.volumeLevelFlow.value = 0f
                screen.game.soundUtil.isPause = true
            }
        }
    }

    private fun addInfoBtn() {
        addActor(infoBtn)
        infoBtn.setBounds(118f, 43f, 63f, 63f)

        infoBtn.setOnClickListener {
            infoBtn.disable()

            infoPanel.apply {
                enable()
                animShow(TIME_ANIM_ALPHA)
            }
        }
    }

    private fun addMinusPlusBtn() {
        addActors(minusBtn, plusBtn)
        minusBtn.apply {
            setBounds(1262f, 88f, 94f, 94f)
            setOnClickListener {
                if (stakeFlow.value - STAKE_STEP >= STAKE_MIN) stakeFlow.value -= STAKE_STEP
            }
        }
        plusBtn.apply {
            setBounds(1669f, 88f, 94f, 94f)
            setOnClickListener {
                if (stakeFlow.value + STAKE_STEP <= STAKE_MAX) stakeFlow.value += STAKE_STEP
            }
        }
    }

    private fun addInfoPanel() {
        addActor(infoPanel)
        infoPanel.apply {
            disable()
            setSize(WIDTH_UI, HEIGHT_UI)
        }

        infoPanel.closeBlock = {
            infoBtn.enable()
        }
    }

    private fun addSpinBtn() {
        addActor(spinBtn)
        spinBtn.apply {
            setBounds(1354f, -24f, 318f, 318f)
            spinBlock = {
                screen.game.balance.balanceFlow.value -= stakeFlow.value

                textLbl.setText(text2)
                clickableList.onEach { it.disable() }

                coroutine?.launch {
                    val isWin = this@ABottomPanel.spinBlock()
                    if (isWin) screen.game.balance.balanceFlow.value += (stakeFlow.value * (1..10).random())
                    endSpin()
                }
            }
        }
    }

    // ------------------------------------------------------------------------
    // Logic
    // ------------------------------------------------------------------------

    private fun endSpin() {
        spinBtn.stopSpin()
        textLbl.setText(text1)
        clickableList.onEach { it.enable() }
    }

}