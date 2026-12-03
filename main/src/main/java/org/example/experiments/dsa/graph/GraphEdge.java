package org.example.experiments.dsa.graph;

public interface GraphEdge<V> extends Comparable<Double> {
    V to();

    V from();

    double weight();

    @Override
    default int compareTo(Double other) {
        return Double.compare(weight(), other);
    }
}
