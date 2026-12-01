package parksmart;

public class ParkingSpace {
        private final int row;
        private final int col;
        private final SpaceType type;
        private boolean occupied;
        private String plate; // null when empty

        public ParkingSpace(int row, int col, SpaceType type) {
            this.row = row;
            this.col = col;
            this.type = type;
            this.occupied = false;
            this.plate = null;
        }

        // Space ID like A1, A2 ... E10 (row letter + column number)
        public String getId() { return "" + (char) ('A' + row) + (col + 1); }

        public int getRow() { return row; }
        public int getCol() { return col; }
        public SpaceType getType() { return type; }
        public boolean isOccupied() { return occupied; }
        public String getPlate() { return plate; }

        void occupy(String plate) { this.occupied = true; this.plate = plate; }
        void vacate() { this.occupied = false; this.plate = null; }
}

