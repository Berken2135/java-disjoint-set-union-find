// DisjointSetForest.java
package dsaa.lab11;

import java.util.HashSet;
import java.util.Set;

public class DisjointSetForest implements DisjointSetDataStructure {
    class Element {
        int parent;
        int rank;
    }

    Element[] arr;

    public DisjointSetForest(int size) {
        arr = new Element[size];
        for (int i = 0; i < size; i++) {
            arr[i] = new Element();
            arr[i].parent = i;
            arr[i].rank = 0;
        }
    }

    @Override
    public void makeSet(int item) {
        arr[item].parent = item;
        arr[item].rank = 0;
    }

    @Override
    public int findSet(int item) {
        if (arr[item].parent != item) {
            arr[item].parent = findSet(arr[item].parent);
        }
        return arr[item].parent;
    }

    @Override
    public boolean union(int itemA, int itemB) {
        int rootA = findSet(itemA);
        int rootB = findSet(itemB);
        if (rootA == rootB) {
            return false;
        }
        if (arr[rootA].rank < arr[rootB].rank) {
            arr[rootA].parent = rootB;
        } else if (arr[rootA].rank > arr[rootB].rank) {
            arr[rootB].parent = rootA;
        } else {
            arr[rootB].parent = rootA;
            arr[rootA].rank++;
        }
        return true;
    }

    @Override
    public String toString() {
        // Print parent array in the form "(p0, p1, ..., pN-1)"
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i].parent);
            if (i < arr.length - 1) {
                sb.append(", ");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    @Override
    public int countSets() {
        // Count distinct roots from 0..N-1
        Set<Integer> roots = new HashSet<>();
        for (int i = 0; i < arr.length; i++) {
            roots.add(findSet(i));
        }
        return roots.size();
    }
}
