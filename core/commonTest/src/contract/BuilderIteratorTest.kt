/*
 * Copyright 2016-2026 JetBrains s.r.o.
 * Use of this source code is governed by the Apache 2.0 License that can be found in the LICENSE.txt file.
 */

package tests.contract

import kotlinx.collections.immutable.persistentHashMapOf
import kotlinx.collections.immutable.persistentHashSetOf
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BuilderIteratorTest {

    @Test
    fun `hash map iterator explains when remove is allowed`() {
        assertRemoveRequiresNext(persistentHashMapOf(1 to "a").builder().entries.iterator())
    }

    @Test
    fun `ordered map iterator explains when remove is allowed`() {
        assertRemoveRequiresNext(persistentMapOf(1 to "a").builder().entries.iterator())
    }

    @Test
    fun `hash set iterator explains when remove is allowed`() {
        assertRemoveRequiresNext(persistentHashSetOf(1).builder().iterator())
    }

    @Test
    fun `ordered set iterator explains when remove is allowed`() {
        assertRemoveRequiresNext(persistentSetOf(1).builder().iterator())
    }

    private fun assertRemoveRequiresNext(iterator: MutableIterator<*>) {
        val message = "Call next() before remove()."
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.remove() }.message)
        val _ = iterator.next()
        iterator.remove()
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.remove() }.message)
    }

    @Test
    fun `list iterator explains when remove is allowed`() {
        val iterator = persistentListOf(1).builder().listIterator(1)
        val message = "Call next() or previous() before remove()."
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.remove() }.message)
        assertEquals(1, iterator.previous())
        iterator.remove()
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.remove() }.message)
    }

    @Test
    fun `list iterator explains when set is allowed`() {
        val builder = persistentListOf(1).builder()
        val iterator = builder.listIterator()
        val message = "Call next() or previous() before set()."
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.set(2) }.message)
        assertEquals(1, iterator.next())
        iterator.add(2)
        assertEquals(message, assertFailsWith<IllegalStateException> { iterator.set(3) }.message)
        assertEquals(2, iterator.previous())
        iterator.set(3)
        assertEquals(listOf(1, 3), builder.build())
    }
}
