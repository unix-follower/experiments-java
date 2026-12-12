package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowEdge;
import org.example.experiments.dsa.graph.NetFlowGraphEdge;

import static java.lang.Math.min;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

/**
 * Min Cost Max Flow algorithm implemented with Bellman-Ford as a means of finding augmenting paths
 * to support negative edge weights.
 * <p/>Time Complexity: O(E²V²)
 */
public class MinCostMaxFlowWithBellmanFord extends NetworkFlowProblem {
    public MinCostMaxFlowWithBellmanFord(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
    }

    @Override
    public void solve() {
        // Sum up the bottlenecks on each augmenting path to find the max flow and min cost.
        List<NetFlowGraphEdge> path;
        while (!(path = getAugmentingPath()).isEmpty()) {
            // Find bottleneck edge value along path.
            double bottleneck = Double.MAX_VALUE;
            for (var edge : path) {
                bottleneck = min(bottleneck, edge.remainingCapacity());
            }

            // Retrace path while augmenting the flow
            for (var edge : path) {
                edge.augment(bottleneck);
                minCost += bottleneck * edge.originalCost();
            }
            maxFlow += bottleneck;
        }
    }

    /**
     * Use the Bellman-Ford algorithm (which work with negative edge weights) to find an augmenting
     * path through the flow network.
     */
    private List<NetFlowGraphEdge> getAugmentingPath() {
        final NetFlowGraphEdge[] prev = relaxEdges();

        // Retrace augmenting path from sink back to the source.
        final LinkedList<NetFlowGraphEdge> path = new LinkedList<>();
        for (var edge = prev[sinkNodeIdx]; edge != null; edge = prev[edge.from()]) {
            path.addFirst(edge);
        }
        return path;
    }

    private NetFlowGraphEdge[] relaxEdges() {
        final double[] distances = new double[numOfNodes];
        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        distances[srcNodeIdx] = 0;

        final NetFlowGraphEdge[] prev = new NetFlowEdge[numOfNodes];

        // For each vertex, relax all the edges in the graph, O(VE)
        for (int i = 0; i < numOfNodes - 1; i++) {
            for (int from = 0; from < numOfNodes; from++) {
                for (var edge : graph[from]) {
                    if (edge.remainingCapacity() > 0 && distances[from] + edge.weight() < distances[edge.to()]) {
                        distances[edge.to()] = distances[from] + edge.weight();
                        prev[edge.to()] = edge;
                    }
                }
            }
        }

        return prev;
    }
}
