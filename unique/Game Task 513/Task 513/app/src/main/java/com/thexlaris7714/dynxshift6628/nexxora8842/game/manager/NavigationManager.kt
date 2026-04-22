package com.thexlaris7714.dynxshift6628.nexxora8842.game.manager

import com.badlogic.gdx.Gdx
import com.thexlaris7714.dynxshift6628.nexxora8842.game.LibGDXGame
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.games.GatesOfOlympusScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.LoaderScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.MenuScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.games.CarnavalCatScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.games.SweetBonanzaScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.screens.games.TreasureSnipesScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.utils.advanced.AdvancedScreen
import com.thexlaris7714.dynxshift6628.nexxora8842.game.utils.runGDX

class NavigationManager(val game: LibGDXGame) {

    private val backStack = mutableListOf<String>()
    var key: Int? = null
        private set

    fun navigate(toScreenName: String, fromScreenName: String? = null, key: Int? = null) = runGDX {
        this.key = key

        game.updateScreen(getScreenByName(toScreenName))
        backStack.filter { name -> name == toScreenName }.onEach { name -> backStack.remove(name) }
        fromScreenName?.let { fromName ->
            backStack.filter { name -> name == fromName }.onEach { name -> backStack.remove(name) }
            backStack.add(fromName)
        }
    }

    fun back(key: Int? = null) = runGDX {
        this.key = key

        if (isBackStackEmpty()) exit() else game.updateScreen(getScreenByName(backStack.removeAt(backStack.lastIndex)))
    }


    fun exit() = runGDX { Gdx.app.exit() }


    fun isBackStackEmpty() = backStack.isEmpty()

    private fun getScreenByName(name: String): AdvancedScreen = when (name) {
        LoaderScreen::class.java.name -> LoaderScreen(game)

        // Games
        GatesOfOlympusScreen::class.java.name -> GatesOfOlympusScreen(game)
        CarnavalCatScreen::class.java.name    -> CarnavalCatScreen(game)
        SweetBonanzaScreen::class.java.name   -> SweetBonanzaScreen(game)
        TreasureSnipesScreen::class.java.name -> TreasureSnipesScreen(game)

        else -> MenuScreen(game)
    }

}