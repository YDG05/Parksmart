package parksmart;

public class VehicleHashTable {
    private static class Node {
        final ActiveVehicle vehicle;
        Node next;
        Node(ActiveVehicle vehicle, Node next) { this.vehicle = vehicle; this.next = next; }
    }

    public record SearchResult(ActiveVehicle vehicle, int recordsInspected) {}

    private final Node[] buckets;
    private int size = 0;

    public VehicleHashTable(int bucketCount) {
        if (bucketCount <= 0) throw new IllegalArgumentException("Bucket count must be positive");
        buckets = new Node[bucketCount];
    }
    public VehicleHashTable() { this(101); }

    private int indexFor(String plate) {
        int h = 0;
        for (int i = 0; i < plate.length(); i++) h = 31 * h + plate.charAt(i);
        return Math.floorMod(h, buckets.length);
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    // average O(1)
    public void put(ActiveVehicle v) {
        if (v == null) throw new IllegalArgumentException("Vehicle cannot be null");
        int idx = indexFor(v.plate());
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.vehicle.plate().equals(v.plate()))
                throw new IllegalStateException("Plate already parked: " + v.plate());
        }
        buckets[idx] = new Node(v, buckets[idx]);
        size++;
    }

    // average O(1)
    public ActiveVehicle get(String rawPlate) {
        String key = PlateUtil.normalize(rawPlate);
        for (Node n = buckets[indexFor(key)]; n != null; n = n.next) {
            if (n.vehicle.plate().equals(key)) return n.vehicle;
        }
        return null;
    }

    public boolean containsKey(String rawPlate) { return get(rawPlate) != null; }

    // average O(1)
    public ActiveVehicle remove(String rawPlate) {
        String key = PlateUtil.normalize(rawPlate);
        int idx = indexFor(key);
        Node prev = null;
        for (Node n = buckets[idx]; n != null; prev = n, n = n.next) {
            if (n.vehicle.plate().equals(key)) {
                if (prev == null) buckets[idx] = n.next; else prev.next = n.next;
                size--;
                return n.vehicle;
            }
        }
        return null;
    }

    // O(N): ignores the hash and scans every record, counting how many it looked at
    public SearchResult linearSearch(String rawPlate) {
        String key = PlateUtil.normalize(rawPlate);
        int inspected = 0;
        for (Node head : buckets) {
            for (Node n = head; n != null; n = n.next) {
                inspected++;
                if (n.vehicle.plate().equals(key)) return new SearchResult(n.vehicle, inspected);
            }
        }
        return new SearchResult(null, inspected);
    }
}