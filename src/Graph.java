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
        vertices[fromIndex].firstEdge = new Edge(vertices[fromIndex].firstEdge, toIndex, weight);
        if (!isDirected) {
            vertices[toIndex].firstEdge = new Edge(vertices[toIndex].firstEdge, fromIndex, weight);
        }
        System.out.println(Constants.ADD_EDGE_FUNC);
    }

    public void removeVertex(V v) {
        int indexForRemove = findIndexOfVertex(v);
        if (indexForRemove == -1) {
            System.out.println(Constants.VERTEX_NOT_EXIST);
            return;
        }
        for (int i = 0; i < size; ++i) {
                vertices[i].firstEdge = removeEdgeUtility(vertices[i].firstEdge, indexForRemove);
        }
        for (int i = indexForRemove; i < size-1; ++i) {
            vertices[i] = vertices[i+1];
            Edge current = vertices[i].firstEdge;
            while (current != null) {
                if (current.goalIndex > indexForRemove) {
                    current.goalIndex--;
                }
                current = current.next;
            }
        }
        size--;
        vertices[size] = null;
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
            adjacentList.add(vertices[currentEdge.goalIndex].data);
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
        if (firstEdge.goalIndex == indexForRemove) {
            return firstEdge.next;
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
}
