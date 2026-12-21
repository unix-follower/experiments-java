package org.example.experiments.dsa.graph;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

import static java.lang.Math.min;

/**
 * Implementation of Tarjan's Strongly Connected Components (SCC) algorithm using an adjacency list.
 * <p>Time: O(V + E)</p>
 * Space: O(V)
 */
public class TarjanSccAlgorithmAdjacencyList {
    private final int totalVertices;
    private final List<List<Integer>> graph;

    private boolean solved;
    private int sccCount;
    private int id;
    private boolean[] onStack;
    private int[] ids;
    private int[] low;
    private int[] sccs;
    private Deque<Integer> stack;

    private static final int UNVISITED = -1;

    /**
     * @param adjacencyListGraph a directed graph.
     */
    public TarjanSccAlgorithmAdjacencyList(List<List<Integer>> adjacencyListGraph) {
        Objects.requireNonNull(adjacencyListGraph);
        totalVertices = adjacencyListGraph.size();
        this.graph = adjacencyListGraph;
    }

    /**
     * @return the number of strongly connected components in the graph.
     */
    public int sccCount() {
        if (!solved) {
            execute();
        }
        return sccCount;
    }

    /**
     * @return the SCC id for each node. If two nodes have the same value,
     * they belong to the same SCC.
     */
    public int[] getSccs() {
        if (!solved) {
            execute();
        }
        return sccs;
    }

    public int[] execute() {
        if (solved) {
            return sccs;
        }

        ids = new int[totalVertices];
        low = new int[totalVertices];
        sccs = new int[totalVertices];
        onStack = new boolean[totalVertices];
        stack = new ArrayDeque<>();
        Arrays.fill(ids, UNVISITED);

        for (int i = 0; i < totalVertices; i++) {
            if (ids[i] == UNVISITED) {
                dfs(i);
            }
        }

        solved = true;
        return sccs;
    }

    private void dfs(int at) {
        ids[at] = low[at] = id++;
        stack.push(at);
        onStack[at] = true;

        for (int to : graph.get(at)) {
            if (ids[to] == UNVISITED) {
                dfs(to);
            }
            if (onStack[to]) {
                low[at] = min(low[at], low[to]);
            }
        }

        // If we're at the root of an SCC, pop all nodes in this component off the stack.
        if (ids[at] == low[at]) {
            for (int node = stack.pop(); ; node = stack.pop()) {
                onStack[node] = false;
                sccs[node] = sccCount;
                if (node == at) {
                    break;
                }
            }
            sccCount++;
        }
    }
}
