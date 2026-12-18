package org.example.experiments.dsa.graph;

import org.example.experiments.dsa.UnionFind;

import java.util.List;

/**
 * Connected Components (Union-Find)
 *
 * <p>Finds all connected components of an undirected graph using a Union-Find
 * data structure. Each edge merges the two endpoint components; the final number
 * of disjoint sets is the component count.
 *
 * <p>For directed graphs, use Tarjan's or Kosaraju's algorithm to find
 * <em>strongly</em> connected components instead.
 *
 * <p>Time:  O(V + E * α(V)) ≈ O(V + E)</p>
 * Space: O(V)
 */
public class ConnectedComponentsUnionFind {
    private final int totalVertices;
    private final List<List<Integer>> graph;
    private boolean solved;
    private UnionFind unionFind;

    public ConnectedComponentsUnionFind(List<List<Integer>> adjacencyListGraph) {
        if (adjacencyListGraph == null) {
            throw new IllegalArgumentException();
        }
        this.totalVertices = adjacencyListGraph.size();
        this.graph = adjacencyListGraph;
    }

    /**
     * @return the number of connected components.
     */
    public int countComponents() {
        solve();
        return unionFind.components();
    }

    /**
     * @return the component id (root node) of the given node.
     */
    public int componentId(int node) {
        solve();
        return unionFind.find(node);
    }

    /**
     * @return the size of the component that the given node belongs to.
     */
    public int componentSize(int node) {
        solve();
        return unionFind.componentSize(unionFind.find(node));
    }

    private void solve() {
        if (solved) {
            return;
        }

        unionFind = new UnionFind(totalVertices);
        for (int from = 0; from < totalVertices; from++) {
            for (int to : graph.get(from)) {
                unionFind.union(from, to);
            }
        }

        solved = true;
    }
}
