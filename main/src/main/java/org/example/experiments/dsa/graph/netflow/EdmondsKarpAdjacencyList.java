package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowEdge;
import org.example.experiments.dsa.graph.NetFlowGraphEdge;

import java.util.ArrayDeque;
import java.util.Queue;

import static java.lang.Math.min;

/**
 * An implementation of the Edmonds-Karp algorithm which is essentially Ford-Fulkerson with a BFS as
 * a method of finding augmenting paths. This Edmonds-Karp algorithm will allow you to find the max
 * flow through a directed graph and the min cut as a byproduct.
 * <p/>Time Complexity: O(VE²)
 */
public class EdmondsKarpAdjacencyList extends NetworkFlowProblem {
    public EdmondsKarpAdjacencyList(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
    }

    /**
     * Run Edmonds-Karp and compute the max flow from the source to the sink node.
     */
    @Override
    public void solve() {
        double flow;
        do {
            markAllNodesAsUnvisited();
            flow = bfs();
            maxFlow += flow;
        } while (flow != 0);

        for (int i = 0; i < numOfNodes; i++) {
            if (visited(i)) {
                minCut[i] = true;
            }
        }
    }

    private double bfs() {
        final NetFlowGraphEdge[] prev = new NetFlowEdge[numOfNodes];

        final Queue<Integer> queue = new ArrayDeque<>(numOfNodes);
        visit(srcNodeIdx);
        queue.offer(srcNodeIdx);

        // Perform BFS from source to sink
        while (!queue.isEmpty()) {
            int node = queue.poll();
            if (node == sinkNodeIdx) {
                break;
            }

            for (var edge : graph[node]) {
                final double capacity = edge.remainingCapacity();
                if (capacity > 0 && !visited(edge.to())) {
                    visit(edge.to());
                    prev[edge.to()] = edge;
                    queue.offer(edge.to());
                }
            }
        }

        // The sink is not reachable!
        if (prev[sinkNodeIdx] == null) {
            return 0;
        }

        double bottleneck = Double.MAX_VALUE;

        // Find augmented path and bottleneck
        for (var edge = prev[sinkNodeIdx]; edge != null; edge = prev[edge.from()]) {
            bottleneck = min(bottleneck, edge.remainingCapacity());
        }

        // Retrace augmented path and update flow values.
        for (var edge = prev[sinkNodeIdx]; edge != null; edge = prev[edge.from()]) {
            edge.augment(bottleneck);
        }

        // Return bottleneck flow
        return bottleneck;
    }
}
