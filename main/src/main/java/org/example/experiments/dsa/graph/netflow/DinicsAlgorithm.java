package org.example.experiments.dsa.graph.netflow;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import static java.lang.Math.min;

/**
 * The algorithm works by first constructing a level graph using a BFS
 * and then finding augmenting paths on the level graph using multiple DFSs.
 * <p/>Time Complexity: O(EV²)
 */
public class DinicsAlgorithm extends NetworkFlowProblem {
    private final int[] level;

    public DinicsAlgorithm(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
        level = new int[numOfNodes];
    }

    @Override
    public void solve() {
        // next[i] indicates the next unused edge index in the adjacency list for node i. This is part
        // of the Shimon Even and Alon Itai optimization of pruning dead ends as part of the DFS phase.
        final int[] next = new int[numOfNodes];

        while (bfs()) {
            Arrays.fill(next, 0);
            // Find max flow by adding all augmenting path flows.
            for (double flow = dfs(srcNodeIdx, next, INF); flow != 0; flow = dfs(srcNodeIdx, next, INF)) {
                maxFlow += flow;
            }
        }

        for (int i = 0; i < numOfNodes; i++) {
            if (level[i] != -1) {
                minCut[i] = true;
            }
        }
    }

    /**
     * Do a BFS from source to sink and compute the depth/level of each node
     * which is the minimum number of edges from that node to the source.
     */
    private boolean bfs() {
        Arrays.fill(level, -1);
        level[srcNodeIdx] = 0;
        final Deque<Integer> queue = new ArrayDeque<>(numOfNodes);
        queue.offer(srcNodeIdx);
        while (!queue.isEmpty()) {
            final int node = queue.poll();
            for (var edge : graph[node]) {
                final double capacity = edge.remainingCapacity();
                if (capacity > 0 && level[edge.to()] == -1) {
                    level[edge.to()] = level[node] + 1;
                    queue.offer(edge.to());
                }
            }
        }
        return level[sinkNodeIdx] != -1;
    }

    private double dfs(int at, int[] next, double flow) {
        if (at == sinkNodeIdx) {
            return flow;
        }
        final int numEdges = graph[at].size();

        for (; next[at] < numEdges; next[at]++) {
            final var edge = graph[at].get(next[at]);
            final double capacity = edge.remainingCapacity();
            if (capacity > 0 && level[edge.to()] == level[at] + 1) {
                final double bottleneck = dfs(edge.to(), next, min(flow, capacity));
                if (bottleneck > 0) {
                    edge.augment(bottleneck);
                    return bottleneck;
                }
            }
        }
        return 0;
    }
}
