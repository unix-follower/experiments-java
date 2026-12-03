package org.example.experiments.dsa.graph;

import org.example.experiments.dsa.UnionFind;

import java.util.Arrays;

/**
 * An implementation of Kruskal's MST algorithm using an edge list.
 * <p>Time Complexity: O(ElogE)</p>
 */
public class KruskalAlgorithm {
    private KruskalAlgorithm() {
    }

    static class KruskalUnionFind extends UnionFind {
        public KruskalUnionFind(int numOfElements) {
            super(numOfElements);
        }

        private void pathCompression(int parentToFind, int root) {
            int parent = parentToFind;
            while (parent != root) {
                final int next = parents[parent];
                parents[parent] = root;
                parent = next;
            }
        }

        public int find(int parentToFind) {
            int root = parentToFind;
            while (root != parents[root]) {
                root = parents[root];
            }
            pathCompression(parentToFind, root);
            return root;
        }

        public void union(int firstComponentParent, int secondComponentParent) {
            final int root1 = find(firstComponentParent);
            final int root2 = find(secondComponentParent);
            if (root1 == root2) {
                return;
            }
            if (componentSizes[root1] < componentSizes[root2]) {
                componentSizes[root2] += componentSizes[root1];
                parents[root1] = root2;
            } else {
                componentSizes[root1] += componentSizes[root2];
                parents[root2] = root1;
            }
        }
    }

    /**
     * @param edges a graph represented as an edge list
     * @return a Minimum Spanning Tree (MST) cost if there exists the MST, otherwise it returns null.
     */
    public static Double kruskals(WeightedEdge[] edges, int numOfElements) {
        if (edges == null) {
            return null;
        }

        double sum = 0;
        Arrays.sort(edges);
        final var unionFind = new KruskalUnionFind(numOfElements);

        for (var edge : edges) {
            // Skip this edge to avoid creating a cycle in MST
            if (unionFind.connected(edge.from(), edge.to())) {
                continue;
            }

            // Include this edge
            unionFind.union(edge.from(), edge.to());
            sum += edge.weight();

            // Optimization to stop early if we found an MST that includes all the nodes
            if (unionFind.componentSize(0) == numOfElements) {
                break;
            }
        }

        // Make sure we have an MST that includes all the nodes
        if (unionFind.componentSize(0) != numOfElements) {
            return null;
        }

        return sum;
    }
}
