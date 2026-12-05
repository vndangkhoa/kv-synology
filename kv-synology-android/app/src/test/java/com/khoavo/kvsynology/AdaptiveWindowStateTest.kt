package com.khoavo.kvsynology

import com.khoavo.kvsynology.presentation.adaptive.DeviceFormFactor
import com.khoavo.kvsynology.presentation.adaptive.FoldPosture
import com.khoavo.kvsynology.presentation.adaptive.HeightClass
import com.khoavo.kvsynology.presentation.adaptive.WidthClass
import com.khoavo.kvsynology.presentation.adaptive.computeWindowState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveWindowStateTest {

    @Test
    fun `width class boundaries match Material adaptive spec`() {
        assertEquals(WidthClass.Compact, WidthClass.forWidthDp(320))
        assertEquals(WidthClass.Compact, WidthClass.forWidthDp(392))
        assertEquals(WidthClass.Compact, WidthClass.forWidthDp(599))
        assertEquals(WidthClass.Medium, WidthClass.forWidthDp(600))
        assertEquals(WidthClass.Medium, WidthClass.forWidthDp(700))
        assertEquals(WidthClass.Medium, WidthClass.forWidthDp(839))
        assertEquals(WidthClass.Expanded, WidthClass.forWidthDp(840))
        assertEquals(WidthClass.Expanded, WidthClass.forWidthDp(1280))
    }

    @Test
    fun `height class boundaries classify compact medium and expanded`() {
        assertEquals(HeightClass.Compact, HeightClass.forHeightDp(400))
        assertEquals(HeightClass.Medium, HeightClass.forHeightDp(480))
        assertEquals(HeightClass.Medium, HeightClass.forHeightDp(899))
        assertEquals(HeightClass.Expanded, HeightClass.forHeightDp(900))
    }

    @Test
    fun `compact phone uses bottom bar and single-column cards`() {
        val state = computeWindowState(widthDp = 392, heightDp = 850)
        assertEquals(WidthClass.Compact, state.widthClass)
        assertEquals(DeviceFormFactor.Mobile, state.formFactor)
        assertTrue(state.isCompact)
        assertFalse(state.isWide)
        assertFalse(state.isDesktop)
        assertTrue(state.useBottomBar)
        assertFalse(state.useNavigationRail)
        assertFalse(state.usePermanentSidebar)
        assertFalse(state.isTwoPane)
        assertEquals(2, state.metricGridColumns)
        assertEquals(1, state.cardGridColumns)
        assertEquals(FoldPosture.Flat, state.foldPosture)
    }

    @Test
    fun `cover foldable uses compact navigation`() {
        val state = computeWindowState(widthDp = 320, heightDp = 840)
        assertEquals(WidthClass.Compact, state.widthClass)
        assertEquals(DeviceFormFactor.Mobile, state.formFactor)
        assertTrue(state.useBottomBar)
        assertFalse(state.useNavigationRail)
        assertEquals(1, state.cardGridColumns)
    }

    @Test
    fun `unfolded foldable portrait uses navigation rail and 2-col cards`() {
        val state = computeWindowState(widthDp = 700, heightDp = 840)
        assertEquals(WidthClass.Medium, state.widthClass)
        assertEquals(DeviceFormFactor.Foldable, state.formFactor)
        assertTrue(state.isWide)
        assertFalse(state.useBottomBar)
        assertTrue(state.useNavigationRail)
        assertFalse(state.usePermanentSidebar)
        assertEquals(4, state.metricGridColumns)
        assertEquals(2, state.cardGridColumns)
    }

    @Test
    fun `tablet landscape uses permanent sidebar and two-pane layout`() {
        val state = computeWindowState(widthDp = 1024, heightDp = 768)
        assertEquals(WidthClass.Expanded, state.widthClass)
        assertEquals(DeviceFormFactor.Tablet, state.formFactor)
        assertTrue(state.isLandscape)
        assertFalse(state.isDesktop)
        assertFalse(state.useBottomBar)
        assertFalse(state.useNavigationRail)
        assertTrue(state.usePermanentSidebar)
        assertTrue(state.isTwoPane)
        assertEquals(4, state.metricGridColumns)
        assertEquals(2, state.cardGridColumns)
        assertEquals(252, state.sidebarWidthDp)
    }

    @Test
    fun `expanded 1280x800 keeps two-column cards and permanent sidebar`() {
        val state = computeWindowState(widthDp = 1280, heightDp = 800)
        assertEquals(WidthClass.Expanded, state.widthClass)
        assertTrue(state.isLandscape)
        assertFalse(state.useBottomBar)
        assertFalse(state.useNavigationRail)
        assertTrue(state.usePermanentSidebar)
        assertTrue(state.isTwoPane)
        assertEquals(4, state.metricGridColumns)
        assertEquals(2, state.cardGridColumns)
    }

    @Test
    fun `desktop 1440x900 enables desktop density and 3-column cards`() {
        val state = computeWindowState(widthDp = 1440, heightDp = 900)
        assertEquals(WidthClass.Expanded, state.widthClass)
        assertEquals(HeightClass.Expanded, state.heightClass)
        assertEquals(DeviceFormFactor.Desktop, state.formFactor)
        assertTrue(state.isDesktop)
        assertTrue(state.usePermanentSidebar)
        assertTrue(state.isTwoPane)
        assertEquals(4, state.metricGridColumns)
        assertEquals(3, state.cardGridColumns)
        assertEquals(272, state.sidebarWidthDp)
        assertEquals(1440, state.maxContentWidthDp)
        assertEquals(32, state.contentHorizontalPaddingDp)
    }

    @Test
    fun `foldable book posture exposes vertical hinge bounds and two-pane`() {
        val state = computeWindowState(
            widthDp = 720,
            heightDp = 840,
            isHalfOpened = true,
            isHorizontalHinge = false,
            hingeTopDp = 0f,
            hingeHeightDp = 840f,
            hingeStartDp = 352f,
            hingeWidthDp = 16f
        )
        assertEquals(FoldPosture.Book, state.foldPosture)
        assertEquals(DeviceFormFactor.Foldable, state.formFactor)
        assertTrue(state.isBook)
        assertFalse(state.isTabletop)
        assertTrue(state.isTwoPane)
        assertEquals(352f, state.hingeStartDp)
        assertEquals(16f, state.hingeWidthDp)
        assertEquals(0f, state.hingeTopDp)
    }

    @Test
    fun `foldable tabletop posture exposes horizontal hinge bounds`() {
        val state = computeWindowState(
            widthDp = 840,
            heightDp = 720,
            isHalfOpened = true,
            isHorizontalHinge = true,
            hingeTopDp = 350f,
            hingeHeightDp = 20f,
            hingeStartDp = 0f,
            hingeWidthDp = 840f
        )
        assertEquals(FoldPosture.Tabletop, state.foldPosture)
        assertEquals(DeviceFormFactor.Foldable, state.formFactor)
        assertTrue(state.isTabletop)
        assertFalse(state.isBook)
        assertEquals(350f, state.hingeTopDp)
        assertEquals(20f, state.hingeHeightDp)
        assertEquals(0f, state.hingeWidthDp)
    }
}
