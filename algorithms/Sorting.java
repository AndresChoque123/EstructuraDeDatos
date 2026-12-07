package com.snake.algorithms;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Algoritmos de ordenamiento implementados desde cero.
 *
 * <p>Se usa <b>Merge Sort</b> para clasificar las puntuaciones del ranking: es estable
 * (los empates conservan su orden) y su costo es O(n log n) en el peor caso, a diferencia
 * de QuickSort, que puede degradarse a O(n²). Es además recursivo.
 */
public final class Sorting {

    private Sorting() {
    }

    /**
     * Ordena {@code array} in situ según {@code comparator}.
     * Tiempo O(n log n), espacio adicional O(n).
     */
    public static <T> void mergeSort(T[] array, Comparator<? super T> comparator) {
        if (array.length < 2) {
            return;
        }
        T[] aux = Arrays.copyOf(array, array.length);
        sort(array, aux, 0, array.length - 1, comparator);
    }

    /** Caso base: segmento de 0 o 1 elementos. Caso recursivo: ordenar mitades y mezclar. */
    private static <T> void sort(T[] array, T[] aux, int low, int high, Comparator<? super T> cmp) {
        if (low >= high) {
            return;
        }
        int mid = low + (high - low) / 2;
        sort(array, aux, low, mid, cmp);
        sort(array, aux, mid + 1, high, cmp);
        merge(array, aux, low, mid, high, cmp);
    }

    private static <T> void merge(T[] array, T[] aux, int low, int mid, int high, Comparator<? super T> cmp) {
        System.arraycopy(array, low, aux, low, high - low + 1);
        int i = low;
        int j = mid + 1;
        for (int k = low; k <= high; k++) {
            if (i > mid) {
                array[k] = aux[j++];
            } else if (j > high) {
                array[k] = aux[i++];
            } else if (cmp.compare(aux[j], aux[i]) < 0) {
                array[k] = aux[j++];
            } else {
                array[k] = aux[i++]; // <= conserva el orden original: estabilidad
            }
        }
    }
}
