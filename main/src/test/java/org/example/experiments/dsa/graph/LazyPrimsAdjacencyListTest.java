package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class LazyPrimsAdjacencyListTest {
    @Test
    void testNullGraphThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new LazyPrimsAdjacencyList(null));
    }

    @Test
    void testEmptyGraphThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new LazyPrimsAdjacencyList(new ArrayList<>()));
    }

    @Test
    void testSingleNode() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(1);
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
        // when / then
        Assertions.assertNull(algorithm.getMstCost());
        Assertions.assertNull(algorithm.getMst());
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

        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(3);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, -5);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, -3);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 2, 10);
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
        // when
        final Double mstCost = algorithm.getMstCost();
        final var mst = algorithm.getMst();
        // then
        Assertions.assertEquals(-8, mstCost);
        Assertions.assertEquals(2, mst.length);
    }

    @Test
    void testGraphWithZeroWeightEdges() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 0, 1, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 0);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 0);
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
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
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);

        // when
        final double cost1 = algorithm.getMstCost();
        final double cost2 = algorithm.getMstCost();
        final var mst1 = algorithm.getMst();
        final var mst2 = algorithm.getMst();

        // then
        Assertions.assertEquals(cost2, cost1);
        Assertions.assertEquals(mst2, mst1);
    }

    @Test
    void testStartNodeDisconnected() {
        // given
        final List<List<WeightedGraphEdge>> graph = GraphUtils.createEmptyGraph(4);
        GraphUtils.addUndirectedWeightedEdge(graph, 1, 2, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 2, 3, 1);
        GraphUtils.addUndirectedWeightedEdge(graph, 3, 1, 1);
        final LazyPrimsAdjacencyList algorithm = new LazyPrimsAdjacencyList(graph);
        // when / then
        Assertions.assertNull(algorithm.getMstCost());
        Assertions.assertNull(algorithm.getMst());
    }
}
