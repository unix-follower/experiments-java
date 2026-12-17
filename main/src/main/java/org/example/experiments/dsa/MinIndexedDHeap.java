package org.example.experiments.dsa;

import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Objects;

import static java.lang.Math.max;
import static java.lang.Math.min;

/**
 * A D-ary heap
 */
public class MinIndexedDHeap<T extends Comparable<T>> {
    private final int elementsMaxNumber;
    private final int nodeDegree;
    private final int[] lookupChildIndexes;
    private final int[] lookupParentIndexes;

    private int size;

    /**
     * Maps Key Indexes (KI) to where the position of that
     * key is represented in the priority queue in the domain [0, size).
     */
    public final int[] positionMap;

    /**
     * Stores the indexes of the keys in the range [0, size) which makes up the priority queue.
     * inverseMap and positionMap are inverses of each other,
     * so: positionMap[inverseMap[i]] = inverseMap[positionMap[i]] = i
     */
    public final int[] inverseMap;

    /**
     * The values associated with the keys.This array is indexed by the key indexes (KI).
     */
    public final Object[] values;

    public MinIndexedDHeap(int degree, int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize <= 0");
        }

        this.nodeDegree = max(2, degree);
        elementsMaxNumber = max(this.nodeDegree + 1, maxSize);

        inverseMap = new int[elementsMaxNumber];
        positionMap = new int[elementsMaxNumber];
        lookupChildIndexes = new int[elementsMaxNumber];
        lookupParentIndexes = new int[elementsMaxNumber];
        values = new Object[elementsMaxNumber];

        for (int i = 0; i < elementsMaxNumber; i++) {
            lookupParentIndexes[i] = (i - 1) / this.nodeDegree;
            lookupChildIndexes[i] = i * this.nodeDegree + 1;
            positionMap[i] = inverseMap[i] = -1;
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean contains(int ki) {
        keyInBoundsOrThrow(ki);
        return positionMap[ki] != -1;
    }

    public int peekMinKeyIndex() {
        isNotEmptyOrThrow();
        return inverseMap[0];
    }

    public int pollMinKeyIndex() {
        final int minKI = peekMinKeyIndex();
        delete(minKI);
        return minKI;
    }

    @SuppressWarnings("unchecked")
    public T peekMinValue() {
        isNotEmptyOrThrow();
        return (T) values[inverseMap[0]];
    }

    public T pollMinValue() {
        final T minValue = peekMinValue();
        delete(peekMinKeyIndex());
        return minValue;
    }

    public void insert(int ki, T value) {
        if (contains(ki)) {
            throw new IllegalArgumentException("index already exists; received: " + ki);
        }
        Objects.requireNonNull(value);
        positionMap[ki] = size;
        inverseMap[size] = ki;
        values[ki] = value;
        swim(size++);
    }

    @SuppressWarnings("unchecked")
    public T valueOf(int ki) {
        keyExistsOrThrow(ki);
        return (T) values[ki];
    }

    @SuppressWarnings("unchecked")
    public T delete(int ki) {
        keyExistsOrThrow(ki);
        final int i = positionMap[ki];
        swap(i, --size);
        sink(i);
        swim(i);
        T value = (T) values[ki];
        values[ki] = null;
        positionMap[ki] = -1;
        inverseMap[size] = -1;
        return value;
    }

    @SuppressWarnings("unchecked")
    public T update(int ki, T value) {
        keyExistsAndValueNotNullOrThrow(ki, value);
        final int i = positionMap[ki];
        T oldValue = (T) values[ki];
        values[ki] = value;
        sink(i);
        swim(i);
        return oldValue;
    }

    /**
     * Strictly decreases the value associated with KI to 'value'
     */
    public void decrease(int ki, T value) {
        keyExistsAndValueNotNullOrThrow(ki, value);
        if (less(value, values[ki])) {
            values[ki] = value;
            swim(positionMap[ki]);
        }
    }

    /**
     * Strictly increases the value associated with KI to 'value'
     */
    public void increase(int ki, T value) {
        keyExistsAndValueNotNullOrThrow(ki, value);
        if (less(values[ki], value)) {
            values[ki] = value;
            sink(positionMap[ki]);
        }
    }

    private void sink(int index) {
        int i = index;
        for (int j = minChild(i); j != -1; ) {
            swap(i, j);
            i = j;
            j = minChild(i);
        }
    }

    private void swim(int index) {
        int i = index;
        while (less(i, lookupParentIndexes[i])) {
            swap(i, lookupParentIndexes[i]);
            i = lookupParentIndexes[i];
        }
    }

    /**
     * From the parent node at index i find the minimum child below it
     */
    private int minChild(int parentNodeIndex) {
        int i = parentNodeIndex;
        int index = -1;
        final int from = lookupChildIndexes[i];
        final int to = min(size, from + nodeDegree);
        for (int j = from; j < to; j++) {
            if (less(j, i)) {
                index = i = j;
            }
        }
        return index;
    }

    private void swap(int i, int j) {
        positionMap[inverseMap[j]] = i;
        positionMap[inverseMap[i]] = j;
        final int tmp = inverseMap[i];
        inverseMap[i] = inverseMap[j];
        inverseMap[j] = tmp;
    }

    /**
     * Tests if the value of node i < node j
     */
    @SuppressWarnings("unchecked")
    private boolean less(int i, int j) {
        return ((Comparable<? super T>) values[inverseMap[i]]).compareTo((T) values[inverseMap[j]]) < 0;
    }

    @SuppressWarnings("unchecked")
    private boolean less(Object obj1, Object obj2) {
        return ((Comparable<? super T>) obj1).compareTo((T) obj2) < 0;
    }

    @Override
    public String toString() {
        final var inverses = new ArrayList<Integer>(size);
        for (int i = 0; i < size; i++) {
            inverses.add(inverseMap[i]);
        }
        return inverses.toString();
    }

    private void isNotEmptyOrThrow() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue underflow");
        }
    }

    private void keyExistsAndValueNotNullOrThrow(int ki, Object value) {
        keyExistsOrThrow(ki);
        Objects.requireNonNull(value);
    }

    private void keyExistsOrThrow(int ki) {
        if (!contains(ki)) {
            throw new NoSuchElementException("Index does not exist; received: " + ki);
        }
    }

    private void keyInBoundsOrThrow(int ki) {
        if (ki < 0 || ki >= elementsMaxNumber) {
            throw new IllegalArgumentException("Key index out of bounds; received: " + ki);
        }
    }
}
