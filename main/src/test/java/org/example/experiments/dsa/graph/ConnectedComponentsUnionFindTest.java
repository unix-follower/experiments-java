package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ConnectedComponentsUnionFindTest {
    @Test
    void testNullGraphThrows() {
        assertThrows(IllegalArgumentException.class, () -> new ConnectedComponentsUnionFind(null));
    }

    @Test
    void testEmptyGraph() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(0);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(0, unionFind.countComponents());
    }

    @Test
    void testSingleNode() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(1);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(1, unionFind.countComponents());
        Assertions.assertEquals(1, unionFind.componentSize(0));
    }

    @Test
    void testTwoNodesConnected() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(2);
        GraphUtils.addUndirectedEdge(graph, 0, 1);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(1, unionFind.countComponents());
        Assertions.assertEquals(unionFind.componentId(1), unionFind.componentId(0));
        Assertions.assertEquals(2, unionFind.componentSize(0));
        Assertions.assertEquals(2, unionFind.componentSize(1));
    }

    @Test
    void testTwoNodesDisconnected() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(2);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(2, unionFind.countComponents());
        Assertions.assertNotEquals(unionFind.componentId(1), unionFind.componentId(0));
        Assertions.assertEquals(1, unionFind.componentSize(0));
        Assertions.assertEquals(1, unionFind.componentSize(1));
    }

    @Test
    void testAllIsolatedNodes() {
        // given
        final int nodes = 5;
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(nodes);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(5, unionFind.countComponents());
        for (int i = 0; i < nodes; i++) {
            Assertions.assertEquals(1, unionFind.componentSize(i));
        }
    }

    @Test
    void testFullyConnectedGraph() {
        // given
        final int nodes = 4;
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(nodes);
        GraphUtils.addUndirectedEdge(graph, 0, 1);
        GraphUtils.addUndirectedEdge(graph, 0, 2);
        GraphUtils.addUndirectedEdge(graph, 0, 3);
        GraphUtils.addUndirectedEdge(graph, 1, 2);
        GraphUtils.addUndirectedEdge(graph, 1, 3);
        GraphUtils.addUndirectedEdge(graph, 2, 3);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(1, unionFind.countComponents());
        for (int i = 0; i < nodes; i++) {
            Assertions.assertEquals(4, unionFind.componentSize(i));
        }
    }

    @Test
    void test11VerticesGraph() {
        // given
        // {0,1,2}, {3,4,6,9}, {5}, {7,8}, {10}
        // 0 --- 1       3 --- 6
        // |   /         |     |
        // |  /          |     |
        // 2             4     9
        //
        // 5       7 --- 8       10
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(11);
        GraphUtils.addUndirectedEdge(graph, 0, 1);
        GraphUtils.addUndirectedEdge(graph, 0, 2);
        GraphUtils.addUndirectedEdge(graph, 1, 2);
        GraphUtils.addUndirectedEdge(graph, 3, 4);
        GraphUtils.addUndirectedEdge(graph, 3, 6);
        GraphUtils.addUndirectedEdge(graph, 6, 9);
        GraphUtils.addUndirectedEdge(graph, 7, 8);

        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(5, unionFind.countComponents());

        // Nodes in the same component share the same id.
        Assertions.assertEquals(unionFind.componentId(1), unionFind.componentId(0));
        Assertions.assertEquals(unionFind.componentId(2), unionFind.componentId(0));
        Assertions.assertEquals(unionFind.componentId(4), unionFind.componentId(3));
        Assertions.assertEquals(unionFind.componentId(6), unionFind.componentId(3));
        Assertions.assertEquals(unionFind.componentId(9), unionFind.componentId(3));
        Assertions.assertEquals(unionFind.componentId(8), unionFind.componentId(7));

        // Nodes in different components have different ids.
        final Set<Integer> roots = new HashSet<>();
        roots.add(unionFind.componentId(0));
        roots.add(unionFind.componentId(3));
        roots.add(unionFind.componentId(5));
        roots.add(unionFind.componentId(7));
        roots.add(unionFind.componentId(10));
        Assertions.assertEquals(5, roots.size());

        // Component sizes.
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(4, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(5));
        Assertions.assertEquals(2, unionFind.componentSize(7));
        Assertions.assertEquals(1, unionFind.componentSize(10));
    }

    @Test
    void testLinearChain() {
        // given
        // 0 - 1 - 2 - 3 - 4
        final int nodes = 5;
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(nodes);
        GraphUtils.addUndirectedEdge(graph, 0, 1);
        GraphUtils.addUndirectedEdge(graph, 1, 2);
        GraphUtils.addUndirectedEdge(graph, 2, 3);
        GraphUtils.addUndirectedEdge(graph, 3, 4);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(1, unionFind.countComponents());
        for (int i = 0; i < nodes; i++) {
            Assertions.assertEquals(5, unionFind.componentSize(i));
        }
    }

    @Test
    void testSelfLoop() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(2);
        GraphUtils.addUndirectedEdge(graph, 0, 0);
        // when / then
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        Assertions.assertEquals(2, unionFind.countComponents());
        Assertions.assertEquals(1, unionFind.componentSize(0));
        Assertions.assertEquals(1, unionFind.componentSize(1));
    }

    @Test
    void testIdempotent() {
        // given
        final List<List<Integer>> graph = GraphUtils.createEmptyGraph(3);
        GraphUtils.addUndirectedEdge(graph, 0, 1);
        final var unionFind = new ConnectedComponentsUnionFind(graph);
        // when / then
        Assertions.assertEquals(2, unionFind.countComponents());
        Assertions.assertEquals(2, unionFind.countComponents());
        Assertions.assertEquals(unionFind.componentId(0), unionFind.componentId(0));
        Assertions.assertEquals(unionFind.componentSize(0), unionFind.componentSize(0));
    }
}
