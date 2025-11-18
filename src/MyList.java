public class MyList<E> {
    private Object[] elements;
    private int size;
    private int capacity;

    public MyList() {
        this.capacity = Constants.CAPACITY;
        this.size = Constants.ZERO;
        this.elements = new Object[capacity];
    }

    public void add(E element) {
        if (size >= capacity) {
            resize();
        }
        elements[size++] = element;
    }

    public int size() {
        return size;
    }

    private void resize() {
        capacity *= 2;
        Object[] newBiggerElements = new Object[capacity];
        System.arraycopy(elements, 0, newBiggerElements, 0, size);
        elements = newBiggerElements;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(Constants.WRONG_INDEX);
        }
        return (E) elements[index];
    }
}
