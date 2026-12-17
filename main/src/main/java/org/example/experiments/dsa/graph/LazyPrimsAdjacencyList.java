package org.example.experiments.dsa.graph;

import java.util.List;
import java.util.PriorityQueue;

/**
 * Lazy implementation of Prim's minimum spanning tree algorithm using a priority queue.
 *
 * <p>"Lazy" because stale edges (to already-visited nodes) remain in the priority queue and are
 * skipped when polled, rather than being eagerly removed or updated.</p>
 * <p>Time: O(E log(E))</p>
 * Space: O(V + E)
 */
public class LazyPrimsAdjacencyList {
    private final int totalVertices;
    private final List<List<WeightedGraphEdge>> graph;

    private boolean solved;
    private boolean mstExists;
    private boolean[] visited;
    private PriorityQueue<WeightedGraphEdge> queue;

    private double minCostSum;
    private WeightedGraphEdge[] mstEdges;

    public LazyPrimsAdjacencyList(List<List<WeightedGraphEdge>> adjacencyListGraph) {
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

    private void addEdges(int node) {
        visited[node] = true;
        for (var edge : graph.get(node)) {
            if (!visited[edge.to()]) {
                queue.offer(edge);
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
        queue = new PriorityQueue<>();
        visited = new boolean[totalVertices];
        mstEdges = new WeightedEdge[totalEdges];

        addEdges(0);

        while (!queue.isEmpty() && edgeCount != totalEdges) {
            final var edge = queue.poll();
            if (visited[edge.to()]) {
                continue;
            }

            mstEdges[edgeCount++] = edge;
            minCostSum += edge.weight();
            addEdges(edge.to());
        }

        mstExists = edgeCount == totalEdges;
    }
}
