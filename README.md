# Disjoint Set (Union-Find) – Java

This repository contains a Java interface for the **Disjoint Set (Union-Find)** data structure.

The project demonstrates core operations such as union, find, and tracking the number of disjoint sets.

---

## ✨ Features

- Create individual sets
- Find set representatives
- Union of two sets
- Count number of disjoint sets

---

## 📌 Interface

```java
package dsaa.lab11;

public interface DisjointSetDataStructure {
    void makeSet(int item);
    int findSet(int item);
    boolean union(int itemA, int itemB);
    int countSets();
}
```