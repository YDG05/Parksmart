package parksmart;

public class ParkingLot {
    private final ParkingGrid grid = new ParkingGrid();
    private final VehicleQueue queue;
    private final VehicleHashTable table = new VehicleHashTable();
    private final int hourlyRate;

    public ParkingLot(int queueCapacity, int hourlyRate) {
        this.queue = new VehicleQueue(queueCapacity);
        this.hourlyRate = hourlyRate;
    }

    public ParkingGrid getGrid() { return grid; }
    public VehicleQueue getQueue() { return queue; }
    public VehicleHashTable getTable() { return table; }

    public String enter(String rawPlate, VehicleCategory category, long nowMillis) {
        String plate = PlateUtil.normalize(rawPlate);
        if (table.containsKey(plate) || queue.positionOf(plate) != -1)
            throw new IllegalStateException("Plate already active: " + plate);

        ParkingSpace space = SpaceAllocator.allocate(grid, category);
        if (space == null) {
            queue.enqueue(new WaitingVehicle(plate, category, nowMillis)); // throws if queue full
            return plate + " WAITING at position " + queue.positionOf(plate);
        }
        park(plate, category, space, nowMillis);
        return plate + " PARKED at " + space.getId();
    }

    private void park(String plate, VehicleCategory category, ParkingSpace space, long nowMillis) {
        grid.assign(space.getRow(), space.getCol(), plate);
        table.put(new ActiveVehicle(plate, category, space.getRow(), space.getCol(), nowMillis));
    }

    public Receipt checkout(String rawPlate, long nowMillis) {
        String plate = PlateUtil.normalize(rawPlate);
        ActiveVehicle v = table.get(plate);
        if (v == null) throw new IllegalArgumentException("Vehicle not parked: " + plate);

        ParkingSpace space = grid.getSpace(v.row(), v.col());
        String spaceId = space.getId();
        SpaceType type = space.getType();
        long fee = FeeCalculator.fee(v.entryTimeMillis(), nowMillis, hourlyRate);

        grid.release(v.row(), v.col());
        table.remove(plate);

        // admit the first eligible waiting vehicle; its billing starts now (waiting time excluded)
        WaitingVehicle next = queue.removeFirstEligible(type);
        String admitted = null;
        if (next != null) {
            park(next.getPlate(), next.getCategory(), space, nowMillis);
            admitted = next.getPlate();
        }
        return new Receipt(plate, spaceId, v.entryTimeMillis(), nowMillis, fee, admitted);
    }
}