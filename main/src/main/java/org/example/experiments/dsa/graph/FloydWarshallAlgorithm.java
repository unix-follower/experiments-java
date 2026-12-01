package org.example.experiments.dsa.graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.lang.Double.NEGATIVE_INFINITY;
import static java.lang.Double.POSITIVE_INFINITY;

public class FloydWarshallAlgorithm {
    private final int nodes;
    private boolean solved;
    /**
     * For dynamic programming, to cache previous optimal solutions
     */
    private final double[][] memoTable;
    private final Integer[][] nextNodes;

    private static final int REACHES_NEGATIVE_CYCLE = -1;

    /**
     * NOTE: Usually the diagonal of the adjacency matrix is all zeros (i.e. matrix[i][i] = 0 for
     * all i) since there is typically no cost to go from a node to itself, but this may depend on the
     * graph and the problem being solved.
     *
     * @param adjacencyMatrix an n x n adjacency matrix of edge weights.
     * @throws IllegalArgumentException if the matrix is empty.
     */
    public FloydWarshallAlgorithm(double[][] adjacencyMatrix) {
        Objects.requireNonNull(adjacencyMatrix);
        if (adjacencyMatrix.length == 0) {
            throw new IllegalArgumentException("The matrix cannot be empty.");
        }
        nodes = adjacencyMatrix.length;
        memoTable = new double[nodes][nodes];
        nextNodes = new Integer[nodes][nodes];

        for (int i = 0; i < nodes; i++) {
            for (int j = 0; j < nodes; j++) {
                // POSITIVE_INFINITY indicates that two nodes are not connected
                if (adjacencyMatrix[i][j] != POSITIVE_INFINITY) {
                    nextNodes[i][j] = j;
                }
                memoTable[i][j] = adjacencyMatrix[i][j];
            }
        }
    }

    /**
     * Runs Floyd-Warshall to compute the shortest distance between every pair of nodes.
     * <p>Time: O(V³)</p>
     * Space: O(V²)
     *
     * @return the solved All Pairs Shortest Path (APSP) matrix.
     */
    public double[][] execute() {
        if (solved) {
            return memoTable;
        }

        computeAllPairsShortestPaths();

        // Identify negative cycles by propagating NEGATIVE_INFINITY
        // to every edge that is part of or reaches into a negative cycle.
        for (int k = 0; k < nodes; k++) {
            for (int i = 0; i < nodes; i++) {
                for (int j = 0; j < nodes; j++) {
                    if (memoTable[i][k] != POSITIVE_INFINITY
                            && memoTable[k][j] != POSITIVE_INFINITY
                            && memoTable[k][k] < 0) {
                        memoTable[i][j] = NEGATIVE_INFINITY;
                        nextNodes[i][j] = REACHES_NEGATIVE_CYCLE;
                    }
                }
            }
        }

        solved = true;

        return memoTable;
    }

    private void computeAllPairsShortestPaths() {
        for (int k = 0; k < nodes; k++) {
            for (int i = 0; i < nodes; i++) {
                for (int j = 0; j < nodes; j++) {
                    if (memoTable[i][k] + memoTable[k][j] < memoTable[i][j]) {
                        memoTable[i][j] = memoTable[i][k] + memoTable[k][j];
                        nextNodes[i][j] = nextNodes[i][k];
                    }
                }
            }
        }
    }

    /**
     * Reconstructs the shortest path (of nodes) from 'start' to 'end' inclusive.
     *
     * @return the list of node indexes of the shortest path from 'start' to 'end'. If 'start' and
     * 'end' are not connected return an empty list. If the shortest path from 'start' to 'end'
     * reaches a negative cycle return null.
     */
    public List<Integer> reconstructShortestPath(int start, int end) {
        execute();
        List<Integer> path = new ArrayList<>();
        if (memoTable[start][end] == POSITIVE_INFINITY) {
            return path;
        }
        int at = start;
        for (; at != end; at = nextNodes[at][end]) {
            if (at == REACHES_NEGATIVE_CYCLE) {
                return null;
            }
            path.add(at);
        }
        if (nextNodes[at][end] == REACHES_NEGATIVE_CYCLE) {
            return null;
        }
        path.add(end);
        return path;
    }
}
