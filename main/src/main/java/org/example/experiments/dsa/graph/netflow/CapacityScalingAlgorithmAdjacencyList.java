package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowGraphEdge;

import static java.lang.Math.max;
import static java.lang.Math.min;

import java.util.List;

/**
 * Uses a DFS as a method of finding augmenting paths.
 * <p/>Time Complexity: O(E²log(U)), where E = num edges, U = max capacity
 */
public class CapacityScalingAlgorithmAdjacencyList extends NetworkFlowProblem {
    private double delta;

    public CapacityScalingAlgorithmAdjacencyList(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
    }

    /**
     * Adds a directed edge (and residual edge) to the flow graph.
     *
     * @param from     - The index of the node the directed edge starts at.
     * @param to       - The index of the node the directed edge end at.
     * @param capacity - The capacity of the edge.
     */
    @Override
    public void addEdge(int from, int to, double capacity) {
        super.addEdge(from, to, capacity);
        delta = max(delta, capacity);
    }

    // Performs the Ford-Fulkerson method applying a depth first search as
    // a means of finding an augmenting path.
    @Override
    public void solve() {
        // Start delta at the largest power of 2 <= the largest capacity.
        delta = Math.pow(2, (int) Math.floor(Math.log(delta) / Math.log(2)));

        // Repeatedly find augmenting paths from source to sink using only edges
        // with a remaining capacity >= delta. Half delta every time we become unable
        // to find an augmenting path from source to sink until the graph is saturated.
        for (double flow = 0; delta > 0; delta /= 2) {
            do {
                markAllNodesAsUnvisited();
                flow = dfs(srcNodeIdx, INF);
                maxFlow += flow;
            } while (flow != 0);
        }

        // Find min cut.
        for (int i = 0; i < numOfNodes; i++) {
            if (visited(i)) {
                minCut[i] = true;
            }
        }
    }

    private double dfs(int node, double flow) {
        // At sink node, return augmented path flow.
        if (node == sinkNodeIdx) {
            return flow;
        }

        final List<NetFlowGraphEdge> edges = graph[node];
        visit(node);

        for (var edge : edges) {
            final double capacity = edge.remainingCapacity();
            if (capacity >= delta && !visited(edge.to())) {
                final double bottleneck = dfs(edge.to(), min(flow, capacity));

                // Augment flow with bottleneck value
                if (bottleneck > 0) {
                    edge.augment(bottleneck);
                    return bottleneck;
                }
            }
        }
        return 0;
    }
}
