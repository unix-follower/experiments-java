package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowEdge;
import org.example.experiments.dsa.graph.NetFlowGraphEdge;

import java.util.ArrayList;
import java.util.List;

public abstract class NetworkFlowProblem {
    protected static final double INF = Double.POSITIVE_INFINITY;

    protected final int numOfNodes;
    protected final int srcNodeIdx;
    protected final int sinkNodeIdx;

    protected double maxFlow;
    protected double minCost;

    protected boolean[] minCut;
    protected List<NetFlowGraphEdge>[] graph;

    // 'visited' and 'visitedToken' are variables used for graph sub-routines to
    // track whether a node has been visited or not. In particular, node 'i' was
    // recently visited if visited[i] == visitedToken is true. This is handy
    // because to mark all nodes as unvisited simply increment the visitedToken.
    private int visitedToken = 1;
    private final int[] visited;

    // Indicates whether the network flow algorithm has ran. We should not need to
    // run the solver multiple times, because it always yields the same result.
    private boolean solved;

    /**
     * Use the {@link #addEdge} method to add edges to the graph.
     *
     * @param numOfNodes  - The number of nodes in the graph including source and sink nodes.
     * @param srcNodeIdx  - The index of the source node, 0 <= srcNodeIdx < numOfNodes
     * @param sinkNodeIdx - The index of the sink node, 0 <= sinkNodeIdx < numOfNodes, sinkNodeIdx != srcNodeIdx
     */
    protected NetworkFlowProblem(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        this.numOfNodes = numOfNodes;
        this.srcNodeIdx = srcNodeIdx;
        this.sinkNodeIdx = sinkNodeIdx;
        initializeGraph();
        minCut = new boolean[numOfNodes];
        visited = new int[numOfNodes];
    }

    // Construct an empty graph with n nodes including the source and sink nodes.
    @SuppressWarnings("unchecked")
    private void initializeGraph() {
        graph = new List[numOfNodes];
        for (int i = 0; i < numOfNodes; i++) {
            graph[i] = new ArrayList<>();
        }
    }

    /**
     * Adds a directed edge (and residual edge) to the flow graph.
     *
     * @param from     - The index of the node the directed edge starts at.
     * @param to       - The index of the node the directed edge ends at.
     * @param capacity - The capacity of the edge.
     */
    public void addEdge(int from, int to, double capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity < 0");
        }
        final var edge1 = new NetFlowEdge(from, to, capacity);
        final var edge2 = new NetFlowEdge(to, from, 0);
        edge1.setResidual(edge2);
        edge2.setResidual(edge1);
        graph[from].add(edge1);
        graph[to].add(edge2);
    }

    // Marks node 'i' as visited.
    public void visit(int i) {
        visited[i] = visitedToken;
    }

    // Returns whether or not node 'i' has been visited.
    public boolean visited(int i) {
        return visited[i] == visitedToken;
    }

    // Resets all nodes as unvisited. This is especially useful to do
    // between iterations of finding augmenting paths, O(1)
    public void markAllNodesAsUnvisited() {
        visitedToken++;
    }

    public List<NetFlowGraphEdge>[] getGraph() {
        execute();
        return graph;
    }

    // Returns the maximum flow from the source to the sink.
    public double getMaxFlow() {
        execute();
        return maxFlow;
    }

    // Returns the min cost from the source to the sink.
    // NOTE: This method only applies to min-cost max-flow algorithms.
    public double getMinCost() {
        execute();
        return minCost;
    }

    // Returns the min-cut of this flow network in which the nodes on the "left side"
    // of the cut with the source are marked as true and those on the "right side"
    // of the cut with the sink are marked as false.
    public boolean[] getMinCut() {
        execute();
        return minCut;
    }

    // Wrapper method that ensures we only call solve() once
    private void execute() {
        if (solved) {
            return;
        }
        solved = true;
        solve();
    }

    // Method to implement which solves the network flow problem.
    public abstract void solve();
}
