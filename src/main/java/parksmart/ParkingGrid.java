package parksmart;

public class ParkingGrid {
    public static final int ROWS = 5;
    public static final int COLS = 10;

    private final ParkingSpace[][] grid = new ParkingSpace[ROWS][COLS];
    private int occupiedCount = 0; // counter gives O(1) statistics

    public ParkingGrid() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = new ParkingSpace(r, c, typeFor(r, c));
            }
        }
    }
    // Entrance at (0,0). Distance from entrance = r + c.
    private SpaceType typeFor(int r, int c) {
        if (r + c <= 1) return SpaceType.ACCESSIBLE;
        if (r + c == 2) return SpaceType.VIP;
        if (r == 4 && c <= 3) return SpaceType.EV;
        return SpaceType.STANDARD;
    }
    private void checkBounds(int r, int c) {
        if (r < 0 || r >= ROWS || c < 0 || c >= COLS) {
            throw new IndexOutOfBoundsException("No such space: row " + r + ", col " + c);
        }
    }

    public ParkingSpace getSpace(int r, int c) {   // O(1)
        checkBounds(r, c);
        return grid[r][c];
    }

    public void assign(int r, int c, String plate) { // O(1)
        ParkingSpace s = getSpace(r, c);
        if (s.isOccupied()) throw new IllegalStateException(s.getId() + " is already occupied");
        s.occupy(plate);
        occupiedCount++;
    }

    public String release(int r, int c) {            // O(1)
        ParkingSpace s = getSpace(r, c);
        if (!s.isOccupied()) throw new IllegalStateException(s.getId() + " is already empty");
        String plate = s.getPlate();
        s.vacate();
        occupiedCount--;
        return plate;
    }

    public int getOccupiedCount()  { return occupiedCount; }                 // O(1)
    public int getAvailableCount() { return ROWS * COLS - occupiedCount; }   // O(1)

    // O(N): counts by scanning all 50 spaces. Used to prove the counter is correct.
    public int countOccupiedByScan() {
        int count = 0;
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (grid[r][c].isOccupied()) count++;
        return count;
    }
}
