// Demo.java
package parksmart;

public class Demo {
    public static void main(String[] args) {
        long min = 60_000L;
        ParkingLot lot = new ParkingLot(5, 100);

        System.out.println("=== 1. ENTRY (min-heap picks the closest compatible space) ===");
        System.out.println(lot.enter("AA1111", VehicleCategory.STANDARD, 0));
        System.out.println(lot.enter("EV2222", VehicleCategory.EV, 0));
        System.out.println(lot.enter("AC3333", VehicleCategory.ACCESSIBLE, 0));
        System.out.println("Occupied (O(1) counter): " + lot.getGrid().getOccupiedCount());
        printGrid(lot.getGrid());

        System.out.println("\n=== 2. LOOKUP: hash table vs linear search ===");
        System.out.println("Hash table : " + lot.getTable().get("EV2222"));
        System.out.println("Linear     : inspected "
                + lot.getTable().linearSearch("EV2222").recordsInspected() + " of "
                + lot.getTable().size() + " records");

        System.out.println("\n=== 3. FILL THE STANDARD SPACES, THEN OVERFLOW INTO THE QUEUE ===");
        for (int i = 0; i < 39; i++) lot.enter("S" + i, VehicleCategory.STANDARD, 0);
        System.out.println(lot.enter("WAIT1", VehicleCategory.STANDARD, 10 * min));
        System.out.println(lot.enter("WAIT2", VehicleCategory.STANDARD, 20 * min));
        System.out.println("Queue: " + lot.getQueue());
        printGrid(lot.getGrid());

        System.out.println("\n=== 4. CHECKOUT after 125 minutes: fee + admit first waiting vehicle ===");
        System.out.println(lot.checkout("AA1111", 125 * min));
        System.out.println("Queue now: " + lot.getQueue());

        System.out.println("\n=== 5. ERROR HANDLING ===");
        try { lot.enter("aa1111 ", VehicleCategory.STANDARD, 0); System.out.println("(re-entered after checkout: OK)"); }
        catch (RuntimeException e) { System.out.println("Rejected: " + e.getMessage()); }
        try { lot.enter("S1", VehicleCategory.STANDARD, 0); }
        catch (RuntimeException e) { System.out.println("Rejected duplicate: " + e.getMessage()); }
    }

    private static void printGrid(ParkingGrid g) {
        System.out.println("Grid (X = occupied, S/A/E/V = free standard/accessible/EV/VIP):");
        for (int r = 0; r < ParkingGrid.ROWS; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < ParkingGrid.COLS; c++) {
                ParkingSpace s = g.getSpace(r, c);
                sb.append(s.isOccupied() ? 'X' : s.getType().name().charAt(0)).append(' ');
            }
            System.out.println(sb);
        }
    }
}