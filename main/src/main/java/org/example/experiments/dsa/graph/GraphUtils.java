package org.example.experiments.dsa.graph;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.random.RandomGenerator;

public final class GraphUtils {
    private static final Logger LOGGER = LoggerFactory.getLogger(GraphUtils.class);

    private GraphUtils() {
    }

    public static <T> List<List<T>> createEmptyGraph(int numOfNodes) {
        if (numOfNodes < 0) {
            throw new IllegalArgumentException("numOfNodes cannot be negative; received: " + numOfNodes);
        }
        final List<List<T>> adjacencyListGraph = new ArrayList<>(numOfNodes);
        for (int i = 0; i < numOfNodes; i++) {
            adjacencyListGraph.add(new ArrayList<>());
        }
        return adjacencyListGraph;
    }

    public static double[][] createAdjacencyMatrix(int numOfNodes) {
        final double[][] matrix = new double[numOfNodes][numOfNodes];
        for (int i = 0; i < numOfNodes; i++) {
            for (int j = 0; j < numOfNodes; j++) {
                matrix[i][j] = Double.POSITIVE_INFINITY; // all nodes are unreachable
                matrix[i][i] = 0; // zero across the diagonal
            }
        }
        return matrix;
    }

    public static void addRandomEdges(double[][] matrix, int numOfEdges,
                                      RandomGenerator generator, boolean allowNegativeEdges) {
        final int nodes = matrix.length;
        int count = numOfEdges;
        while (count-- > 0) {
            int i = (int) (generator.nextDouble(1) * nodes);
            int j = (int) (generator.nextDouble(1) * nodes);
            if (i == j) {
                continue;
            }
            int v = (int) (generator.nextDouble(1) * 100);
            // Allow negative edges but only very rarely since even one
            // negative edge can start an avalanche of negative cycles.
            if (allowNegativeEdges) {
                v = (generator.nextDouble(1) > 0.005) ? v : -v;
            }
            matrix[i][j] = v;
        }
    }

    public static void addDirectedUnweightedEdge(List<List<WeightedGraphEdge>> graph, int from, int to) {
        graph.get(from).add(WeightedEdge.unweighted(from, to));
    }

    public static void addUndirectedUnweightedEdge(List<List<WeightedGraphEdge>> graph, int from, int to) {
        addDirectedUnweightedEdge(graph, from, to);
        addDirectedUnweightedEdge(graph, to, from);
    }

    public static void addDirectedWeightedEdge(List<List<WeightedGraphEdge>> graph, int from, int to, double cost) {
        graph.get(from).add(new WeightedEdge(from, to, cost));
    }

    public static void addUndirectedWeightedEdge(List<List<WeightedGraphEdge>> graph, int from, int to, double cost) {
        addDirectedWeightedEdge(graph, from, to, cost);
        addDirectedWeightedEdge(graph, to, from, cost);
    }

    public static void addDirectedEdge(List<List<Integer>> graph, int from, int to) {
        Objects.requireNonNull(graph, "Graph cannot be null");
        int n = graph.size();
        if (from < 0 || from >= n) {
            throw new IllegalArgumentException("'from' node index out of bounds; received: " + from);
        }
        if (to < 0 || to >= n) {
            throw new IllegalArgumentException("'to' node index out of bounds; received: " + to);
        }
        graph.get(from).add(to);
    }

    /**
     * Adds an unweighted undirected edge from the node at index 'from' to the node at index 'to'.
     */
    public static void addUndirectedEdge(List<List<Integer>> graph, int from, int to) {
        addDirectedEdge(graph, from, to);
        addDirectedEdge(graph, to, from);
    }

    /**
     * @return converts an adjacency matrix to an array of Bellman-Ford edges.
     */
    public static WeightedEdge[] matrixToEdges(double[][] matrix) {
        final int nodes = matrix.length;
        final List<WeightedEdge> edges = new ArrayList<>();
        for (int i = 0; i < nodes; i++) {
            for (int j = 0; j < nodes; j++) {
                if (i != j && matrix[i][j] != Double.POSITIVE_INFINITY) {
                    edges.add(new WeightedEdge(i, j, matrix[i][j]));
                }
            }
        }
        return edges.toArray(new WeightedEdge[0]);
    }

    public static void printMst(Double mstCost, WeightedGraphEdge[] mst) {
        if (!LOGGER.isInfoEnabled()) {
            return;
        }

        if (mstCost == null) {
            LOGGER.info("No MST exists");
        } else {
            LOGGER.info("MST cost: {}", mstCost);
            for (var edge : mst) {
                LOGGER.info(String.format("  %d -> %d (cost %.2f)", edge.from(), edge.to(), edge.weight()));
            }
        }
    }

    public static boolean isScc(int[] ids, List<List<Integer>> expectedSccs) {
        final Set<Integer> set = new HashSet<>();
        final Set<Integer> sccComponentIds = new HashSet<>();
        for (List<Integer> indexes : expectedSccs) {
            set.clear();
            int componentId = 0;
            for (int index : indexes) {
                componentId = ids[index];
                set.add(componentId);
            }
            if (sccComponentIds.contains(componentId)) {
                return false;
            }
            if (set.size() != 1) {
                return false;
            }
            sccComponentIds.add(componentId);
        }
        return true;
    }
}
