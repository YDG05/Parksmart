package parksmart;

public class PlateUtil {
    public static String normalize(String plate) {
        if (plate == null || plate.isBlank()) throw new IllegalArgumentException("Plate cannot be empty");
        return plate.trim().toUpperCase();
    }
}