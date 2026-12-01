package parksmart;

public record ActiveVehicle(String plate, VehicleCategory category, int row, int col, long entryTimeMillis) {
    public ActiveVehicle {
        plate = PlateUtil.normalize(plate);
    }
}