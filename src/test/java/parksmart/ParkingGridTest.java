package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParkingGridTest {

    @Test void newGridIsEmpty() {
        ParkingGrid g = new ParkingGrid();
        assertEquals(0, g.getOccupiedCount());
        assertEquals(50, g.getAvailableCount());
    }

    @Test void assignThenReleaseUpdatesCounter() {
        ParkingGrid g = new ParkingGrid();
        g.assign(2, 3, "AA1111");
        assertEquals(1, g.getOccupiedCount());
        assertEquals("AA1111", g.getSpace(2, 3).getPlate());
        assertEquals("AA1111", g.release(2, 3));
        assertEquals(0, g.getOccupiedCount());
    }

    @Test void cannotAssignOccupiedSpace() {
        ParkingGrid g = new ParkingGrid();
        g.assign(0, 0, "AA1111");
        assertThrows(IllegalStateException.class, () -> g.assign(0, 0, "BB2222"));
        assertEquals(1, g.getOccupiedCount()); // counter not damaged
    }

    @Test void cannotReleaseEmptySpace() {
        ParkingGrid g = new ParkingGrid();
        assertThrows(IllegalStateException.class, () -> g.release(1, 1));
        assertEquals(0, g.getOccupiedCount());
    }

    @Test void outOfBoundsIsRejected() {
        ParkingGrid g = new ParkingGrid();
        assertThrows(IndexOutOfBoundsException.class, () -> g.getSpace(5, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> g.getSpace(0, 10));
        assertThrows(IndexOutOfBoundsException.class, () -> g.getSpace(-1, 0));
    }

    @Test void counterMatchesFullScan() {
        ParkingGrid g = new ParkingGrid();
        g.assign(0, 0, "A"); g.assign(4, 9, "B"); g.assign(2, 5, "C");
        g.release(4, 9);
        assertEquals(g.countOccupiedByScan(), g.getOccupiedCount());
    }
    @Test void layoutHasCorrectNumberOfEachType() {
        ParkingGrid g = new ParkingGrid();
        int accessible = 0, vip = 0, ev = 0, standard = 0;
        for (int r = 0; r < ParkingGrid.ROWS; r++) {
            for (int c = 0; c < ParkingGrid.COLS; c++) {
                switch (g.getSpace(r, c).getType()) {
                    case ACCESSIBLE -> accessible++;
                    case VIP -> vip++;
                    case EV -> ev++;
                    case STANDARD -> standard++;
                }
            }
        }
        assertEquals(3, accessible);
        assertEquals(3, vip);
        assertEquals(4, ev);
        assertEquals(40, standard);
    }

    @Test void specificSpacesHaveExpectedTypes() {
        ParkingGrid g = new ParkingGrid();
        assertEquals(SpaceType.ACCESSIBLE, g.getSpace(0, 0).getType());
        assertEquals(SpaceType.VIP, g.getSpace(1, 1).getType());
        assertEquals(SpaceType.EV, g.getSpace(4, 3).getType());
        assertEquals(SpaceType.STANDARD, g.getSpace(4, 4).getType());
    }
}
