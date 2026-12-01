package parksmart;

public class ParkingMinHeap {
    public record Entry(int score, int row, int col) {}

    private final Entry[] data;
    private int size = 0;

    public ParkingMinHeap(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        data = new Entry[capacity];
    }

    // order: lower score first, then lower row, then lower column (tie-break rule)
    private boolean less(Entry a, Entry b) {
        if (a.score() != b.score()) return a.score() < b.score();
        if (a.row() != b.row()) return a.row() < b.row();
        return a.col() < b.col();
    }

    private void swap(int i, int j) { Entry t = data[i]; data[i] = data[j]; data[j] = t; }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public boolean isFull() { return size == data.length; }

    public Entry peekMin() {                       // O(1)
        if (isEmpty()) throw new IllegalStateException("Heap is empty");
        return data[0];
    }

    public void insert(Entry e) {                  // O(log N)
        if (e == null) throw new IllegalArgumentException("Entry cannot be null");
        if (isFull()) throw new IllegalStateException("Heap is full");
        data[size] = e;
        siftUp(size);
        size++;
    }

    public Entry extractMin() {                    // O(log N)
        if (isEmpty()) throw new IllegalStateException("Heap is empty");
        Entry min = data[0];
        size--;
        data[0] = data[size];
        data[size] = null;
        if (size > 0) siftDown(0);
        return min;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (less(data[i], data[parent])) { swap(i, parent); i = parent; }
            else break;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1, right = 2 * i + 2, smallest = i;
            if (left < size && less(data[left], data[smallest])) smallest = left;
            if (right < size && less(data[right], data[smallest])) smallest = right;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }
}