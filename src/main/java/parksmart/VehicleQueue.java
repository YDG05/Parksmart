package parksmart;

public class VehicleQueue {
    private final WaitingVehicle[] items;
    private int front = 0;  // slot of the first vehicle in line
    private int size = 0;   // how many vehicles are waiting

    public VehicleQueue(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        items = new WaitingVehicle[capacity];
    }

    // Converts "n-th vehicle from the front" into a real array slot (the wrap-around).
    private int slot(int offset) {
        return (front + offset) % items.length;
    }

    public boolean isEmpty() { return size == 0; }
    public boolean isFull()  { return size == items.length; }
    public int size()        { return size; }

    // O(1)
    public void enqueue(WaitingVehicle v) {
        if (v == null) throw new IllegalArgumentException("Vehicle cannot be null");
        if (isFull()) throw new IllegalStateException("Waiting queue is full");
        items[slot(size)] = v;
        size++;
    }

    // O(1)
    public WaitingVehicle dequeue() {
        if (isEmpty()) throw new IllegalStateException("Waiting queue is empty");
        WaitingVehicle v = items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return v;
    }

    // O(1)
    public WaitingVehicle peek() {
        if (isEmpty()) throw new IllegalStateException("Waiting queue is empty");
        return items[front];
    }

    // Admit the first vehicle (in arrival order) that may use this type of space.
    // Skipped vehicles keep their relative order. Returns null if nobody is eligible. O(Q)
    public WaitingVehicle removeFirstEligible(SpaceType space) {
        for (int i = 0; i < size; i++) {
            WaitingVehicle v = items[slot(i)];
            if (Eligibility.canUse(v.getCategory(), space)) {
                // close the gap: move every later vehicle one place forward
                for (int j = i; j < size - 1; j++) {
                    items[slot(j)] = items[slot(j + 1)];
                }
                items[slot(size - 1)] = null;
                size--;
                return v;
            }
        }
        return null;
    }

    // Queue position of a plate, starting at 1. Returns -1 if not waiting. O(Q)
    public int positionOf(String plate) {
        for (int i = 0; i < size; i++) {
            if (items[slot(i)].getPlate().equals(plate)) return i + 1;
        }
        return -1;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(items[slot(i)]);
        }
        return sb.append("]").toString();
    }
}