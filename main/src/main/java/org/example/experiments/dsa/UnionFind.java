package org.example.experiments.dsa;

/**
 * Union-Find (Disjoint Set)
 * <p>Time: O(α(n)) amortized per find/unify, where α is the inverse Ackermann function</p>
 * Space: O(n)
 */
public class UnionFind {
    /**
     * The number of elements in this union find
     */
    private final int size;

    /**
     * Tracks the number of components in the union find
     */
    private int numComponents;

    /**
     * Tracks the size of each component
     */
    protected final int[] componentSizes;

    /**
     * parent[i] points to the parent of i, if parent[i] = i then i is a root node
     */
    protected final int[] parents;

    /**
     * Creates a Union-Find with n elements, each in its own component.
     */
    public UnionFind(int numOfElements) {
        if (numOfElements <= 0) {
            throw new IllegalArgumentException("numOfElements must be > 0");
        }

        this.size = numComponents = numOfElements;
        componentSizes = new int[numOfElements];
        parents = new int[numOfElements];

        for (int i = 0; i < numOfElements; i++) {
            parents[i] = i; // Link to itself (self root)
            componentSizes[i] = 1; // Each component is originally of size one
        }
    }

    /**
     * Uses path compression to flatten the tree structure.
     *
     * @param parentToFind the element to find the root of
     * @return the root of the component containing parentToFind
     */
    public int find(int parentToFind) {
        if (parentToFind == parents[parentToFind]) {
            return parentToFind;
        }
        final int parent = find(parents[parentToFind]);
        parents[parentToFind] = parent;
        return parent;
    }

    /**
     * @return true if elements p and q are in the same component.
     */
    public boolean connected(int p, int q) {
        return find(p) == find(q);
    }

    /**
     * @return the size of the component containing element parentToFind.
     */
    public int componentSize(int parentToFind) {
        return componentSizes[find(parentToFind)];
    }

    /**
     * @return the total number of elements.
     */
    public int size() {
        return size;
    }

    /**
     * @return the number of disjoint components.
     */
    public int components() {
        return numComponents;
    }

    /**
     * Merges the components containing elements firstComponentParent and secondComponentParent.
     * Uses union by size to keep the tree balanced.
     */
    public void union(int firstComponentParent, int secondComponentParent) {
        final int root1 = find(firstComponentParent);
        final int root2 = find(secondComponentParent);

        if (root1 == root2) {
            return;
        }

        // Merge smaller component into the larger one
        if (componentSizes[root1] < componentSizes[root2]) {
            componentSizes[root2] += componentSizes[root1];
            parents[root1] = root2;
            componentSizes[root1] = 0;
        } else {
            componentSizes[root1] += componentSizes[root2];
            parents[root2] = root1;
            componentSizes[root2] = 0;
        }

        numComponents--;
    }
}
