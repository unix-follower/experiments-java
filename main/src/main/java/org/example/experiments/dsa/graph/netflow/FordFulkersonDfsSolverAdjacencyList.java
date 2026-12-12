package org.example.experiments.dsa.graph.netflow;

import static java.lang.Math.min;

/**
 * Ford-Fulkerson Max Flow — DFS Augmenting Paths (Adjacency List)
 * <p/>The Ford-Fulkerson method finds the maximum flow in a flow network by
 * repeatedly finding augmenting paths from source to sink and pushing flow
 * along them.
 * <p/>The min-cut is obtained as a byproduct: after the algorithm terminates,
 * all nodes still reachable from the source in the residual graph belong to
 * the source side of the minimum cut.
 * <p/>Time Complexity: O(fE), where f is the max flow and E is the number of edges.
 * The DFS-based approach can be slow on graphs with large integer capacities
 * because each augmenting path may only push one unit of flow.
 */
public class FordFulkersonDfsSolverAdjacencyList extends NetworkFlowProblem {
    public FordFulkersonDfsSolverAdjacencyList(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
    }

    @Override
    public void solve() {
        // Repeatedly find augmenting paths via DFS and accumulate flow.
        for (double flow = dfs(srcNodeIdx, INF); flow != 0; flow = dfs(srcNodeIdx, INF)) {
            markAllNodesAsUnvisited();
            maxFlow += flow;
        }

        // Nodes still reachable from source in the residual graph form the min-cut.
        for (int i = 0; i < numOfNodes; i++) {
            if (visited(i)) {
                minCut[i] = true;
            }
        }
    }

    private double dfs(int node, double flow) {
        if (node == sinkNodeIdx) {
            return flow;
        }

        visit(node);

        for (var edge : graph[node]) {
            final double capacity = edge.remainingCapacity();
            if (capacity > 0 && !visited(edge.to())) {
                // Compute the bottleneck (minimum residual capacity along the path)
                final double bottleneck = dfs(edge.to(), min(flow, capacity));
                if (bottleneck > 0) {
                    // Augment flow along the path by the bottleneck value
                    edge.augment(bottleneck);
                    return bottleneck;
                }
            }
        }
        return 0;
    }
}
