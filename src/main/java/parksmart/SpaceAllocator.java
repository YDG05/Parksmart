//  - Standard vehicles use STANDARD spaces only.
//  - Special vehicles use their own type first; if none free, fall back to STANDARD.
//  - Score = row + col (distance from entrance at (0,0)); ties: lower row, then lower col.
//  - Heap is built by repeated insertion: O(N log N), N = 50.
package parksmart;

public class SpaceAllocator {
    public static ParkingSpace allocate(ParkingGrid grid, VehicleCategory category) {
        SpaceType designated = switch (category) {
            case STANDARD -> SpaceType.STANDARD;
            case ACCESSIBLE -> SpaceType.ACCESSIBLE;
            case EV -> SpaceType.EV;
            case VIP -> SpaceType.VIP;
        };
        ParkingSpace best = bestOfType(grid, designated);
        if (best == null && designated != SpaceType.STANDARD) {
            best = bestOfType(grid, SpaceType.STANDARD);
        }
        return best; // null means nothing available
    }

    private static ParkingSpace bestOfType(ParkingGrid grid, SpaceType type) {
        ParkingMinHeap heap = new ParkingMinHeap(ParkingGrid.ROWS * ParkingGrid.COLS);
        for (int r = 0; r < ParkingGrid.ROWS; r++) {
            for (int c = 0; c < ParkingGrid.COLS; c++) {
                ParkingSpace s = grid.getSpace(r, c);
                if (!s.isOccupied() && s.getType() == type) {
                    heap.insert(new ParkingMinHeap.Entry(r + c, r, c));
                }
            }
        }
        if (heap.isEmpty()) return null;
        ParkingMinHeap.Entry e = heap.extractMin();
        return grid.getSpace(e.row(), e.col());
    }
}