package org.example.experiments.dsa.graph;

import org.example.experiments.dsa.MinIndexedDHeap;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class DijkstraShortestPath implements DijkstraAlgorithm<GraphVertex> {
    public static DijkstraAlgorithm<Integer> withDenseGraph(DirectedGraph<Integer, WeightedEdge> graph) {
        return new WithDenseGraph(graph, null);
    }

    public static DijkstraAlgorithm<Integer> withDenseGraph(
            DirectedGraph<Integer, WeightedEdge> graph, AlgorithmListener<Integer> listener) {
        return new WithDenseGraph(graph, listener);
    }

    private final int numberOfNodes;
    private double[] distances;
    private final Graph<GraphVertex, DirectedWeightedGraphEdge> graph;
    private VertexPath vertexPath;

    public DijkstraShortestPath(Graph<GraphVertex, DirectedWeightedGraphEdge> graph) {
        this.numberOfNodes = graph.getVertices().size();
        this.graph = graph;
    }

    @Override
    public double computeDistance(GraphVertex startVertex, GraphVertex targetVertex) {
        // TODO: implement
        return 0;
    }

    @Override
    public GraphPath<GraphVertex> findShortestPath(GraphVertex sourceVertex, GraphVertex targetVertex) {
        distances = new double[numberOfNodes];
        // Assume that all nodes are unreachable from the source vertex
        Arrays.fill(distances, Double.POSITIVE_INFINITY);
        // set distance to the source vertex to 0
        distances[sourceVertex.nodeId()] = 0;

        vertexPath = new VertexPath();

        final var priorityQueue = new PriorityQueue<NodeDistancePair>();
        priorityQueue.offer(new NodeDistancePair(sourceVertex, 0));

        final boolean[] visited = new boolean[numberOfNodes];

        while (!priorityQueue.isEmpty()) {
            final var nodeDistancePair = priorityQueue.poll();
            final var node = nodeDistancePair.vertex();
            final int nodeId = node.nodeId();
            visited[nodeId] = true;

            if (distances[nodeId] < nodeDistancePair.distance()) {
                // The cheaper path is already found
                continue;
            }

            for (DirectedWeightedGraphEdge edge : graph.getEdges(nodeId)) {
                if (visited[edge.to().nodeId()]) {
                    continue; // Skip visited node
                }

                // Minimizing distances
                relaxEdge(edge, priorityQueue, nodeId);
            }

            // Return early because the distance cannot be improved further.
            if (nodeId == targetVertex.nodeId()) {
                return vertexPath;
            }
        }
        // No path between the starting node and the destination node
        vertexPath.setTotalWeight(Double.POSITIVE_INFINITY);
        return vertexPath;
    }

    private void relaxEdge(DirectedWeightedGraphEdge edge, Queue<NodeDistancePair> priorityQueue, int nodeId) {
        final double distanceToNextVertex = distances[edge.from().nodeId()] + edge.weight();
        if (distanceToNextVertex < distances[edge.to().nodeId()]) {
            distances[edge.to().nodeId()] = distanceToNextVertex;
            vertexPath.setTotalWeight(distanceToNextVertex);
            final var vertex = new Vertex(edge.to().nodeId(), "vertex_" + nodeId);
            vertexPath.addVertex(vertex);
            priorityQueue.offer(new NodeDistancePair(vertex, distances[edge.to().nodeId()]));
        }
    }

    private static class WithDenseGraph implements DijkstraAlgorithm<Integer> {
        private final int numberOfNodes;
        private double[] distances;
        private final DirectedGraph<Integer, WeightedEdge> graph;
        private final AlgorithmListener<Integer> listener;

        public WithDenseGraph(
                DirectedGraph<Integer, WeightedEdge> graph,
                AlgorithmListener<Integer> listener) {
            this.numberOfNodes = graph.getVertices().size();
            this.graph = graph;
            this.listener = listener != null ? listener : (_, _, _) -> {
            };
        }

        @Override
        public GraphPath<Integer> findShortestPath(Integer sourceVertex, Integer targetVertex) {
            // TODO: implement
            return null;
        }

        @Override
        public double computeDistance(Integer startVertex, Integer targetVertex) {
            distances = new double[numberOfNodes];
            // Assume that all nodes are unreachable from the source vertex
            Arrays.fill(distances, Double.POSITIVE_INFINITY);
            // set distance to the source vertex to 0
            distances[startVertex] = 0;

            final var priorityQueue = new PriorityQueue<NodeDistancePair>();
            priorityQueue.offer(new NodeDistancePair(new Vertex(startVertex, "start_vertex"), 0));

            final boolean[] visited = new boolean[numberOfNodes];

            while (!priorityQueue.isEmpty()) {
                final var nodeDistancePair = priorityQueue.poll();
                final var node = nodeDistancePair.vertex();
                final int nodeId = node.nodeId();
                visited[nodeId] = true;

                if (distances[nodeId] < nodeDistancePair.distance()) {
                    // The cheaper path is already found
                    continue;
                }

                for (WeightedEdge edge : graph.getEdges(nodeId)) {
                    if (visited[edge.to()]) {
                        continue; // Skip visited node
                    }

                    // Minimizing distances
                    relaxEdge(edge, priorityQueue, nodeId);
                }

                // Return early because the distance cannot be improved further.
                if (nodeId == targetVertex) {
                    return distances[targetVertex];
                }
            }
            // No path between the starting node and the destination node
            return Double.POSITIVE_INFINITY;
        }

        private void relaxEdge(WeightedEdge edge, Queue<NodeDistancePair> priorityQueue, int nodeId) {
            final double distanceToNextVertex = distances[edge.from()] + edge.weight();
            if (distanceToNextVertex < distances[edge.to()]) {
                listener.onEdgeRelaxed(nodeId, edge.from(), distanceToNextVertex);
                distances[edge.to()] = distanceToNextVertex;
                final var vertex = new Vertex(edge.to(), "vertex_" + nodeId);
                priorityQueue.offer(new NodeDistancePair(vertex, distances[edge.to()]));
            }
        }
    }

    static class WithDHeap implements DijkstraAlgorithm<Integer> {
        private final int numberOfNodes;

        private int edgeCount;
        private double[] distances;
        private Integer[] predecessors;
        private final List<List<WeightedEdge>> graph;

        public WithDHeap(int numberOfNodes) {
            this.numberOfNodes = numberOfNodes;
            this.graph = new ArrayList<>(numberOfNodes);
            for (int i = 0; i < numberOfNodes; i++) {
                graph.add(new ArrayList<>());
            }
        }

        public void addEdge(int from, int to, int cost) {
            edgeCount++;
            graph.get(from).add(new WeightedEdge(from, to, cost));
        }

        public List<List<WeightedEdge>> getGraph() {
            return graph;
        }

        /**
         * Relax edge by updating minimum cost if applicable
         */
        private void relaxEdge(WeightedEdge edge, int nodeId, MinIndexedDHeap<Double> ipq) {
            final double newDistance = distances[nodeId] + edge.weight();
            if (newDistance < distances[edge.to()]) {
                predecessors[edge.to()] = nodeId;
                distances[edge.to()] = newDistance;
                // Insert the cost of going to a node for the first time in the PQ,
                // or try updating it to a better value by calling decrease.
                if (!ipq.contains(edge.to())) {
                    ipq.insert(edge.to(), newDistance);
                } else {
                    ipq.decrease(edge.to(), newDistance);
                }
            }
        }

        /**
         * Reconstructs the shortest path (of nodes) from 'start' to 'end' inclusive.
         *
         * @return An array of node indexes of the shortest path from 'start' to 'end'. If 'start' and
         * 'end' are not connected then an empty list is returned.
         */
        public List<Integer> reconstructPath(int start, int end) {
            computeDistance(start, end);
            final var path = new LinkedList<Integer>();
            if (distances[end] == Double.POSITIVE_INFINITY) {
                return path;
            }
            for (int at = end; at != start; at = predecessors[at]) {
                path.addFirst(at);
            }
            path.addFirst(start);
            return path;
        }

        @Override
        public double computeDistance(Integer startVertex, Integer targetVertex) {
            // Keep an Indexed Priority Queue (IPQ) of the next most promising node to visit
            final int degree = edgeCount / numberOfNodes;
            final var ipq = new MinIndexedDHeap<Double>(degree, numberOfNodes);
            ipq.insert(startVertex, 0.0);

            distances = new double[numberOfNodes];
            // Assume that all nodes are unreachable from the source vertex
            Arrays.fill(distances, Double.POSITIVE_INFINITY);
            // Set distance to the source vertex to 0
            distances[startVertex] = 0.0;

            final boolean[] visited = new boolean[numberOfNodes];
            predecessors = new Integer[numberOfNodes];

            while (!ipq.isEmpty()) {
                final int nodeId = ipq.peekMinKeyIndex();

                visited[nodeId] = true;
                final double minValue = ipq.pollMinValue();

                // We already found a better path before the processing of this node
                if (minValue > distances[nodeId]) {
                    continue;
                }

                for (var edge : graph.get(nodeId)) {
                    if (visited[edge.to()]) {
                        continue;
                    }

                    relaxEdge(edge, nodeId, ipq);
                }

                // Once we've processed the end node we can return early because the
                // distance cannot improve after this point.
                if (nodeId == targetVertex) {
                    return distances[targetVertex];
                }
            }
            // No path between the starting node and the destination node
            return Double.POSITIVE_INFINITY;
        }

        @Override
        public GraphPath<Integer> findShortestPath(Integer sourceVertex, Integer targetVertex) {
            throw new UnsupportedOperationException();
        }
    }
}
