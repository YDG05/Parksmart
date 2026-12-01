package parksmart;

public class Eligibility {
    public static boolean canUse(VehicleCategory vehicle, SpaceType space) {
        return switch (space) {
            case STANDARD   -> true;
            case ACCESSIBLE -> vehicle == VehicleCategory.ACCESSIBLE;
            case EV         -> vehicle == VehicleCategory.EV;
            case VIP        -> vehicle == VehicleCategory.VIP;
        };
    }
}