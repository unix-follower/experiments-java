package org.example.experiments.dsa.graph;

import org.example.experiments.dsa.UnionFind;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Boruvka's Minimum Spanning Tree Algorithm — Edge List
 * <p>Time: O(E log V)</p>
 * Space: O(V + E)
 */
public class BoruvkaAlgorithm {
    private final int totalVertices;
    private final WeightedEdge[] graph;
    private boolean executed;
    private boolean mstExists;
    private double minCostSum;
    private final List<WeightedEdge> mst;

    public BoruvkaAlgorithm(int totalVertices, WeightedEdge[] graph) {
        if (graph == null) {
            throw new IllegalArgumentException();
        }
        this.graph = graph;
        this.totalVertices = totalVertices;
        this.mst = new ArrayList<>();
    }

    /**
     * @return the edges in the MST, or empty if the graph is disconnected.
     */
    public Optional<List<WeightedEdge>> getMst() {
        execute();
        return mstExists ? Optional.of(mst) : Optional.empty();
    }

    /**
     * @return the total cost of the MST, or empty if the graph is disconnected.
     */
    public OptionalDouble getMstCost() {
        execute();
        return mstExists ? OptionalDouble.of(minCostSum) : OptionalDouble.empty();
    }

    private void addCheapestEdges(WeightedEdge[] cheapest, WeightedEdge edge, int root1, int root2) {
        if (cheapest[root1] == null || edge.weight() < cheapest[root1].weight()) {
            cheapest[root1] = edge;
        }
        if (cheapest[root2] == null || edge.weight() < cheapest[root2].weight()) {
            cheapest[root2] = edge;
        }
    }

    private WeightedEdge[] findMinWeights(UnionFind unionFind) {
        final var cheapest = new WeightedEdge[totalVertices];
        // For each component, find the minimum-weight edge crossing to another component
        for (var edge : graph) {
            final int root1 = unionFind.find(edge.from());
            final int root2 = unionFind.find(edge.to());
            if (root1 == root2) {
                continue;
            }
            addCheapestEdges(cheapest, edge, root1, root2);
        }
        return cheapest;
    }

    private void execute() {
        if (executed) {
            return;
        }

        // Start with each node as its own component (using Union-Find)
        final var unionFind = new UnionFind(totalVertices);

        while (unionFind.components() > 1) { // Repeat until only one component remains
            final var cheapest = findMinWeights(unionFind);

            // Merge components using their cheapest crossing edges.
            int prevComponents = unionFind.components();
            for (var edge : cheapest) {
                if (edge != null && unionFind.find(edge.from()) != unionFind.find(edge.to())) {
                    unionFind.union(edge.from(), edge.to());
                    mst.add(edge);
                    minCostSum += edge.weight();
                }
            }

            if (unionFind.components() == prevComponents) {
                break; // No more merges are possible
            }
        }

        mstExists = (mst.size() == totalVertices - 1);
        executed = true;
    }
}
