package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

class FloydWarshallAlgorithmTest {
    private static final double INF = Double.POSITIVE_INFINITY;
    private static final double NEG_INF = Double.NEGATIVE_INFINITY;

    @Test
    void testDirectedGraph() {
        // given
        final double[][] adjacencyMatrix = new double[][]{
                {0, INF, INF, INF, INF},
                {1, 0, 7, INF, INF},
                {INF, 3, 0, INF, INF},
                {13, INF, 4, 0, INF},
                {INF, INF, 3, 0, 0}
        };
        final var algorithm = new FloydWarshallAlgorithm(adjacencyMatrix);
        // when
        final double[][] apspMatrix = algorithm.execute();
        // then
        Assertions.assertEquals(0.0, apspMatrix[0][0]);
        Assertions.assertEquals(1.0, apspMatrix[1][0]);
        Assertions.assertEquals(0.0, apspMatrix[1][1]);
        Assertions.assertEquals(7.0, apspMatrix[1][2]);
        Assertions.assertEquals(4.0, apspMatrix[2][0]);
        Assertions.assertEquals(3.0, apspMatrix[2][1]);
        Assertions.assertEquals(0.0, apspMatrix[2][2]);
        Assertions.assertEquals(8.0, apspMatrix[3][0]);
        Assertions.assertEquals(7.0, apspMatrix[3][1]);
        Assertions.assertEquals(4.0, apspMatrix[3][2]);
        Assertions.assertEquals(0.0, apspMatrix[3][3]);
        Assertions.assertEquals(7.0, apspMatrix[4][0]);
        Assertions.assertEquals(6.0, apspMatrix[4][1]);
        Assertions.assertEquals(3.0, apspMatrix[4][2]);
        Assertions.assertEquals(0.0, apspMatrix[4][3]);
        Assertions.assertEquals(0.0, apspMatrix[4][4]);
    }

