package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SpaceAllocatorTest {

    private ParkingSpace take(ParkingGrid g, VehicleCategory c, String plate) {
        ParkingSpace s = SpaceAllocator.allocate(g, c);
        g.assign(s.getRow(), s.getCol(), plate);
        return s;
    }

    @Test void standardVehicleGetsClosestStandardSpace() {
        ParkingGrid g = new ParkingGrid();
        assertEquals("A4", SpaceAllocator.allocate(g, VehicleCategory.STANDARD).getId());
    }

    @Test void accessibleVehiclesFillAccessibleSpacesClosestFirst() {
        ParkingGrid g = new ParkingGrid();
        assertEquals("A1", take(g, VehicleCategory.ACCESSIBLE, "X1").getId());
        assertEquals("A2", take(g, VehicleCategory.ACCESSIBLE, "X2").getId());
        assertEquals("B1", take(g, VehicleCategory.ACCESSIBLE, "X3").getId());
    }

    @Test void evVehicleGetsEvSpace() {
        ParkingGrid g = new ParkingGrid();
        assertEquals("E1", SpaceAllocator.allocate(g, VehicleCategory.EV).getId());
    }

    @Test void evFallsBackToStandardWhenEvSpacesAreFull() {
        ParkingGrid g = new ParkingGrid();
        for (int c = 0; c <= 3; c++) g.assign(4, c, "EV" + c);
        assertEquals("A4", SpaceAllocator.allocate(g, VehicleCategory.EV).getId());
    }

    @Test void standardVehicleNeverUsesDesignatedSpaces() {
        ParkingGrid g = new ParkingGrid();
        for (int r = 0; r < ParkingGrid.ROWS; r++)
            for (int c = 0; c < ParkingGrid.COLS; c++)
                if (g.getSpace(r, c).getType() == SpaceType.STANDARD) g.assign(r, c, "S" + r + c);
        assertEquals(40, g.getOccupiedCount());
        assertNull(SpaceAllocator.allocate(g, VehicleCategory.STANDARD));
    }
}