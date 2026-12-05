package org.example.experiments.dsa.graph;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

class BoruvkaAlgorithmTest {
    @Test
    void testNullGraphThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new BoruvkaAlgorithm(5, null));
    }

    @Test
    void testSingleNode() {
        // given
        final var graph = new WeightedEdge[0];
        final var algorithm = new BoruvkaAlgorithm(1, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(0, mstCost.getAsDouble());
        Assertions.assertEquals(0, mst.get().size());
    }

    @Test
    void testTwoNodesConnected() {
        // given
        final var graph = new WeightedEdge[]{new WeightedEdge(0, 1, 5)};
        final var algorithm = new BoruvkaAlgorithm(2, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(5, mstCost.getAsDouble());
        Assertions.assertEquals(1, mst.get().size());
    }

    @Test
    void testTwoNodesDisconnected() {
        // given
        final var graph = new WeightedEdge[0];
        final var algorithm = new BoruvkaAlgorithm(2, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        // then
        Assertions.assertTrue(mstCost.isEmpty());
        Assertions.assertTrue(algorithm.getMst().isEmpty());
    }

    @Test
    void testSimpleTriangle() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(1, 2, 2),
                new WeightedEdge(0, 2, 3)};
        final var algorithm = new BoruvkaAlgorithm(3, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(3, mstCost.getAsDouble());
        Assertions.assertEquals(2, mst.get().size());
    }

    @Test
    void testDisconnectedGraph() {
        // given Two separate components: {0,1} and {2,3}
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(2, 3, 2)};
        final var algorithm = new BoruvkaAlgorithm(4, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        // then
        Assertions.assertTrue(mstCost.isEmpty());
        Assertions.assertTrue(algorithm.getMst().isEmpty());
    }

    @Test
    void testLinearGraph() {
        // given
        // 0 -- 1 -- 2 -- 3 -- 4
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(1, 2, 2),
                new WeightedEdge(2, 3, 3),
                new WeightedEdge(3, 4, 4)
        };
        final var algorithm = new BoruvkaAlgorithm(5, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(10, mstCost.getAsDouble());
        Assertions.assertEquals(4, mst.get().size());
    }

    @Test
    void testCompleteGraphWith4Nodes() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(0, 2, 4),
                new WeightedEdge(0, 3, 3),
                new WeightedEdge(1, 2, 2),
                new WeightedEdge(1, 3, 5),
                new WeightedEdge(2, 3, 6)
        };
        final var algorithm = new BoruvkaAlgorithm(4, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then MST should be: 0-1 (1), 1-2 (2), 0-3 (3) = 6
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(6, mstCost.getAsDouble());
        Assertions.assertEquals(3, mst.get().size());
    }

    @Test
    void testGraphWithZeroWeightEdges() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 0),
                new WeightedEdge(1, 2, 0),
                new WeightedEdge(2, 3, 0)};
        final var algorithm = new BoruvkaAlgorithm(4, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(0, mstCost.getAsDouble());
        Assertions.assertEquals(3, mst.get().size());
    }

    @Test
    void testGraphWithNegativeWeightEdges() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, -5),
                new WeightedEdge(1, 2, -3),
                new WeightedEdge(0, 2, 10)};
        final var algorithm = new BoruvkaAlgorithm(3, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(-8, mstCost.getAsDouble());
        Assertions.assertEquals(2, mst.get().size());
    }

    @Test
    void testGraphWithEqualWeightEdges() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 5),
                new WeightedEdge(1, 2, 5),
                new WeightedEdge(2, 3, 5),
                new WeightedEdge(3, 0, 5),
                new WeightedEdge(0, 2, 5)
        };
        final var algorithm = new BoruvkaAlgorithm(4, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(15, mstCost.getAsDouble());
        Assertions.assertEquals(3, mst.get().size());
    }

    @Test
    void testStarGraph() {
        // given
        // Node 0 is connected to all other nodes
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(0, 2, 2),
                new WeightedEdge(0, 3, 3),
                new WeightedEdge(0, 4, 4)
        };
        final var algorithm = new BoruvkaAlgorithm(5, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(10, mstCost.getAsDouble());
        Assertions.assertEquals(4, mst.get().size());
    }

    @Test
    void testMstIsIdempotent() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(1, 2, 2),
                new WeightedEdge(0, 2, 3)};
        final var algorithm = new BoruvkaAlgorithm(3, graph);

        // Call multiple times to verify idempotency
        // when
        final OptionalDouble mstCost1 = algorithm.getMstCost();
        final OptionalDouble mstCost2 = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst1 = algorithm.getMst();
        final Optional<List<WeightedEdge>> mst2 = algorithm.getMst();
        // then
        Assertions.assertTrue(mstCost1.isPresent());
        Assertions.assertTrue(mstCost2.isPresent());

        final double cost1 = mstCost1.getAsDouble();
        final double cost2 = mstCost2.getAsDouble();
        Assertions.assertEquals(cost2, cost1);

        Assertions.assertTrue(mst1.isPresent());
        Assertions.assertTrue(mst2.isPresent());
        Assertions.assertEquals(mst2.get(), mst1.get());
    }

    @Test
    void testGraphWith8Nodes() {
        // given
        //                  1                 7                 2
        //   0 ---------------  1 ---------------  2 ---------------  3
        //   |                  |                  |                  |
        //   |                  |                  |                  |
        // 4 |                3 |                5 |                6 |
        //   |                  |                  |                  |
        //   |                  |                  |                  |
        //   4 ---------------  5 ---------------  6 ---------------  7
        //                  8                 2                 9
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(1, 2, 7),
                new WeightedEdge(2, 3, 2),
                new WeightedEdge(0, 4, 4),
                new WeightedEdge(1, 5, 3),
                new WeightedEdge(2, 6, 5),
                new WeightedEdge(3, 7, 6),
                new WeightedEdge(4, 5, 8),
                new WeightedEdge(5, 6, 2),
                new WeightedEdge(6, 7, 9),
        };

        final var algorithm = new BoruvkaAlgorithm(8, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then Known MST cost for this classic graph
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(23, mstCost.getAsDouble());
        Assertions.assertEquals(7, mst.get().size());
    }

    @Test
    void testLargerGraph() {
        // given
        // A more complex graph to ensure algorithm works on larger inputs
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 4),
                new WeightedEdge(0, 7, 8),
                new WeightedEdge(1, 2, 8),
                new WeightedEdge(1, 7, 11),
                new WeightedEdge(2, 3, 7),
                new WeightedEdge(2, 5, 4),
                new WeightedEdge(2, 8, 2),
                new WeightedEdge(3, 4, 9),
                new WeightedEdge(3, 5, 14),
                new WeightedEdge(4, 5, 10),
                new WeightedEdge(5, 6, 2),
                new WeightedEdge(6, 7, 1),
                new WeightedEdge(6, 8, 6),
                new WeightedEdge(7, 8, 7)
        };
        final var algorithm = new BoruvkaAlgorithm(9, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then Known MST cost for this classic graph
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(37, mstCost.getAsDouble());
        Assertions.assertEquals(8, mst.get().size());
    }

    @Test
    void testMstEdgesFormSpanningTree() {
        // given
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 1),
                new WeightedEdge(1, 2, 2),
                new WeightedEdge(2, 3, 3),
                new WeightedEdge(3, 0, 4),
                new WeightedEdge(0, 2, 5)
        };
        final var algorithm = new BoruvkaAlgorithm(4, graph);
        // when
        final Optional<List<WeightedEdge>> mstOpt = algorithm.getMst();
        // then
        Assertions.assertTrue(mstOpt.isPresent());
        final List<WeightedEdge> mst = mstOpt.get();
        Assertions.assertEquals(3, mst.size());

        // Verify MST connects all nodes (using simple connectivity check)
        final Set<Integer> connected = new HashSet<>();
        connected.add(mst.getFirst().from());
        connected.add(mst.getFirst().to());

        boolean changed = true;
        while (changed) {
            changed = false;
            for (var edge : mst) {
                if (connected.contains(edge.from()) && !connected.contains(edge.to())) {
                    connected.add(edge.to());
                    changed = true;
                } else if (connected.contains(edge.to()) && !connected.contains(edge.from())) {
                    connected.add(edge.from());
                    changed = true;
                }
            }
        }
        Assertions.assertEquals(4, connected.size());
    }

    @Test
    void testParallelEdges() {
        // given
        // Multiple edges between same nodes
        final var graph = new WeightedEdge[]{
                new WeightedEdge(0, 1, 5),
                new WeightedEdge(0, 1, 3),
                new WeightedEdge(0, 1, 7),
                new WeightedEdge(1, 2, 2)
        };
        final var algorithm = new BoruvkaAlgorithm(3, graph);
        // when
        final OptionalDouble mstCost = algorithm.getMstCost();
        final Optional<List<WeightedEdge>> mst = algorithm.getMst();
        // then Should pick the minimum weight edge between 0 and 1
        Assertions.assertTrue(mstCost.isPresent());
        Assertions.assertTrue(mst.isPresent());
        Assertions.assertEquals(5, mstCost.getAsDouble());
        Assertions.assertEquals(2, mst.get().size());
    }
}
