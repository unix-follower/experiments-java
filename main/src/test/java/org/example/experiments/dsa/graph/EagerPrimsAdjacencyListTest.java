package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EagerPrimsAdjacencyListTest {
    @Test
    void testNullGraphThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new EagerPrimsAdjacencyList(null));
    }

    @Test
    void testEmptyGraphThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new EagerPrimsAdjacencyList(new ArrayList<>()));
    }

    @Test
    void testSingleNode() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(1);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(0, mstCost);
        Assertions.assertEquals(0, mst.length);
    }

    @Test
    void testTwoNodesConnected() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(2);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 5);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(5, mstCost);
        Assertions.assertEquals(1, mst.length);
    }

    @Test
    void testTwoNodesDisconnected() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(2);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when / then
        Assertions.assertNull(algorithm.getMstCost());
        Assertions.assertNull(algorithm.getMst());
    }

    @Test
    void testSimpleTriangle() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(3);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 2, 3);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(3, mstCost);
        Assertions.assertEquals(2, mst.length);
    }

    @Test
    void testDisconnectedGraph() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 2);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when / then
        Assertions.assertNull(algorithm.getMstCost());
        Assertions.assertNull(algorithm.getMst());
    }

    @Test
    void testDisjointFromStart() {
        // given: Node 0 is disconnected from the rest — no MST exists.
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);

        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 1, 1);

        final EagerPrimsAdjacencyList algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        GraphUtils.printMst(mstCost, mst);
        Assertions.assertNull(mstCost);
        Assertions.assertNull(mst);
    }

    @Test
    void testDisconnectedGraphWith6Nodes() {
        // given: Two disconnected components — no MST exists
        List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(6);

        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 0, 1);

        GraphUtils.addUndirectedWeightedEdge(graph, 3, 4, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 5, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 3, 1);

        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        GraphUtils.printMst(mstCost, mst);
        Assertions.assertNull(mstCost);
        Assertions.assertNull(mst);
    }

    @Test
    void testConnectedGraphMstCost14() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(10);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 5);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 9, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 4, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 3, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 3, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 7, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 8, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 9, 8, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 5, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 6, 7);
        GraphUtils.addUndirectedWeightedEdge(graph, 6, 8, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 3, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 3, 5);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 6, 11);
        GraphUtils.addUndirectedWeightedEdge(graph, 6, 7, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 7, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 7, 8, 6);

        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(14, mstCost);
        Assertions.assertEquals(9, mst.length);
    }

    @Test
    void testGraphWithNegativeWeightEdges() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(7);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 9);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 2, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 3, 5);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 5, 7);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 3, -2);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 4, 3);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 6, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 5, 6);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 5, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 6, 3);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 6, 6);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 6, 1);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(9, mstCost);
        Assertions.assertEquals(6, mst.length);
    }

    @Test
    void testGraphWithZeroWeightEdges() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 0);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(0, mstCost);
        Assertions.assertEquals(3, mst.length);
    }

    @Test
    void testCompleteGraphK4() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 2, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 3, 3);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 3, 5);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 6);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(6, mstCost);
        Assertions.assertEquals(3, mst.length);
    }

    @Test
    void testClassicGraph9Nodes() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(9);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 7, 8);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 8);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 7, 11);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 7);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 5, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 8, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 4, 9);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 5, 14);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 5, 10);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 6, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 6, 7, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 6, 8, 6);
        GraphUtils.addUndirectedWeightedEdge(graph, 7, 8, 7);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(37, mstCost);
        Assertions.assertEquals(8, mst.length);
    }

    @Test
    void testMstIsIdempotent() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(3);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 2, 3);
        final var algorithm = new EagerPrimsAdjacencyList(graph);

        // when
        final double cost1 = algorithm.getMstCost();
        final double cost2 = algorithm.getMstCost();
        final WeightedGraphEdge[] mst1 = algorithm.getMst();
        final WeightedGraphEdge[] mst2 = algorithm.getMst();

        // then
        Assertions.assertEquals(cost2, cost1);
        Assertions.assertArrayEquals(mst2, mst1);
    }

    @Test
    void testStartNodeDisconnected() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 1, 1);
        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when / then
        Assertions.assertNull(algorithm.getMstCost());
        Assertions.assertNull(algorithm.getMst());
    }

    @Test
    void testLazyAndEagerAgree() {
        // given
        final List<List<WeightedGraphEdge>> eg = GraphUtils.createEmptyGraph(10);
        final List<List<WeightedGraphEdge>> lg = GraphUtils.createEmptyGraph(10);

        final int[][] edges = {
                {0, 1, 5}, {1, 2, 4}, {2, 9, 2}, {0, 4, 1}, {0, 3, 4},
                {1, 3, 2}, {2, 7, 4}, {2, 8, 1}, {9, 8, 0}, {4, 5, 1},
                {5, 6, 7}, {6, 8, 4}, {4, 3, 2}, {5, 3, 5}, {3, 6, 11},
                {6, 7, 1}, {3, 7, 2}, {7, 8, 6}
        };
        for (int[] edge : edges) {
            GraphUtils.addUndirectedWeightedEdge(eg, edge[0], edge[1], edge[2]);
            GraphUtils.addUndirectedWeightedEdge(lg, edge[0], edge[1], edge[2]);
        }

        final EagerPrimsAdjacencyList eagerAlgorithm = new EagerPrimsAdjacencyList(eg);
        final LazyPrimsAdjacencyList lazyAlgorithm = new LazyPrimsAdjacencyList(lg);

        // when / then
        Assertions.assertEquals(lazyAlgorithm.getMstCost(), eagerAlgorithm.getMstCost());
    }

    @Test
    void testSquareGraph() {
        // given: Square-shaped graph with 9 nodes. MST cost = 39.
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(9);

        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 6);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 3, 3);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 4);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 4, 2);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 5, 12);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 4, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 6, 8);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 5, 7);
        GraphUtils.addUndirectedWeightedEdge(graph, 4, 7, 9);
        GraphUtils.addUndirectedWeightedEdge(graph, 5, 8, 10);
        GraphUtils.addUndirectedWeightedEdge(graph, 6, 7, 11);
        GraphUtils.addUndirectedWeightedEdge(graph, 7, 8, 5);

        final var algorithm = new EagerPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        GraphUtils.printMst(mstCost, mst);
        Assertions.assertEquals(39, mstCost);
        Assertions.assertEquals(8, mst.length);
    }
}
