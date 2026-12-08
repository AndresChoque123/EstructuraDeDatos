package com.snake.structures;

import org.junit.Test;

import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class StructuresTest {

    @Test
    public void listAddAndRemoveFromBothEnds() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        list.addLast(2);
        list.addFirst(1);
        list.addLast(3);
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.getFirst());
        assertEquals(Integer.valueOf(3), list.getLast());
        assertEquals(Integer.valueOf(3), list.removeLast());
        assertEquals(Integer.valueOf(1), list.removeFirst());
        assertEquals(Integer.valueOf(2), list.removeLast());
        assertTrue(list.isEmpty());
    }

    @Test
    public void listGetByIndexAndIteration() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        for (int i = 0; i < 7; i++) {
            list.addLast(i);
        }
        for (int i = 0; i < 7; i++) {
            assertEquals(Integer.valueOf(i), list.get(i));
        }
        int expected = 0;
        for (int value : list) {
            assertEquals(expected++, value);
        }
        assertArrayEquals(new Integer[]{0, 1, 2, 3, 4, 5, 6}, list.toArray(new Integer[0]));
    }

    @Test(expected = NoSuchElementException.class)
    public void listRemoveFromEmptyThrows() {
        new DoublyLinkedList<String>().removeLast();
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void listGetOutOfRangeThrows() {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("a");
        list.get(1);
    }

    @Test
    public void listBecomesEmptyAndReusableAfterRemovingEverything() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        list.addFirst(1);
        list.removeFirst();
        list.addLast(9);
        assertEquals(Integer.valueOf(9), list.getFirst());
        assertEquals(Integer.valueOf(9), list.getLast());
        assertEquals(1, list.size());
    }

    @Test
    public void queueIsFifo() {
        LinkedQueue<String> q = new LinkedQueue<>();
        q.enqueue("a");
        q.enqueue("b");
        q.enqueue("c");
        assertEquals("a", q.peek());
        assertEquals("c", q.peekLast());
        assertEquals("a", q.dequeue());
        assertEquals("b", q.dequeue());
        assertEquals("c", q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test(expected = NoSuchElementException.class)
    public void queueDequeueEmptyThrows() {
        new LinkedQueue<Integer>().dequeue();
    }

    @Test
    public void matrixStoresValuesAndChecksBounds() {
        Matrix<String> m = new Matrix<>(2, 3, "x");
        assertEquals("x", m.get(1, 2));
        m.set(1, 2, "y");
        assertEquals("y", m.get(1, 2));
        assertTrue(m.inBounds(0, 0));
        assertFalse(m.inBounds(2, 0));
        assertFalse(m.inBounds(0, -1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void matrixGetOutOfBoundsThrows() {
        new Matrix<Integer>(2, 2, 0).get(2, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void matrixRejectsInvalidSize() {
        new Matrix<Integer>(0, 5, 0);
    }
}
