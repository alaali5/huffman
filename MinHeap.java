package algoproject2;

public class MinHeap {

    private Node[] heap;
    private int size;

    public MinHeap(int capacity) {
        heap = new Node[capacity];
        size = 0;
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Insert a node into the heap
    public void insert(Node node) {
        heap[size] = node;
        heapifyUp(size);
        size++;
    }

    // Remove and return the node with minimum frequency
    public Node removeMin() {
        if (size == 0)
            return null;

        Node min = heap[0];
        heap[0] = heap[size - 1];
        size--;
        heapifyDown(0);
        return min;
    }

    // Restore heap property upward
    private void heapifyUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (heap[index].getFrequency() >= heap[parent].getFrequency())
                break;

            swap(index, parent);
            index = parent;
        }
    }

    // Restore heap property downward
    private void heapifyDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size &&
                    heap[left].getFrequency() < heap[smallest].getFrequency()) {
                smallest = left;
            }

            if (right < size &&
                    heap[right].getFrequency() < heap[smallest].getFrequency()) {
                smallest = right;
            }

            if (smallest == index)
                break;

            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int i, int j) {
        Node temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}