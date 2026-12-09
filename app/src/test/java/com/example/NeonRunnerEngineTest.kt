package com.example

import com.example.data.GameCatalog
import com.example.game.GameAudioCallbacks
import com.example.game.NeonRunnerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NeonRunnerEngineTest {

    private fun createEngine(): NeonRunnerEngine {
        return NeonRunnerEngine(
            callbacks = object : GameAudioCallbacks {
                override fun onCoin(combo: Int) {}
                override fun onJump() {}
                override fun onSlide() {}
                override fun onLaneSwitch() {}
                override fun onNearMiss() {}
                override fun onCrash() {}
                override fun onBoost() {}
            }
        )
    }

    @Test
    fun laneSwitchingStaysWithinThreeLanes() {
        val engine = createEngine()
        assertEquals(1, engine.targetLane)
        engine.swipeLeft()
        assertEquals(0, engine.targetLane)
        engine.swipeLeft()
        assertEquals(0, engine.targetLane)
        engine.swipeRight()
        engine.swipeRight()
        assertEquals(2, engine.targetLane)
        engine.swipeRight()
        assertEquals(2, engine.targetLane)
    }

    @Test
    fun jumpAndSlideStateTransitionsWork() {
        val engine = createEngine()
        engine.swipeUp()
        assertTrue(engine.isJumping)
        assertEquals(1, engine.jumpsCount)

        engine.step(0.10f, 1080f, 1920f) {}
        assertTrue(engine.jumpHeight > 0f)

        engine.swipeDown()
        assertEquals(1, engine.slidesCount)
        assertTrue(engine.slideTimer > 0f)
    }

    @Test
    fun catalogHasEightOriginalCharactersAndSevenDailyRewards() {
        assertEquals(8, GameCatalog.characters.size)
        assertEquals(7, GameCatalog.dailyRewards.size)
        assertEquals(4, GameCatalog.trailSkins.size)
        assertFalse(GameCatalog.achievementTemplates.isEmpty())
    }

    @Test
    fun xpProgressionComputesLevelsAccurately() {
        val (lvl1, rem1) = GameCatalog.computeLevelAndRemainder(100)
        assertEquals(1, lvl1)
        assertEquals(100, rem1)

        val (lvl2, rem2) = GameCatalog.computeLevelAndRemainder(250)
        assertEquals(2, lvl2)
        assertEquals(50, rem2)
    }
}
