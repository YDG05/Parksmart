package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParkingMinHeapTest {

    @Test void emptyHeapThrows() {
        ParkingMinHeap h = new ParkingMinHeap(5);
        assertTrue(h.isEmpty());
        assertThrows(IllegalStateException.class, h::extractMin);
        assertThrows(IllegalStateException.class, h::peekMin);
    }

    @Test void extractsInSortedOrder() {
        ParkingMinHeap h = new ParkingMinHeap(5);
        int[] scores = {5, 1, 4, 2, 3};
        for (int s : scores) h.insert(new ParkingMinHeap.Entry(s, 0, s));
        for (int expected = 1; expected <= 5; expected++) {
            assertEquals(expected, h.extractMin().score());
        }
        assertTrue(h.isEmpty());
    }

    @Test void tieBreakIsLowerRowThenLowerColumn() {
        ParkingMinHeap h = new ParkingMinHeap(5);
        h.insert(new ParkingMinHeap.Entry(2, 2, 0));
        h.insert(new ParkingMinHeap.Entry(2, 0, 2));
        h.insert(new ParkingMinHeap.Entry(2, 1, 1));
        assertEquals(0, h.extractMin().row());
        assertEquals(1, h.extractMin().row());
        assertEquals(2, h.extractMin().row());
    }

    @Test void peekDoesNotRemove() {
        ParkingMinHeap h = new ParkingMinHeap(3);
        h.insert(new ParkingMinHeap.Entry(7, 0, 7));
        h.insert(new ParkingMinHeap.Entry(3, 0, 3));
        assertEquals(3, h.peekMin().score());
        assertEquals(2, h.size());
    }

    @Test void insertIntoFullHeapThrows() {
        ParkingMinHeap h = new ParkingMinHeap(2);
        h.insert(new ParkingMinHeap.Entry(1, 0, 1));
        h.insert(new ParkingMinHeap.Entry(2, 0, 2));
        assertTrue(h.isFull());
        assertThrows(IllegalStateException.class, () -> h.insert(new ParkingMinHeap.Entry(3, 0, 3)));
        assertEquals(2, h.size());
    }

    @Test void singleElement() {
        ParkingMinHeap h = new ParkingMinHeap(1);
        h.insert(new ParkingMinHeap.Entry(4, 1, 3));
        assertEquals(4, h.extractMin().score());
        assertTrue(h.isEmpty());
    }

    @Test void fiftyReverseInsertsComeOutSorted() {
        ParkingMinHeap h = new ParkingMinHeap(50);
        for (int i = 49; i >= 0; i--) h.insert(new ParkingMinHeap.Entry(i, 0, i));
        for (int i = 0; i < 50; i++) assertEquals(i, h.extractMin().score());
    }
}