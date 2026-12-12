package org.example.experiments.dsa.graph.netflow;

/**
 * An implementation of the Ford-Fulkerson (FF) method with a DFS as a method of finding augmenting
 * paths. FF allows you to find the max flow through a directed graph as well as the min cut as a
 * byproduct.
 * <p/>Time Complexity: O(fV²), where f is the max flow
 */
public class FordFulkersonDFSAdjacencyMatrix {
    private static int visitedToken = 1;

    private FordFulkersonDFSAdjacencyMatrix() {
    }

    public static int fordFulkerson(int[][] capacities, int source, int sink) {
        final int nodes = capacities.length;
        final int[] visited = new int[nodes];

        for (int maxFlow = 0; ; ) {
            // Try to find an augmenting path from source to sink
            int flow = dfs(capacities, visited, source, sink, Integer.MAX_VALUE);
            visitedToken++;

            maxFlow += flow;
            if (flow == 0) {
                return maxFlow;
            }
        }
    }

    private static int dfs(int[][] capacities, int[] visited, int node, int sink, int flow) {
        // Found sink node, return flow thus far
        if (node == sink) {
            return flow;
        }

        final int[] capacity = capacities[node];
        visited[node] = visitedToken;

        int netFlow = flow;
        for (int i = 0; i < capacity.length; i++) {
            if (visited[i] != visitedToken && capacity[i] > 0) {
                if (capacity[i] < flow) {
                    netFlow = capacity[i];
                }
                final int dfsFlow = dfs(capacities, visited, i, sink, netFlow);

                if (dfsFlow > 0) {
                    capacities[node][i] -= dfsFlow;
                    capacities[i][node] += dfsFlow;
                    return dfsFlow;
                }
            }
        }

        return 0;
    }
}
