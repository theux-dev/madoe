package com.mangareader.app.data

import com.mangareader.app.ui.reader.DOUBLE_TAP_ZOOM
import com.mangareader.app.ui.reader.clampToWindow
import com.mangareader.app.ui.reader.doubleTapScale
import com.mangareader.app.ui.reader.focusedTranslation
import com.mangareader.app.ui.reader.maxPan
import com.mangareader.app.ui.reader.panWithinWindow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confere a matemática do zoom por toque duplo e do zoom com rolagem da lista. */
class ZoomWindowTest {
    private val eps = 0.001f

    private fun near(expected: Float, actual: Float) =
        assertTrue("esperava $expected, veio $actual", kotlin.math.abs(expected - actual) <= eps)

    @Test fun doubleTapZoomsInWhenThereIsNoZoom() {
        assertEquals(DOUBLE_TAP_ZOOM, doubleTapScale(1f))
        assertEquals(DOUBLE_TAP_ZOOM, doubleTapScale(1.03f))
    }

    @Test fun doubleTapGoesBackToTheFitWhenZoomed() {
        assertEquals(1f, doubleTapScale(DOUBLE_TAP_ZOOM))
        assertEquals(1f, doubleTapScale(4f))
        assertEquals(1f, doubleTapScale(1.2f))
    }

    @Test fun maxPanGrowsWithTheZoomAndNeverGoesNegative() {
        near(100f, maxPan(content = 1000f, viewport = 800f, scale = 1f))
        near(600f, maxPan(content = 1000f, viewport = 800f, scale = 2f))
        near(0f, maxPan(content = 500f, viewport = 800f, scale = 1f))
    }

    @Test fun windowOffsetStaysBetweenTheOppositeEdgeAndTheCorner() {
        near(0f, clampToWindow(50f, viewport = 1000f, scale = 2f))
        near(-1000f, clampToWindow(-3000f, viewport = 1000f, scale = 2f))
        near(-400f, clampToWindow(-400f, viewport = 1000f, scale = 2f))
        near(0f, clampToWindow(-10f, viewport = 1000f, scale = 1f))
    }

    @Test fun panInsideTheWindowLeavesNoOverflow() {
        val r = panWithinWindow(offset = -300f, delta = 100f, viewport = 1000f, scale = 2f)
        near(-200f, r.offset)
        near(0f, r.overflow)
    }

    @Test fun draggingDownPastTheTopTurnsIntoScrollingBack() {
        val r = panWithinWindow(offset = -20f, delta = 70f, viewport = 1000f, scale = 2f)
        near(0f, r.offset)
        near(50f, r.overflow)
        // a lista rola para trás: valor negativo, em pixels da lista (tela / zoom)
        near(-25f, -r.overflow / 2f)
    }

    @Test fun draggingUpPastTheBottomTurnsIntoScrollingForward() {
        val r = panWithinWindow(offset = -980f, delta = -50f, viewport = 1000f, scale = 2f)
        near(-1000f, r.offset)
        near(-30f, r.overflow)
        near(15f, -r.overflow / 2f)
    }

    @Test fun zoomingKeepsThePointUnderTheFingers() {
        // ponto da tela sob os dedos antes e depois da ampliação (origem no canto)
        val finger = 300f
        val oldScale = 1f; val oldOffset = 0f
        val newScale = 2.5f
        val newOffset = focusedTranslation(oldOffset, finger, newScale / oldScale)
        val contentBefore = (finger - oldOffset) / oldScale
        near(finger, newOffset + contentBefore * newScale)
    }

    @Test fun zoomingBackOutFromTheCornerStaysInsideTheWindow() {
        val offset = clampToWindow(focusedTranslation(-900f, 500f, 1f / 2.5f), viewport = 1000f, scale = 1f)
        near(0f, offset)
    }
}
