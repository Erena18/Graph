public class Graph<V> {

    static class Vertex<V> {
        V data;
        boolean visited;
        Edge firstEdge;

        Vertex(V data) {
            this.data = data;
            this.visited = false;
            this.firstEdge = null;
        }
    }

    static class Edge {
        Edge next;
        int goalIndex;
        int weight;

        Edge(Edge next, int goalIndex, int weight) {
            this.next = next;
            this.goalIndex = goalIndex;
            this.weight = weight;
        }
    }

    private Vertex<V>[] vertices;
    private int size;
    private int capacity;
    private boolean isDirected;
    private int[] stateForCycle;
    @SuppressWarnings("unchecked")
    Graph(boolean isDirected) {
        this.size = Constants.ZERO;
        this.capacity = Constants.CAPACITY;
        this.isDirected = isDirected;
        this.vertices = (Vertex<V>[]) new Vertex[this.capacity];
    }

    public void addVertex(V v) {
        if (findIndexOfVertex(v) != -1) {
            System.out.println(Constants.VERTEX_EXISTS);
            return;
        }
        if (size >= capacity) {
            resize();
        }
        vertices[size++] = new Vertex<>(v);
        System.out.println(Constants.ADD_VERTEX_FUNC);
    }

    public void addEdge(V from, V to, int weight) {
        int fromIndex = findIndexOfVertex(from);
        int toIndex = findIndexOfVertex(to);
        if (fromIndex == -1 || toIndex == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        if (!edgeExists(fromIndex, toIndex)) {
            vertices[fromIndex].firstEdge = new Edge(vertices[fromIndex].firstEdge, toIndex, weight);
            if (!isDirected) {
                vertices[toIndex].firstEdge = new Edge(vertices[toIndex].firstEdge, fromIndex, weight);
            }
            System.out.println(Constants.ADD_EDGE_FUNC);
        } else {
            System.out.println(Constants.EDGE_EXISTS);
        }
    }

    public void removeVertex(V v) {
        int indexForRemove = findIndexOfVertex(v);
        if (indexForRemove == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        for (int i = 0; i < size; ++i) {
            if (vertices[i] != null) {
                vertices[i].firstEdge = removeEdgeUtility(vertices[i].firstEdge, indexForRemove);
            }
        }
        for (int i = indexForRemove; i < size-1; ++i) {
            vertices[i] = vertices[i + 1];
        }
        size--;
        vertices[size] = null;
        for (int i = 0; i < size; ++i) {
            if (vertices[i] == null) {
                continue;
            }
            Edge current = vertices[i].firstEdge;
            while (current != null) {
                if (current.goalIndex > indexForRemove) {
                    current.goalIndex--;
                }
                current = current.next;
            }
        }
        System.out.println(Constants.REMOVE_VERTEX_FUNC);
    }

    void removeEdge(V from, V to) {
        int fromIndex = findIndexOfVertex(from);
        int toIndex = findIndexOfVertex(to);
        if (fromIndex == -1 || toIndex == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        vertices[fromIndex].firstEdge = removeEdgeUtility(vertices[fromIndex].firstEdge, toIndex);
        if (!isDirected) {
            vertices[toIndex].firstEdge = removeEdgeUtility(vertices[toIndex].firstEdge, fromIndex);
        }
        System.out.println(Constants.REMOVE_EDGE_FUNC);
    }

    public MyList<V> getAdjacent(V v)  {
        int index = findIndexOfVertex(v);
        MyList<V> adjacentList = new MyList<>();
        if (index == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return adjacentList;
        }
        Edge currentEdge = vertices[index].firstEdge;
        while (currentEdge != null) {
            int currentGoalIndex = currentEdge.goalIndex;
            if (currentGoalIndex >= 0 && currentGoalIndex < size && vertices[currentGoalIndex] != null) {
                adjacentList.add(vertices[currentGoalIndex].data);
            }
            currentEdge = currentEdge.next;
        }
        return adjacentList;
    }

    public void printWholeListAdjacent() {
        if (size == 0) {
            System.out.println(Constants.GRAPH_IS_EMPTY);
            return;
        }
        for (int i = 0; i < size; ++i) {
            System.out.print(vertices[i].data + ": ");
            Edge current = vertices[i].firstEdge;
            boolean first = true;
            while (current != null) {
                if (first == false) {
                    System.out.print(", ");
                }
                System.out.print(vertices[current.goalIndex].data);
                first = false;
                current = current.next;
            }
            System.out.println();
        }
    }

    public void dfs(V start) {
        int index = findIndexOfVertex(start);
        if (index == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        clearVisit();
        dfsUtility(index);
        System.out.println();
    }

    public void bfs(V start) {
        int index = findIndexOfVertex(start);
        if (index == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        clearVisit();
        MyList<Integer> queue = new MyList<>();
        queue.add(index);
        vertices[index].visited = true;
        int startIndex = 0;
        while (startIndex < queue.size()) {
            int currentIndex = queue.get(startIndex++);
            System.out.print(vertices[currentIndex].data + " ");
            Edge e = vertices[currentIndex].firstEdge;
            while (e != null) {
                if (vertices[e.goalIndex].visited == false) {
                    vertices[e.goalIndex].visited = true;
                    queue.add(e.goalIndex);
                }
                e = e.next;
            }
        }
        System.out.println();
    }

    public boolean CycleDirected() {
        stateForCycle = new int[size];
        for (int i = 0; i < size; ++i) {
            if (stateForCycle[i] == 0) {
                if (searchDirectedCycle(i)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean CycleUndirected() {
        clearVisit();
        for (int i = 0; i < size; ++i) {
            if (vertices[i].visited == false) {
                if (searchUndirectedCycle(i, -1)) {
                    return true;
                }
            }
        }
        return false;
    }

    //Утилиты
    private int findIndexOfVertex(V v) {
        for (int i = 0; i < size; ++i) {
            if (vertices[i].data.equals(v)) {
                return i;
            }
        }
        return -1;
    }

    private void resize() {
        capacity *= 2;
        Vertex<V>[] newBiggerArray = new Vertex[capacity];
        System.arraycopy(vertices, 0, newBiggerArray, 0, size);
        vertices = newBiggerArray;
    }

    private Edge removeEdgeUtility(Edge firstEdge, int indexForRemove) {
        if (firstEdge == null) {
            return null;
        }
        while (firstEdge != null && firstEdge.goalIndex == indexForRemove) {
            firstEdge = firstEdge.next;
        }
        if (firstEdge == null) {
            return null;
        }
        Edge current =  firstEdge;
        while (current.next != null) {
            if (current.next.goalIndex == indexForRemove) {
                current.next = current.next.next;
                break;
            }
            current = current.next;
        }
        return firstEdge;
    }

    private void clearVisit() {
        for (int i = 0; i < size; ++i) {
            vertices[i].visited = false;
        }
    }

    private void dfsUtility(int index) {
        Vertex<V> v = vertices[index];
        v.visited = true;
        System.out.print(v.data + " ");
        Edge e = v.firstEdge;
        while (e != null) {
            if (vertices[e.goalIndex].visited == false) {
                dfsUtility(e.goalIndex);
            }
            e = e.next;
        }
    }

    private boolean searchDirectedCycle(int index) {
        stateForCycle[index] = 1;
        Edge e = vertices[index].firstEdge;
        while (e != null) {
            int nextIndex = e.goalIndex;
            if (stateForCycle[nextIndex] == 1) {
                return true;
            }
            if (stateForCycle[nextIndex] == 0 && searchDirectedCycle(nextIndex)) {
                return true;
            }
            e = e.next;
        }
        stateForCycle[index] = 2;
        return false;
    }

    private  boolean searchUndirectedCycle(int index, int parent) {
        vertices[index].visited = true;
        Edge e = vertices[index].firstEdge;
        while (e != null) {
            int nextIndex = e.goalIndex;
            if (nextIndex < 0 || nextIndex >= size || vertices[nextIndex] == null) {
                e = e.next;
                continue;
            }
            if (vertices[nextIndex].visited == false) {
                if (searchUndirectedCycle(nextIndex, index)) {
                    return true;
                }
            } else if (nextIndex != parent) {
                return true;
            }
            e = e.next;
        }
        return false;
    }

    public boolean isDirected() {
        return isDirected;
    }

    private boolean edgeExists(int fromIndex, int toIndex) {
        Edge e = vertices[fromIndex].firstEdge;
        while (e != null) {
            if (e.goalIndex == toIndex) return true;
            e = e.next;
        }
        return false;
    }
}