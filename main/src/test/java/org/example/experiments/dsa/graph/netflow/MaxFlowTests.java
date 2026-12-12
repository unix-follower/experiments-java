package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowGraphEdge;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class MaxFlowTests {
    private List<NetworkFlowProblem> solvers;

    @BeforeEach
    void setUp() {
        solvers = new ArrayList<>();
    }

    void createAllSolvers(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        solvers.add(new CapacityScalingAlgorithmAdjacencyList(numOfNodes, srcNodeIdx, sinkNodeIdx));
        solvers.add(new DinicsAlgorithm(numOfNodes, srcNodeIdx, sinkNodeIdx));
        solvers.add(new EdmondsKarpAdjacencyList(numOfNodes, srcNodeIdx, sinkNodeIdx));
        solvers.add(new FordFulkersonDfsSolverAdjacencyList(numOfNodes, srcNodeIdx, sinkNodeIdx));
        solvers.add(new MinCostMaxFlowWithBellmanFord(numOfNodes, srcNodeIdx, sinkNodeIdx));
        solvers.add(new MinCostMaxFlowJohnsons(numOfNodes, srcNodeIdx, sinkNodeIdx));
    }

    void addEdge(int from, int to, double capacity) {
        for (NetworkFlowProblem solver : solvers) {
            solver.addEdge(from, to, capacity);
        }
    }

    void assertFlow(double flow) {
        for (NetworkFlowProblem solver : solvers) {
            Assertions.assertEquals(solver.getMaxFlow(), flow);
        }
    }

    @Test
    void testLineGraph() {
        // given
        final int numOfNodes = 4;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        addEdge(srcNodeIdx, 0, 5);
        addEdge(0, 1, 3);
        addEdge(1, sinkNodeIdx, 7);

        // when / then
        assertFlow(3);
    }

    @Test
    void testDisconnectedGraph() {
        // given
        final int numOfNodes = 4;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        // There's no edge connecting 0 and 1
        addEdge(srcNodeIdx, 0, 9);
        addEdge(1, sinkNodeIdx, 9);
        // when / then
        assertFlow(0);
    }

    /**
     * <a href="https://crypto.cs.mcgill.ca/~crepeau/COMP251/KeyNoteSlides/07demo-maxflowCS-C.pdf">Test graph</a>
     */
    @Test
    void testSmallFlowGraph() {
        // given
        final int numOfNodes = 6;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        // Source edges
        addEdge(srcNodeIdx, 0, 10);
        addEdge(srcNodeIdx, 1, 10);

        // Sink edges
        addEdge(2, sinkNodeIdx, 10);
        addEdge(3, sinkNodeIdx, 10);

        // Middle edges
        addEdge(0, 1, 2);
        addEdge(0, 2, 4);
        addEdge(0, 3, 8);
        addEdge(1, 3, 9);
        addEdge(3, 2, 6);
        // when / then
        assertFlow(19);
    }

    @Test
    void testClassicNetwork() {
        // given
        final int numOfNodes = 4;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        final int capacity = 10000;
        addEdge(srcNodeIdx, 0, capacity);
        addEdge(srcNodeIdx, 1, capacity);
        addEdge(0, sinkNodeIdx, capacity);
        addEdge(1, sinkNodeIdx, capacity);
        addEdge(0, 1, 1);
        // when / then
        assertFlow(2 * capacity);
    }

    @Test
    void testEvilNetwork() {
        // given
        final int numOfNodes = 250;
        final int sinkNodeIdx = 2 * numOfNodes;
        createAllSolvers(2 * numOfNodes + 1, 0, sinkNodeIdx); // source  = 0

        for (int i = 0; i < numOfNodes - 1; i++) {
            addEdge(i, i + 1, numOfNodes);
        }
        for (int i = 0; i < numOfNodes; i++) {
            addEdge(numOfNodes - 1, numOfNodes + i, 1);
            addEdge(numOfNodes + i, sinkNodeIdx, 1);
        }
        // when / then
        assertFlow(numOfNodes);
    }

    @Test
    void testMediumSizeFlowGraph() {
        // given
        final int numOfNodes = 12;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        // Source edges
        addEdge(srcNodeIdx, 0, 5);
        addEdge(srcNodeIdx, 1, 20);
        addEdge(srcNodeIdx, 2, 10);
        addEdge(0, 1, 3);
        addEdge(0, 5, 4);
        addEdge(1, 4, 14);
        addEdge(1, 5, 14);
        addEdge(2, 1, 5);
        addEdge(2, 3, 4);
        addEdge(3, 4, 3);
        addEdge(3, 9, 11);
        addEdge(4, 6, 4);
        addEdge(4, 8, 22);
        addEdge(5, 6, 8);
        addEdge(5, 7, 3);
        addEdge(6, 7, 12);
        addEdge(7, 8, 9);
        addEdge(7, sinkNodeIdx, 7);
        addEdge(8, 9, 11);
        addEdge(8, sinkNodeIdx, 15);
        addEdge(9, sinkNodeIdx, 60);
        // when / then
        assertFlow(29);
    }

    @Test
    void testFlowInEqualsFlowOut() {
        // given
        final int numOfNodes = 12;
        final int srcNodeIdx = numOfNodes - 1;
        final int sinkNodeIdx = numOfNodes - 2;
        createAllSolvers(numOfNodes, srcNodeIdx, sinkNodeIdx);

        // Source edges
        addEdge(srcNodeIdx, 0, 5);
        addEdge(srcNodeIdx, 1, 20);
        addEdge(srcNodeIdx, 2, 10);
        addEdge(0, 1, 3);
        addEdge(0, 5, 4);
        addEdge(1, 4, 14);
        addEdge(1, 5, 14);
        addEdge(2, 1, 5);
        addEdge(2, 3, 4);
        addEdge(3, 4, 3);
        addEdge(3, 9, 11);
        addEdge(4, 6, 4);
        addEdge(4, 8, 22);
        addEdge(5, 6, 8);
        addEdge(5, 7, 3);
        addEdge(6, 7, 12);
        addEdge(7, 8, 9);
        addEdge(7, sinkNodeIdx, 7);
        addEdge(8, 9, 11);
        addEdge(8, sinkNodeIdx, 15);
        addEdge(9, sinkNodeIdx, 60);

        final double[] inFlows = new double[numOfNodes];
        final double[] outFlows = new double[numOfNodes];
        for (NetworkFlowProblem solver : solvers) {
            // when
            final List<NetFlowGraphEdge>[] graph = solver.getGraph();
            // then
            Arrays.fill(inFlows, 0);
            Arrays.fill(outFlows, 0);
            for (int i = 0; i < numOfNodes; i++) {
                final List<NetFlowGraphEdge> edges = graph[i];
                for (var edge : edges) {
                    inFlows[edge.from()] += edge.flow();
                    outFlows[edge.to()] += edge.flow();
                }
            }

            for (int i = 0; i < numOfNodes; i++) {
                if (i == srcNodeIdx || i == sinkNodeIdx) {
                    continue;
                }
                Assertions.assertEquals(outFlows[i], inFlows[i]);
            }
        }
    }
}
