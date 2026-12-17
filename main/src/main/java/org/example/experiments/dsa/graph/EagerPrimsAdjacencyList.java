package org.example.experiments.dsa.graph;

import org.example.experiments.dsa.MinIndexedDHeap;

import java.util.List;

/**
 * Eager implementation of Prim's minimum spanning tree algorithm using an indexed priority queue
 * (IPQ).
 *
 * <p>"Eager" because when a better edge to a frontier node is found, the IPQ entry is updated
 * in-place (via {@code decrease}), so stale edges never accumulate — unlike the lazy variant which
 * leaves them in the queue.</p>
 * <p>Time: O(E log(V))</p>
 * Space: O(V + E)
 */
public class EagerPrimsAdjacencyList {
    private final int totalVertices;
    private final List<List<WeightedGraphEdge>> graph;

    private boolean solved;
    private boolean mstExists;
    private boolean[] visited;
    private MinIndexedDHeap<WeightedGraphEdge> ipq;

    private double minCostSum;
    private WeightedGraphEdge[] mstEdges;

    public EagerPrimsAdjacencyList(List<List<WeightedGraphEdge>> adjacencyListGraph) {
        if (adjacencyListGraph == null || adjacencyListGraph.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.totalVertices = adjacencyListGraph.size();
        this.graph = adjacencyListGraph;
    }

    /**
     * @return the MST edges, or null if no MST exists.
     */
    public WeightedGraphEdge[] getMst() {
        solve();
        return mstExists ? mstEdges : null;
    }

    /**
     * @return the MST total cost, or null if no MST exists.
     */
    public Double getMstCost() {
        solve();
        return mstExists ? minCostSum : null;
    }

    private void relaxEdgesAtNode(int node) {
        visited[node] = true;
        for (var edge : graph.get(node)) {
            if (visited[edge.to()]) {
                continue;
            }

            if (ipq.contains(edge.to())) {
                ipq.decrease(edge.to(), edge);
            } else {
                ipq.insert(edge.to(), edge);
            }
        }
    }

    private void solve() {
        if (solved) {
            return;
        }
        solved = true;

        final int totalEdges = totalVertices - 1;
        int edgeCount = 0;
        visited = new boolean[totalVertices];
        mstEdges = new WeightedGraphEdge[totalEdges];

        // The degree of the d-ary heap can greatly impact performance, especially on dense graphs.
        // The base-2 logarithm of n is a good heuristic.
        final int degree = Math.max(2, (int) Math.ceil(Math.log(totalVertices) / Math.log(2)));
        ipq = new MinIndexedDHeap<>(degree, totalVertices);

        relaxEdgesAtNode(0);

        while (!ipq.isEmpty() && edgeCount != totalEdges) {
            int destNode = ipq.peekMinKeyIndex();
            var edge = ipq.pollMinValue();

            mstEdges[edgeCount++] = edge;
            minCostSum += edge.weight();
            relaxEdgesAtNode(destNode);
        }

        mstExists = (edgeCount == totalEdges);
    }
}
