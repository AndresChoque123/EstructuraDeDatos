package com.snake.structures;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista doblemente enlazada genérica, implementada desde cero.
 *
 * <p>Se usa para representar el <b>cuerpo de la serpiente</b> (cabeza = primer nodo,
 * cola = último nodo) y para guardar el <b>historial de puntuaciones</b>.
 * Mover la serpiente es {@code addFirst} (nueva cabeza) + {@code removeLast} (cola),
 * ambas operaciones O(1) gracias a los punteros {@code head} y {@code tail}.
 *
 * @param <T> tipo de los elementos
 */
public class DoublyLinkedList<T> implements Iterable<T> {

    private static final class Node<T> {
        private final T value;
        private Node<T> prev;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /** Inserta al inicio. O(1). */
    public void addFirst(T value) {
        Node<T> node = new Node<>(value);
        if (head == null) {
            head = tail = node;
        } else {
            node.next = head;
            head.prev = node;
            head = node;
        }
        size++;
    }

    /** Inserta al final. O(1). */
    public void addLast(T value) {
        Node<T> node = new Node<>(value);
        if (tail == null) {
            head = tail = node;
        } else {
            node.prev = tail;
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** Elimina y devuelve el primer elemento. O(1). */
    public T removeFirst() {
        if (head == null) {
            throw new NoSuchElementException("La lista está vacía");
        }
        Node<T> node = head;
        head = node.next;
        if (head == null) {
            tail = null;
        } else {
            head.prev = null;
        }
        size--;
        return node.value;
    }

    /** Elimina y devuelve el último elemento. O(1) (es el beneficio de ser doblemente enlazada). */
    public T removeLast() {
        if (tail == null) {
            throw new NoSuchElementException("La lista está vacía");
        }
        Node<T> node = tail;
        tail = node.prev;
        if (tail == null) {
            head = null;
        } else {
            tail.next = null;
        }
        size--;
        return node.value;
    }

    public T getFirst() {
        if (head == null) {
            throw new NoSuchElementException("La lista está vacía");
        }
        return head.value;
    }

    public T getLast() {
        if (tail == null) {
            throw new NoSuchElementException("La lista está vacía");
        }
        return tail.value;
    }

    /** Acceso por índice. O(n), recorriendo desde el extremo más cercano. */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Índice " + index + ", tamaño " + size);
        }
        Node<T> current;
        if (index < size / 2) {
            current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
        } else {
            current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
        }
        return current.value;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = tail = null;
        size = 0;
    }

    /** Copia los elementos (de cabeza a cola) en el arreglo dado. O(n). */
    public T[] toArray(T[] target) {
        T[] result = target.length >= size
                ? target
                : java.util.Arrays.copyOf(target, size);
        int i = 0;
        for (T value : this) {
            result[i++] = value;
        }
        return result;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }
}
