package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleQueueTest {

    private WaitingVehicle v(String plate, VehicleCategory c) {
        return new WaitingVehicle(plate, c, 0);
    }

    @Test void newQueueIsEmpty() {
        VehicleQueue q = new VehicleQueue(3);
        assertTrue(q.isEmpty());
        assertFalse(q.isFull());
        assertEquals(0, q.size());
    }

    @Test void dequeueFollowsFifoOrder() {
        VehicleQueue q = new VehicleQueue(3);
        q.enqueue(v("A", VehicleCategory.STANDARD));
        q.enqueue(v("B", VehicleCategory.STANDARD));
        assertEquals("A", q.dequeue().getPlate());
        assertEquals("B", q.dequeue().getPlate());
    }

    @Test void dequeueFromEmptyThrows() {
        VehicleQueue q = new VehicleQueue(3);
        assertThrows(IllegalStateException.class, q::dequeue);
        assertThrows(IllegalStateException.class, q::peek);
    }

    @Test void enqueueIntoFullQueueThrowsAndKeepsExistingVehicles() {
        VehicleQueue q = new VehicleQueue(2);
        q.enqueue(v("A", VehicleCategory.STANDARD));
        q.enqueue(v("B", VehicleCategory.STANDARD));
        assertTrue(q.isFull());
        assertThrows(IllegalStateException.class, () -> q.enqueue(v("C", VehicleCategory.STANDARD)));
        assertEquals(2, q.size());
        assertEquals("A", q.dequeue().getPlate()); // A was not overwritten
    }

    @Test void wrapAroundKeepsCorrectOrder() {
        VehicleQueue q = new VehicleQueue(3);
        q.enqueue(v("A", VehicleCategory.STANDARD));
        q.enqueue(v("B", VehicleCategory.STANDARD));
        q.enqueue(v("C", VehicleCategory.STANDARD));
        q.dequeue();                                    // A leaves, front moves to slot 1
        q.enqueue(v("D", VehicleCategory.STANDARD));    // D goes into slot 0 (wrapped)
        assertEquals("B", q.dequeue().getPlate());
        assertEquals("C", q.dequeue().getPlate());
        assertEquals("D", q.dequeue().getPlate());
    }

    @Test void nullVehicleIsRejected() {
        VehicleQueue q = new VehicleQueue(2);
        assertThrows(IllegalArgumentException.class, () -> q.enqueue(null));
    }

    @Test void fairSkippingAdmitsFirstEligibleAndKeepsOrderOfOthers() {
        VehicleQueue q = new VehicleQueue(5);
        q.enqueue(v("STD1", VehicleCategory.STANDARD));
        q.enqueue(v("EV1", VehicleCategory.EV));
        q.enqueue(v("ACC1", VehicleCategory.ACCESSIBLE));
        q.enqueue(v("STD2", VehicleCategory.STANDARD));

        // an ACCESSIBLE space is released: STD1 and EV1 are skipped, ACC1 is admitted
        WaitingVehicle admitted = q.removeFirstEligible(SpaceType.ACCESSIBLE);
        assertEquals("ACC1", admitted.getPlate());
        assertEquals("[STD1(STANDARD), EV1(EV), STD2(STANDARD)]", q.toString());
    }

    @Test void noEligibleVehicleReturnsNullAndQueueIsUnchanged() {
        VehicleQueue q = new VehicleQueue(3);
        q.enqueue(v("STD1", VehicleCategory.STANDARD));
        q.enqueue(v("STD2", VehicleCategory.STANDARD));
        assertNull(q.removeFirstEligible(SpaceType.VIP));
        assertEquals(2, q.size());
        assertEquals("[STD1(STANDARD), STD2(STANDARD)]", q.toString());
    }

    @Test void removeFirstEligibleOnEmptyQueueReturnsNull() {
        VehicleQueue q = new VehicleQueue(3);
        assertNull(q.removeFirstEligible(SpaceType.STANDARD));
    }

    @Test void removingFromMiddleWorksAcrossWrapAround() {
        VehicleQueue q = new VehicleQueue(3);
        q.enqueue(v("X", VehicleCategory.STANDARD));
        q.enqueue(v("B", VehicleCategory.STANDARD));
        q.enqueue(v("C", VehicleCategory.EV));
        q.dequeue();                                  // X leaves
        q.enqueue(v("D", VehicleCategory.EV));        // D wraps into slot 0

        assertEquals("C", q.removeFirstEligible(SpaceType.EV).getPlate()); // B skipped
        assertEquals("[B(STANDARD), D(EV)]", q.toString());
        assertEquals("B", q.dequeue().getPlate());
        assertEquals("D", q.dequeue().getPlate());
    }

    @Test void positionOfStartsAtOneAndReturnsMinusOneWhenMissing() {
        VehicleQueue q = new VehicleQueue(3);
        q.enqueue(v("A", VehicleCategory.STANDARD));
        q.enqueue(v("B", VehicleCategory.STANDARD));
        assertEquals(1, q.positionOf("A"));
        assertEquals(2, q.positionOf("B"));
        assertEquals(-1, q.positionOf("Z"));
    }

    @Test void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new VehicleQueue(0));
    }
}