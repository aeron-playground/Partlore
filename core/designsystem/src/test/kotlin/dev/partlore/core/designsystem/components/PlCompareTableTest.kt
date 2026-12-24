package dev.partlore.core.designsystem.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import dev.partlore.core.designsystem.theme.PartloreTheme
import dev.partlore.core.testing.registerComponentActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlCompareTableTest {
    private val compose = createComposeRule()

    @get:Rule val rules: RuleChain = RuleChain.outerRule(registerComponentActivity()).around(compose)

    private val names = listOf("Example DevBoard V1", "Example Classic Board")
    private val logic = PlCompareRow("Logic level", listOf("3.3 V", null), differs = true)

    private fun show(row: PlCompareRow, layout: PlCompareLayout = PlCompareLayout.Columns) =
        compose.setContent { PartloreTheme { PlCompareRowItem(row, names, layout) } }

    @Test
    fun aMissingValueReadsNotListed() {
        show(logic)
        compose.onNodeWithText("Not listed").assertExists()
    }

    @Test
    fun aDifferentRowSaysSoToTalkBack() {
        show(logic)
        compose.onNode(hasContentDescription("Differs", substring = true)).assertExists()
        compose.onNode(hasContentDescription("Example Classic Board: Not listed", substring = true)).assertExists()
    }

    @Test
    fun anAbsoluteMaxRowSaysSoToTalkBack() {
        compose.setContent {
            PartloreTheme { PlCompareRowItem(logic, names, PlCompareLayout.Columns, absoluteMax = true) }
        }
        compose.onNode(
            hasContentDescription("Logic level, absolute maximum. Differs.", substring = true),
        ).assertExists()
    }

    @Test
    fun aSameRowDoesNotSayDiffers() {
        show(PlCompareRow("Wi-Fi", listOf("802.11 b/g/n", "802.11 b/g/n"), differs = false))
        compose.onNode(hasContentDescription("Wi-Fi", substring = true)).assertExists()
        compose.onAllNodes(hasContentDescription("Differs", substring = true)).assertCountEquals(0)
    }

    @Test
    fun stackedRowsNameEachPart() {
        show(logic, PlCompareLayout.Stacked)
        compose.onNodeWithText("Example DevBoard V1: 3.3 V").assertExists()
    }

    @Test
    fun columnRowsLeaveNamesToTheHeader() {
        show(logic)
        compose.onAllNodesWithText("Example DevBoard V1: 3.3 V").assertCountEquals(0)
    }

    @Test fun bigTextStacks() = assertEquals(PlCompareLayout.Stacked, plCompareLayout(900.dp, 2f))

    @Test fun wideScreensGetALabelColumn() = assertEquals(PlCompareLayout.LabelColumn, plCompareLayout(600.dp, 1f))

    @Test fun phonesGetColumns() = assertEquals(PlCompareLayout.Columns, plCompareLayout(411.dp, 1.3f))
}
