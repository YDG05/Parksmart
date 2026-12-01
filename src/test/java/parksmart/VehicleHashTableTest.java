package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleHashTableTest {
    private ActiveVehicle veh(String p) { return new ActiveVehicle(p, VehicleCategory.STANDARD, 0, 0, 0L); }

    @Test void emptyTable() {
        VehicleHashTable t = new VehicleHashTable();
        assertEquals(0, t.size());
        assertNull(t.get("AA1"));
        assertNull(t.remove("AA1"));
    }

    @Test void putAndGet() {
        VehicleHashTable t = new VehicleHashTable();
        t.put(veh("AA1111"));
        assertEquals("AA1111", t.get("AA1111").plate());
        assertEquals(1, t.size());
    }

    @Test void plateIsNormalized() {
        VehicleHashTable t = new VehicleHashTable();
        t.put(veh("aa1234"));
        assertNotNull(t.get("  AA1234 "));
    }

    @Test void duplicateKeyIsRejected() {
        VehicleHashTable t = new VehicleHashTable();
        t.put(veh("AA1"));
        assertThrows(IllegalStateException.class, () -> t.put(veh("aa1")));
        assertEquals(1, t.size());
    }

    @Test void removeWorksAndMissingReturnsNull() {
        VehicleHashTable t = new VehicleHashTable();
        t.put(veh("AA1"));
        assertNotNull(t.remove("AA1"));
        assertNull(t.get("AA1"));
        assertEquals(0, t.size());
        assertNull(t.remove("AA1"));
    }

    @Test void collisionsAreHandled() {
        VehicleHashTable t = new VehicleHashTable(1); // one bucket: everything collides
        t.put(veh("A")); t.put(veh("B")); t.put(veh("C"));
        assertEquals(3, t.size());
        assertNotNull(t.get("A")); assertNotNull(t.get("B")); assertNotNull(t.get("C"));
        assertNotNull(t.remove("B"));                  // middle of the chain
        assertNull(t.get("B"));
        assertNotNull(t.get("A")); assertNotNull(t.get("C"));
        assertNotNull(t.remove("C"));                  // head of the chain
        assertNotNull(t.remove("A"));                  // last one
        assertEquals(0, t.size());
    }

    @Test void linearSearchCountsInspectedRecords() {
        VehicleHashTable t = new VehicleHashTable();
        for (int i = 0; i < 5; i++) t.put(veh("P" + i));
        VehicleHashTable.SearchResult miss = t.linearSearch("ZZ");
        assertNull(miss.vehicle());
        assertEquals(5, miss.recordsInspected());      // a miss inspects every record
        VehicleHashTable.SearchResult hit = t.linearSearch("P3");
        assertEquals("P3", hit.vehicle().plate());
        assertTrue(hit.recordsInspected() >= 1 && hit.recordsInspected() <= 5);
    }

    @Test void linearSearchAndHashLookupAgree() {
        VehicleHashTable t = new VehicleHashTable();
        for (int i = 0; i < 10; i++) t.put(veh("Q" + i));
        for (int i = 0; i < 10; i++) {
            assertEquals(t.get("Q" + i), t.linearSearch("Q" + i).vehicle());
        }
    }

    @Test void blankOrNullPlateIsRejected() {
        VehicleHashTable t = new VehicleHashTable();
        assertThrows(IllegalArgumentException.class, () -> t.get("   "));
        assertThrows(IllegalArgumentException.class, () -> t.get(null));
    }

    @Test void nullVehicleIsRejected() {
        VehicleHashTable t = new VehicleHashTable();
        assertThrows(IllegalArgumentException.class, () -> t.put(null));
    }
}