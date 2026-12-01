package parksmart;

public class WaitingVehicle {
    private final String plate;
    private final VehicleCategory category;
    private final long arrivalTimeMillis;

    public WaitingVehicle(String plate, VehicleCategory category, long arrivalTimeMillis) {
        this.plate = plate;
        this.category = category;
        this.arrivalTimeMillis = arrivalTimeMillis;
    }

    public String getPlate() { return plate; }
    public VehicleCategory getCategory() { return category; }
    public long getArrivalTimeMillis() { return arrivalTimeMillis; }

    @Override public String toString() { return plate + "(" + category + ")"; }
}