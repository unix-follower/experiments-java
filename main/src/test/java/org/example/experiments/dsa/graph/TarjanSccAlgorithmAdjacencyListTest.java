package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TarjanSccAlgorithmAdjacencyListTest {
    @Test
    void testNullGraphConstructor() {
        assertThrows(NullPointerException.class, () -> new TarjanSccAlgorithmAdjacencyList(null));
    }

    @Test
    void testSingletonCase() {
        // given
        final int nodes = 1;
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(nodes);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        final int[] sccs = algorithm.execute();

        // then
        Assertions.assertArrayEquals(new int[nodes], sccs);
        Assertions.assertEquals(1, algorithm.sccCount());
    }

    @Test
    void testTwoDisjointComponents() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(5);

        GraphUtils.addDirectedEdge(graph, 0, 1);
        GraphUtils.addDirectedEdge(graph, 1, 0);

        GraphUtils.addDirectedEdge(graph, 2, 3);
        GraphUtils.addDirectedEdge(graph, 3, 4);
        GraphUtils.addDirectedEdge(graph, 4, 2);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs = List.of(List.of(0, 1), List.of(2, 3, 4));

        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }

    @Test
    void testButterflyCase() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(5);

        GraphUtils.addDirectedEdge(graph, 0, 1);
        GraphUtils.addDirectedEdge(graph, 1, 2);
        GraphUtils.addDirectedEdge(graph, 2, 3);
        GraphUtils.addDirectedEdge(graph, 3, 1);
        GraphUtils.addDirectedEdge(graph, 1, 4);
        GraphUtils.addDirectedEdge(graph, 4, 0);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs = List.of(List.of(0, 1, 2, 3, 4));

        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }

    @Test
    void testDisjointTree() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(7);

        GraphUtils.addDirectedEdge(graph, 0, 1);
        GraphUtils.addDirectedEdge(graph, 1, 2);

        GraphUtils.addDirectedEdge(graph, 4, 3);
        GraphUtils.addDirectedEdge(graph, 5, 3);
        GraphUtils.addDirectedEdge(graph, 6, 3);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs =
                List.of(
                        List.of(0),
                        List.of(1),
                        List.of(2),
                        List.of(3),
                        List.of(4),
                        List.of(5),
                        List.of(6));

        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }

    @Test
    void testDisjointTreeWith16Nodes() {
        // given
        // node 0 not used since these are 1 based
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(16);

        GraphUtils.addDirectedEdge(graph, 3, 1);
        GraphUtils.addDirectedEdge(graph, 12, 11);
        GraphUtils.addDirectedEdge(graph, 10, 9);
        GraphUtils.addDirectedEdge(graph, 8, 5);
        GraphUtils.addDirectedEdge(graph, 1, 12);
        GraphUtils.addDirectedEdge(graph, 10, 2);
        GraphUtils.addDirectedEdge(graph, 1, 14);
        GraphUtils.addDirectedEdge(graph, 7, 9);
        GraphUtils.addDirectedEdge(graph, 10, 13);
        GraphUtils.addDirectedEdge(graph, 11, 1);
        GraphUtils.addDirectedEdge(graph, 6, 5);
        GraphUtils.addDirectedEdge(graph, 1, 15);
        GraphUtils.addDirectedEdge(graph, 2, 11);
        GraphUtils.addDirectedEdge(graph, 2, 6);
        GraphUtils.addDirectedEdge(graph, 9, 11);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs =
                List.of(
                        List.of(0),
                        List.of(2),
                        List.of(3),
                        List.of(4),
                        List.of(5),
                        List.of(6),
                        List.of(7),
                        List.of(8),
                        List.of(9),
                        List.of(10),
                        List.of(1, 11, 12),
                        List.of(13),
                        List.of(14),
                        List.of(15));

        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }

    @Test
    void testGraphWith9Nodes() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(9);

        GraphUtils.addDirectedEdge(graph, 0, 1);
        GraphUtils.addDirectedEdge(graph, 1, 0);
        GraphUtils.addDirectedEdge(graph, 0, 8);
        GraphUtils.addDirectedEdge(graph, 8, 0);
        GraphUtils.addDirectedEdge(graph, 8, 7);
        GraphUtils.addDirectedEdge(graph, 7, 6);
        GraphUtils.addDirectedEdge(graph, 6, 7);
        GraphUtils.addDirectedEdge(graph, 1, 7);
        GraphUtils.addDirectedEdge(graph, 2, 1);
        GraphUtils.addDirectedEdge(graph, 2, 6);
        GraphUtils.addDirectedEdge(graph, 5, 6);
        GraphUtils.addDirectedEdge(graph, 2, 5);
        GraphUtils.addDirectedEdge(graph, 5, 3);
        GraphUtils.addDirectedEdge(graph, 3, 2);
        GraphUtils.addDirectedEdge(graph, 4, 3);
        GraphUtils.addDirectedEdge(graph, 4, 5);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs =
                List.of(List.of(0, 1, 8),
                        List.of(7, 6),
                        List.of(2, 3, 5),
                        List.of(4));

        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }

    @Test
    void testGraphWith8Nodes() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(8);

        GraphUtils.addDirectedEdge(graph, 0, 1);
        GraphUtils.addDirectedEdge(graph, 1, 2);
        GraphUtils.addDirectedEdge(graph, 2, 0);
        GraphUtils.addDirectedEdge(graph, 3, 4);
        GraphUtils.addDirectedEdge(graph, 3, 7);
        GraphUtils.addDirectedEdge(graph, 4, 5);
        GraphUtils.addDirectedEdge(graph, 5, 0);
        GraphUtils.addDirectedEdge(graph, 5, 6);
        GraphUtils.addDirectedEdge(graph, 6, 0);
        GraphUtils.addDirectedEdge(graph, 6, 2);
        GraphUtils.addDirectedEdge(graph, 6, 4);
        GraphUtils.addDirectedEdge(graph, 7, 3);
        GraphUtils.addDirectedEdge(graph, 7, 5);

        final var algorithm = new TarjanSccAlgorithmAdjacencyList(graph);
        // when
        algorithm.execute();

        // then
        final List<List<Integer>> expectedSccs = List.of(List.of(6, 5, 4), List.of(3, 7), List.of(0, 2, 1));
        Assertions.assertEquals(expectedSccs.size(), algorithm.sccCount());
        Assertions.assertTrue(GraphUtils.isScc(algorithm.getSccs(), expectedSccs));
    }
}
