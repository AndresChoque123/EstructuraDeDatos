package com.snake.structures;

import java.util.NoSuchElementException;

/**
 * Cola FIFO genérica basada en nodos enlazados, implementada desde cero.
 *
 * <p>En el juego guarda los <b>movimientos pendientes</b>: si el jugador pulsa
 * dos teclas entre un tick y otro, ninguna se pierde; se ejecutan en orden.
 *
 * @param <T> tipo de los elementos
 */
public class LinkedQueue<T> {

    private static final class Node<T> {
        private final T value;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    /** Encola al final. O(1). */
    public void enqueue(T value) {
        Node<T> node = new Node<>(value);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    /** Desencola del frente. O(1). */
    public T dequeue() {
        if (front == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        T value = front.value;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return value;
    }

    /** Elemento del frente sin extraerlo. */
    public T peek() {
        if (front == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        return front.value;
    }

    /** Último elemento encolado sin extraerlo (útil para validar giros de 180°). */
    public T peekLast() {
        if (rear == null) {
            throw new NoSuchElementException("La cola está vacía");
        }
        return rear.value;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        front = rear = null;
        size = 0;
    }
}
