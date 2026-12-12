package org.example.experiments.dsa.graph.netflow;

import org.example.experiments.dsa.graph.NetFlowEdge;
import org.example.experiments.dsa.graph.NetFlowGraphEdge;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

import static java.lang.Math.min;

/**
 * Min cost max flow implementation using Johnson's algorithm
 * (initial Bellman-Ford + subsequent Dijkstra runs) as a method of finding augmenting paths.
 * <p/>Time Complexity: O(E²Vlog(V))
 */
public class MinCostMaxFlowJohnsons extends NetworkFlowProblem {
    public MinCostMaxFlowJohnsons(int numOfNodes, int srcNodeIdx, int sinkNodeIdx) {
        super(numOfNodes, srcNodeIdx, sinkNodeIdx);
    }

    private void init() {
        final double[] distances = new double[numOfNodes];
        Arrays.fill(distances, INF);
        distances[srcNodeIdx] = 0;

        // Run Bellman-Ford algorithm to get the optimal distance to each node, O(VE)
        for (int i = 0; i < numOfNodes - 1; i++) {
            for (List<NetFlowGraphEdge> edges : graph) {
                for (var edge : edges) {
                    if (edge.remainingCapacity() > 0 && distances[edge.from()] + edge.weight() < distances[edge.to()]) {
                        distances[edge.to()] = distances[edge.from()] + edge.weight();
                    }
                }
            }
        }

        adjustEdgeCosts(distances);
    }

    // Adjust edge costs to be non-negative for Dijkstra's algorithm, O(E)
    private void adjustEdgeCosts(double[] distances) {
        for (int from = 0; from < numOfNodes; from++) {
            for (var edge : graph[from]) {
                if (edge.remainingCapacity() > 0) {
                    edge.setWeight(edge.weight() + distances[from] - distances[edge.to()]);
                } else {
                    edge.setWeight(0);
                }
            }
        }
    }

    @Override
    public void solve() {
        init();

        // Sum up the bottlenecks on each augmenting path to find the max flow and min cost.
        List<NetFlowGraphEdge> path;
        while (!(path = getAugmentingPath()).isEmpty()) {
            // Find bottleneck edge value along path.
            double bottleneck = Double.MAX_VALUE;
            for (var edge : path) {
                bottleneck = min(bottleneck, edge.remainingCapacity());
            }

            // Retrace path while augmenting the flow
            for (var edge : path) {
                edge.augment(bottleneck);
                minCost += bottleneck * edge.originalCost();
            }
            maxFlow += bottleneck;
        }
    }

    private class Node implements Comparable<Node> {
        int id;
        double value;

        public Node(int id, double value) {
            this.id = id;
            this.value = value;
        }

        @Override
        public int compareTo(Node other) {
            return (int) (value - other.value);
        }
    }

    /**
     * Finds an augmenting path from the source node to the sink using Johnson's
     * shortest path algorithm. First, Bellman-Ford was ran to get the shortest
     * path from the source to every node, and then the graph was cost adjusted
     * to remove negative edge weights so that Dijkstra's can be used in
     * subsequent runs for improved time complexity.
     */
    private List<NetFlowGraphEdge> getAugmentingPath() {
        final double[] distances = new double[numOfNodes];
        Arrays.fill(distances, INF);
        distances[srcNodeIdx] = 0;

        markAllNodesAsUnvisited();
        final NetFlowGraphEdge[] prev = new NetFlowEdge[numOfNodes];

        final PriorityQueue<Node> queue = new PriorityQueue<>();
        queue.offer(new Node(srcNodeIdx, 0));

        // Run Dijkstra's to find augmenting path.
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            visit(node.id);
            if (distances[node.id] < node.value) {
                continue;
            }
            final List<NetFlowGraphEdge> edges = graph[node.id];
            for (int i = 0; i < edges.size(); i++) {
                var edge = edges.get(i);
                if (visited(edge.to())) {
                    continue;
                }
                final double newDistance = distances[edge.from()] + edge.weight();
                if (edge.remainingCapacity() > 0 && newDistance < distances[edge.to()]) {
                    prev[edge.to()] = edge;
                    distances[edge.to()] = newDistance;
                    queue.offer(new Node(edge.to(), distances[edge.to()]));
                }
            }
        }

        final List<NetFlowGraphEdge> path = new LinkedList<>();
        if (distances[sinkNodeIdx] == INF) {
            return path;
        }

        adjustEdgeCosts(distances);

        for (var edge = prev[sinkNodeIdx]; edge != null; edge = prev[edge.from()]) {
            path.addFirst(edge);
        }
        return path;
    }
}
