package com.erhodes.falloutapp

import com.erhodes.falloutapp.data.ItemDataSource
import com.erhodes.falloutapp.model.BasicItem
import com.erhodes.falloutapp.model.ItemContainer
import com.erhodes.falloutapp.model.StackableItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ItemContainerTests {

    // Load 3, plain item.
    private fun computer() = BasicItem(ItemDataSource.getItemTemplateById(ID_COMPUTER))

    // 50 caps to a point of load.
    private fun caps(count: Int) =
        StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), count)

    // 10 parts to a point of load.
    private fun parts(count: Int) =
        StackableItem(ItemDataSource.getItemTemplateById(ItemDataSource.ID_PARTS), count)

    @Test
    fun addItemUpdatesContentsAndLoad() {
        val container = ItemContainer(maxLoad = 10)
        val computer = computer()

        assertTrue(container.add(computer))

        assertEquals(listOf(computer), container.items.toList())
        assertEquals(3, container.currentLoad)
        assertEquals(7, container.remainingLoad)
    }

    @Test
    fun addRefusedWhenOverMaxLoad() {
        val container = ItemContainer(maxLoad = 5)
        val first = computer()
        container.add(first)

        assertFalse(container.canAdd(computer()))
        assertFalse(container.add(computer()))

        assertEquals(listOf(first), container.items.toList())
        assertEquals(3, container.currentLoad)
    }

    @Test
    fun addAllowedUpToExactlyMaxLoad() {
        val container = ItemContainer(maxLoad = 6)

        assertTrue(container.add(computer()))
        assertTrue(container.add(computer()))

        assertEquals(6, container.currentLoad)
    }

    @Test
    fun stackableMergesIntoExistingStack() {
        val container = ItemContainer(maxLoad = 10)
        val stored = caps(20)
        container.add(stored)
        val incoming = caps(15)

        assertTrue(container.add(incoming))

        assertEquals(1, container.items.size)
        assertSame(stored, container.items[0])
        assertEquals(35, stored.count)
        assertTrue(container.items.none { it === incoming })
    }

    @Test
    fun differentStackablesStaySeparate() {
        val container = ItemContainer(maxLoad = 10)
        val caps = caps(20)
        val parts = parts(5)

        container.add(caps)
        container.add(parts)

        assertEquals(listOf(caps, parts), container.items.toList())
    }

    @Test
    fun mergeRefusedWhenOverMaxLoad() {
        // 30 caps is 1 load; merging another 30 makes 60, which rounds up to 2.
        val container = ItemContainer(maxLoad = 1)
        val stored = caps(30)
        container.add(stored)

        assertFalse(container.add(caps(30)))

        assertEquals(30, stored.count)
        assertEquals(1, container.currentLoad)
    }

    @Test
    fun mergeWithinSameLoadPointIsAllowed() {
        // 20 + 30 caps is 50, still a single point of load.
        val container = ItemContainer(maxLoad = 1)
        val stored = caps(20)
        container.add(stored)

        assertTrue(container.add(caps(30)))

        assertEquals(50, stored.count)
        assertEquals(1, container.currentLoad)
    }

    @Test
    fun addingSameInstanceTwiceIsRefused() {
        val container = ItemContainer(maxLoad = 10)
        val computer = computer()
        container.add(computer)

        assertFalse(container.add(computer))

        assertEquals(1, container.items.size)
    }

    @Test
    fun removeTakesItemOut() {
        val container = ItemContainer(maxLoad = 10)
        val computer = computer()
        container.add(computer)

        assertTrue(container.remove(computer))

        assertTrue(container.items.isEmpty())
        assertEquals(0, container.currentLoad)
    }

    @Test
    fun removeMatchesByIdentity() {
        val container = ItemContainer(maxLoad = 10)
        container.add(computer())

        // Same template, different item.
        assertFalse(container.remove(computer()))

        assertEquals(1, container.items.size)
    }

    @Test
    fun removeQuantitySplitsStack() {
        val container = ItemContainer(maxLoad = 10)
        val stored = parts(25)
        container.add(stored)

        val taken = container.removeQuantity(stored, 10)

        assertEquals(10, taken?.count)
        assertNotSame(stored, taken)
        assertEquals(ItemDataSource.ID_PARTS, taken?.template?.id)
        assertEquals(15, stored.count)
        assertSame(stored, container.items[0])
    }

    @Test
    fun removeQuantityOfWholeStackRemovesIt() {
        val container = ItemContainer(maxLoad = 10)
        val stored = parts(25)
        container.add(stored)

        val taken = container.removeQuantity(stored, 25)

        assertSame(stored, taken)
        assertTrue(container.items.isEmpty())
    }

    @Test
    fun removeQuantityRejectsInvalidAmounts() {
        val container = ItemContainer(maxLoad = 10)
        val stored = parts(25)
        container.add(stored)

        assertNull(container.removeQuantity(stored, 0))
        assertNull(container.removeQuantity(stored, -1))
        assertNull(container.removeQuantity(stored, 26))

        assertEquals(25, stored.count)
        assertEquals(1, container.items.size)
    }

    @Test
    fun removeQuantityRejectsStackNotInContainer() {
        val container = ItemContainer(maxLoad = 10)
        val stored = parts(25)
        container.add(stored)
        val elsewhere = parts(25)

        assertNull(container.removeQuantity(elsewhere, 5))

        assertEquals(25, elsewhere.count)
        assertEquals(25, stored.count)
    }

    @Test
    fun addNewStackableMergesIntoExistingStack() {
        val container = ItemContainer(maxLoad = 10)
        val stored = caps(20)
        container.add(stored)

        val added = container.addNew(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 30)

        assertEquals(30, added)
        assertEquals(1, container.items.size)
        assertEquals(50, stored.count)
    }

    @Test
    fun addNewNonStackableAddsSeparateItems() {
        val container = ItemContainer(maxLoad = 10)

        val added = container.addNew(ItemDataSource.getItemTemplateById(ID_COMPUTER), 3)

        assertEquals(3, added)
        assertEquals(3, container.items.size)
        assertEquals(3, container.items.toSet().size)
        assertEquals(9, container.currentLoad)
    }

    @Test
    fun addNewKeepsWhatFitsWhenOnlySomeDo() {
        val container = ItemContainer(maxLoad = 7)

        val added = container.addNew(ItemDataSource.getItemTemplateById(ID_COMPUTER), 5)

        assertEquals(2, added)
        assertEquals(2, container.items.size)
        assertEquals(6, container.currentLoad)
    }

    @Test
    fun addNewReturnsZeroWhenNothingFits() {
        val container = ItemContainer(maxLoad = 2)

        assertEquals(0, container.addNew(ItemDataSource.getItemTemplateById(ID_COMPUTER), 1))
        // 150 caps is 3 load.
        assertEquals(0, container.addNew(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), 150))

        assertTrue(container.items.isEmpty())
    }

    @Test
    fun addNewIgnoresQuantityBelowOne() {
        val container = ItemContainer(maxLoad = 10)

        assertEquals(0, container.addNew(ItemDataSource.getItemTemplateById(ID_COMPUTER), 0))
        assertEquals(0, container.addNew(ItemDataSource.getItemTemplateById(ItemDataSource.ID_CAPS), -5))

        assertTrue(container.items.isEmpty())
    }

    private companion object {
        const val ID_COMPUTER = 3001
    }
}
