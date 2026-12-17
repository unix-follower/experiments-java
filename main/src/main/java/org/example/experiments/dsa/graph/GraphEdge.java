package org.example.experiments.dsa.graph;

public interface GraphEdge<V, E> extends Comparable<E> {
    V to();

    V from();

    double weight();

    @Override
    default int compareTo(E other) {
        if (other instanceof Double x) {
            return Double.compare(weight(), x);
        }
        throw new UnsupportedOperationException();
    }
}
