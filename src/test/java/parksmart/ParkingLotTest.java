package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParkingLotTest {

    private ParkingLot fullStandardLot(int queueCapacity) {
        ParkingLot lot = new ParkingLot(queueCapacity, 100);
        for (int i = 0; i < 40; i++) lot.enter("S" + i, VehicleCategory.STANDARD, 0);
        return lot;
    }

    @Test void enterParksVehicleAndUpdatesAllStructures() {
        ParkingLot lot = new ParkingLot(5, 100);
        assertEquals("AB123 PARKED at A4", lot.enter(" ab123 ", VehicleCategory.STANDARD, 0));
        assertNotNull(lot.getTable().get("AB123"));
        assertEquals(1, lot.getGrid().getOccupiedCount());
    }

    @Test void duplicatePlateIsRejectedWhetherParkedOrWaiting() {
        ParkingLot lot = fullStandardLot(5);
        assertThrows(IllegalStateException.class, () -> lot.enter("s0", VehicleCategory.STANDARD, 0));
        lot.enter("W1", VehicleCategory.STANDARD, 0);
        assertThrows(IllegalStateException.class, () -> lot.enter("W1", VehicleCategory.STANDARD, 0));
    }

    @Test void fullLotQueuesVehicleAndCheckoutAdmitsIt() {
        ParkingLot lot = fullStandardLot(5);
        assertEquals("W1 WAITING at position 1", lot.enter("W1", VehicleCategory.STANDARD, 0));
        assertEquals(1, lot.getQueue().size());

        Receipt rc = lot.checkout("S0", 1000);
        assertEquals("W1", rc.admittedFromQueue());
        assertNotNull(lot.getTable().get("W1"));
        assertNull(lot.getTable().get("S0"));
        assertTrue(lot.getQueue().isEmpty());
        assertEquals(40, lot.getGrid().getOccupiedCount());
    }

    @Test void receiptShowsCorrectFeeAndSpace() {
        ParkingLot lot = new ParkingLot(5, 100);
        lot.enter("AA1", VehicleCategory.STANDARD, 0);
        Receipt rc = lot.checkout("AA1", 125 * 60_000L);
        assertEquals(300, rc.fee());
        assertEquals("A4", rc.spaceId());
        assertNull(rc.admittedFromQueue());
        assertEquals(0, lot.getGrid().getOccupiedCount());
    }

    @Test void checkoutOfUnknownVehicleThrows() {
        ParkingLot lot = new ParkingLot(5, 100);
        assertThrows(IllegalArgumentException.class, () -> lot.checkout("NOPE", 0));
    }

    @Test void fullQueueRejectsNewVehicleWithoutLosingExistingOnes() {
        ParkingLot lot = fullStandardLot(1);
        lot.enter("W1", VehicleCategory.STANDARD, 0);
        assertThrows(IllegalStateException.class, () -> lot.enter("W2", VehicleCategory.STANDARD, 0));
        assertEquals(1, lot.getQueue().size());
        assertEquals(1, lot.getQueue().positionOf("W1"));
    }
}