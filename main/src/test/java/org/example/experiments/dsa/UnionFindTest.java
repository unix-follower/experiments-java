package org.example.experiments.dsa;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UnionFindTest {
    @Test
    void testNumComponents() {
        // given
        final var unionFind = new UnionFind(5);
        // when / then
        Assertions.assertEquals(5, unionFind.components());

        // when
        unionFind.union(0, 1);
        // then
        Assertions.assertEquals(4, unionFind.components());

        // when
        unionFind.union(1, 0);
        // then
        Assertions.assertEquals(4, unionFind.components());

        // when
        unionFind.union(1, 2);
        // then
        Assertions.assertEquals(3, unionFind.components());

        // when
        unionFind.union(0, 2);
        // then
        Assertions.assertEquals(3, unionFind.components());

        // when
        unionFind.union(2, 1);
        // then
        Assertions.assertEquals(3, unionFind.components());

        // when
        unionFind.union(3, 4);
        // then
        Assertions.assertEquals(2, unionFind.components());

        // when
        unionFind.union(4, 3);
        // then
        Assertions.assertEquals(2, unionFind.components());

        // when
        unionFind.union(1, 3);
        // then
        Assertions.assertEquals(1, unionFind.components());

        // when
        unionFind.union(4, 0);
        // then
        Assertions.assertEquals(1, unionFind.components());
    }

    @Test
    void testComponentSize() {
        // given
        final var unionFind = new UnionFind(5);
        // when / then
        Assertions.assertEquals(1, unionFind.componentSize(0));
        Assertions.assertEquals(1, unionFind.componentSize(1));
        Assertions.assertEquals(1, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(0, 1);
        // then
        Assertions.assertEquals(2, unionFind.componentSize(0));
        Assertions.assertEquals(2, unionFind.componentSize(1));
        Assertions.assertEquals(1, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(1, 0);
        // then
        Assertions.assertEquals(2, unionFind.componentSize(0));
        Assertions.assertEquals(2, unionFind.componentSize(1));
        Assertions.assertEquals(1, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(1, 2);
        // then
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(3, unionFind.componentSize(1));
        Assertions.assertEquals(3, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(0, 2);
        // then
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(3, unionFind.componentSize(1));
        Assertions.assertEquals(3, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(2, 1);
        // then
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(3, unionFind.componentSize(1));
        Assertions.assertEquals(3, unionFind.componentSize(2));
        Assertions.assertEquals(1, unionFind.componentSize(3));
        Assertions.assertEquals(1, unionFind.componentSize(4));

        // when
        unionFind.union(3, 4);
        // then
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(3, unionFind.componentSize(1));
        Assertions.assertEquals(3, unionFind.componentSize(2));
        Assertions.assertEquals(2, unionFind.componentSize(3));
        Assertions.assertEquals(2, unionFind.componentSize(4));

        // when
        unionFind.union(4, 3);
        // then
        Assertions.assertEquals(3, unionFind.componentSize(0));
        Assertions.assertEquals(3, unionFind.componentSize(1));
        Assertions.assertEquals(3, unionFind.componentSize(2));
        Assertions.assertEquals(2, unionFind.componentSize(3));
        Assertions.assertEquals(2, unionFind.componentSize(4));

        // when
        unionFind.union(1, 3);
        // then
        Assertions.assertEquals(5, unionFind.componentSize(0));
        Assertions.assertEquals(5, unionFind.componentSize(1));
        Assertions.assertEquals(5, unionFind.componentSize(2));
        Assertions.assertEquals(5, unionFind.componentSize(3));
        Assertions.assertEquals(5, unionFind.componentSize(4));

        // when
        unionFind.union(4, 0);
        // then
        Assertions.assertEquals(5, unionFind.componentSize(0));
        Assertions.assertEquals(5, unionFind.componentSize(1));
        Assertions.assertEquals(5, unionFind.componentSize(2));
        Assertions.assertEquals(5, unionFind.componentSize(3));
        Assertions.assertEquals(5, unionFind.componentSize(4));
    }

    void checkConnectivityRange3To1(UnionFind unionFind) {
        // when
        unionFind.union(3, 1);

        // then
        Assertions.assertTrue(unionFind.connected(0, 2));
        Assertions.assertTrue(unionFind.connected(2, 0));
        Assertions.assertTrue(unionFind.connected(1, 3));
        Assertions.assertTrue(unionFind.connected(3, 1));

        Assertions.assertFalse(unionFind.connected(0, 1));
        Assertions.assertFalse(unionFind.connected(1, 2));
        Assertions.assertFalse(unionFind.connected(2, 3));
        Assertions.assertFalse(unionFind.connected(1, 0));
        Assertions.assertFalse(unionFind.connected(2, 1));
        Assertions.assertFalse(unionFind.connected(3, 2));

        Assertions.assertFalse(unionFind.connected(1, 4));
        Assertions.assertFalse(unionFind.connected(2, 5));
        Assertions.assertFalse(unionFind.connected(3, 6));

        for (int i = 0; i < unionFind.size(); i++) {
            Assertions.assertTrue(unionFind.connected(i, i));
        }
    }

    void checkConnectivityRange2To5(UnionFind unionFind) {
        // when
        unionFind.union(2, 5);
        // then
        Assertions.assertTrue(unionFind.connected(0, 2));
        Assertions.assertTrue(unionFind.connected(2, 0));
        Assertions.assertTrue(unionFind.connected(1, 3));
        Assertions.assertTrue(unionFind.connected(3, 1));
        Assertions.assertTrue(unionFind.connected(0, 5));
        Assertions.assertTrue(unionFind.connected(5, 0));
        Assertions.assertTrue(unionFind.connected(5, 2));
        Assertions.assertTrue(unionFind.connected(2, 5));

        Assertions.assertFalse(unionFind.connected(0, 1));
        Assertions.assertFalse(unionFind.connected(1, 2));
        Assertions.assertFalse(unionFind.connected(2, 3));
        Assertions.assertFalse(unionFind.connected(1, 0));
        Assertions.assertFalse(unionFind.connected(2, 1));
        Assertions.assertFalse(unionFind.connected(3, 2));

        Assertions.assertFalse(unionFind.connected(4, 6));
        Assertions.assertFalse(unionFind.connected(4, 5));
        Assertions.assertFalse(unionFind.connected(1, 6));

        for (int i = 0; i < unionFind.size(); i++) {
            Assertions.assertTrue(unionFind.connected(i, i));
        }
    }

    @Test
    void testConnectivity() {
        // given
        final int numOfElements = 7;
        final var unionFind = new UnionFind(numOfElements);

        for (int i = 0; i < numOfElements; i++) {
            Assertions.assertTrue(unionFind.connected(i, i));
        }

        // when
        unionFind.union(0, 2);

        // then
        Assertions.assertTrue(unionFind.connected(0, 2));
        Assertions.assertTrue(unionFind.connected(2, 0));

        Assertions.assertFalse(unionFind.connected(0, 1));
        Assertions.assertFalse(unionFind.connected(3, 1));
        Assertions.assertFalse(unionFind.connected(6, 4));
        Assertions.assertFalse(unionFind.connected(5, 0));

        for (int i = 0; i < numOfElements; i++) {
            Assertions.assertTrue(unionFind.connected(i, i));
        }

        checkConnectivityRange3To1(unionFind);
        checkConnectivityRange2To5(unionFind);

        // when
        // Connect everything
        unionFind.union(1, 2);
        unionFind.union(3, 4);
        unionFind.union(4, 6);

        for (int i = 0; i < numOfElements; i++) {
            for (int j = 0; j < numOfElements; j++) {
                // then
                Assertions.assertTrue(unionFind.connected(i, j));
            }
        }
    }

    @Test
    void testSize() {
        // given
        final var unionFind = new UnionFind(5);
        // when / then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(0, 1);
        unionFind.find(3);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(1, 2);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(0, 2);
        unionFind.find(1);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(2, 1);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(3, 4);
        unionFind.find(0);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(4, 3);
        unionFind.find(3);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.union(1, 3);
        // then
        Assertions.assertEquals(5, unionFind.size());
        // when
        unionFind.find(2);
        unionFind.union(4, 0);
        // then
        Assertions.assertEquals(5, unionFind.size());
    }

    @ParameterizedTest(name = "Size: {0}")
    @ValueSource(ints = {-1, -3463, 0}) // given
    void testBadUnionFindCreation(int size) {
        // when / then
        Assertions.assertThrows(IllegalArgumentException.class, () -> new UnionFind(size));
    }
}