    @Test
    void testNegativeCycleGraph() {
        // given
        final double[][] adjacencyMatrix = new double[][]{
                {0, 3, 1, 8, INF},
                {2, 0, 9, 4, INF},
                {INF, INF, 0, INF, -2},
                {INF, INF, 1, 0, INF},
                {INF, INF, INF, 0, 0}
        };
        final var algorithm = new FloydWarshallAlgorithm(adjacencyMatrix);
        // when
        final double[][] apspMatrix = algorithm.execute();
        // then
        Assertions.assertEquals(0.0, apspMatrix[0][0]);
        Assertions.assertEquals(3.0, apspMatrix[0][1]);
        Assertions.assertEquals(NEG_INF, apspMatrix[0][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[0][3]);
        Assertions.assertEquals(NEG_INF, apspMatrix[0][4]);
        Assertions.assertEquals(2.0, apspMatrix[1][0]);
        Assertions.assertEquals(0.0, apspMatrix[1][1]);
        Assertions.assertEquals(NEG_INF, apspMatrix[1][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[1][3]);
        Assertions.assertEquals(NEG_INF, apspMatrix[1][4]);
        Assertions.assertEquals(NEG_INF, apspMatrix[2][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[2][3]);
        Assertions.assertEquals(NEG_INF, apspMatrix[2][4]);
        Assertions.assertEquals(NEG_INF, apspMatrix[3][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[3][3]);
        Assertions.assertEquals(NEG_INF, apspMatrix[3][4]);
        Assertions.assertEquals(NEG_INF, apspMatrix[4][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[4][3]);
        Assertions.assertEquals(NEG_INF, apspMatrix[4][4]);
    }

    @Test
    void testApspAgainstBellmanFordNonNegativeEdgeWeights() {
        // given
        final int trails = 10;
        final var random = new Random(42);
        for (int nodes = 2; nodes <= 25; nodes++) {
            for (int trail = 1; trail <= trails; trail++) {
                final double[][] adjacencyMatrix = GraphUtils.createAdjacencyMatrix(nodes);
                final int numRandomEdges = Math.max(1, (int) (random.nextDouble(1) * nodes * nodes));
                GraphUtils.addRandomEdges(adjacencyMatrix, numRandomEdges, random, false);
                // when
                final double[][] apspMatrix = new FloydWarshallAlgorithm(adjacencyMatrix).execute(); // NOPMD

                // then
                for (int startVertex = 0; startVertex < nodes; startVertex++) {
                    final double[] shortestDistances = BellmanFordEdgeList
                            .bellmanFord(GraphUtils.matrixToEdges(adjacencyMatrix), nodes, startVertex);
                    Assertions.assertArrayEquals(shortestDistances, apspMatrix[startVertex]);
                }
            }
        }
    }

    @Test
    void testApspAgainstBellmanFordWithNegativeEdgeWeights() {
        // given
        final int trails = 10;
        final var random = new Random(42);
        for (int numOfVertices = 2; numOfVertices <= 25; numOfVertices++) {
            for (int trail = 1; trail <= trails; trail++) {
                final double[][] adjacencyMatrix = GraphUtils.createAdjacencyMatrix(numOfVertices);
                final int numOfRandomEdges = Math
                        .max(1, (int) (random.nextDouble(1) * numOfVertices * numOfVertices));
                GraphUtils.addRandomEdges(adjacencyMatrix, numOfRandomEdges, random, true);
                // when
                final double[][] apspMatrix = new FloydWarshallAlgorithm(adjacencyMatrix).execute(); // NOPMD

                // then
                for (int startVertex = 0; startVertex < numOfVertices; startVertex++) {
                    final double[] bfEdges = BellmanFordEdgeList
                            .bellmanFord(GraphUtils.matrixToEdges(adjacencyMatrix), numOfVertices, startVertex);
                    Assertions.assertArrayEquals(bfEdges, apspMatrix[startVertex]);
                }
            }
        }
    }

    /**
     * Tests for a mismatch in how both algorithms detect the existence of
     * a negative cycle on the shortest path from startVertex -> endVertex.
     */
    @Test
    void testPathReconstructionBellmanFordNonNegativeEdgeWeights() {
        // given
        final int trails = 50;
        final var random = new Random(42);
        for (int numOfVertices = 2; numOfVertices <= 25; numOfVertices++) {
            for (int trail = 1; trail <= trails; trail++) {
                final double[][] adjMatrix = GraphUtils.createAdjacencyMatrix(numOfVertices);
                final int numRandomEdges = Math
                        .max(1, (int) (random.nextDouble(1) * numOfVertices * numOfVertices));
                GraphUtils.addRandomEdges(adjMatrix, numRandomEdges, random, true);
                final var fwAlgorithm = new FloydWarshallAlgorithm(adjMatrix); // NOPMD
                fwAlgorithm.execute();

                // when
                final WeightedEdge[] edges = GraphUtils.matrixToEdges(adjMatrix);
                for (int startVertex = 0; startVertex < numOfVertices; startVertex++) {
                    final double[] bfEdges = BellmanFordEdgeList.bellmanFord(edges, numOfVertices, startVertex);
                    for (int endVertex = 0; endVertex < numOfVertices; endVertex++) {
                        // FW returns null path when a negative cycle exists on the shortest path.
                        // BF marks such nodes with -Infinity. Verify they agree.
                        final List<Integer> fwPaths = fwAlgorithm.reconstructShortestPath(startVertex, endVertex);
                        // then
                        final boolean bfNegCycle = bfEdges[endVertex] == Double.NEGATIVE_INFINITY;
                        if (fwPaths == null != bfNegCycle) {
                            Assertions.fail("Mismatch.");
                        }
                    }
                }
            }
        }
    }

    @Test
    void testSimpleNegativeCycleDetection() {
        // given
        final int numOfVertices = 3;
        final int startVertex = 0;
        final int endVertex = 2;
        final double[][] adjMatrix = GraphUtils.createAdjacencyMatrix(numOfVertices);
        adjMatrix[0][1] = 100;
        adjMatrix[0][2] = 5;
        adjMatrix[1][2] = 0;
        adjMatrix[1][1] = -1; // negative self loop.
        final var algorithm = new FloydWarshallAlgorithm(adjMatrix);
        // when
        final List<Integer> fwPath = algorithm.reconstructShortestPath(startVertex, endVertex);
        // then
        Assertions.assertNull(fwPath);
    }

    @Test
    void testNegativeCyclePropagation() {
        // given
        final int numOfVertices = 100;
        final int startVertex = 0;
        final int endVertex = numOfVertices - 1;
        final double[][] adjMatrix = GraphUtils.createAdjacencyMatrix(numOfVertices);
        for (int vertex = 1; vertex < numOfVertices; vertex++) {
            adjMatrix[vertex - 1][vertex] = 10;
        }
        adjMatrix[1][0] = -11;
        final var algorithm = new FloydWarshallAlgorithm(adjMatrix);
        // when
        final List<Integer> fwPath = algorithm.reconstructShortestPath(startVertex, endVertex);
        // then
        Assertions.assertNull(fwPath);
    }

    @Test
    void testSingleNodeNegativeCycleDetection() {
        // given
        final int nodes = 3;
        final double[][] adjMatrix = GraphUtils.createAdjacencyMatrix(nodes);
        adjMatrix[1][2] = 1000;
        adjMatrix[2][2] = -1;
        adjMatrix[1][0] = 1;
        adjMatrix[2][0] = 1;

        final var algorithm = new FloydWarshallAlgorithm(adjMatrix);
        // when
        final double[][] apspMatrix = algorithm.execute();

        // then
        // 1 reaches 2 with cost 1000, and then it can go through the edge from 2 to 2 (which is -1) as
        // many times as wanted and
        // thus reach 2 with arbitrarily little cost
        Assertions.assertEquals(NEG_INF, apspMatrix[1][2]);
        Assertions.assertEquals(NEG_INF, apspMatrix[1][0]);
    }
}
