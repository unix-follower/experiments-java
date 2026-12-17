package org.example.experiments.dsa.graph;

public interface WeightedGraphEdge extends GraphEdge<Integer, WeightedGraphEdge> {
    @Override
    default int compareTo(WeightedGraphEdge other) {
        return Double.compare(weight(), other.weight());
    }
}
