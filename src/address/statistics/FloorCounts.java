package address.statistics;

public class FloorCounts {

    public static final int MIN_FLOOR = 1;
    public static final int MAX_FLOOR = 5;

    private final int[] counts = new int[MAX_FLOOR - MIN_FLOOR + 1];

    void add(int floor) {
        if (isCounted(floor)) {
            counts[floor - MIN_FLOOR]++;
        }
    }

    public int count(int floor) {
        if (!isCounted(floor)) {
            throw new IllegalArgumentException("Считаются только здания с " + MIN_FLOOR
                    + " по " + MAX_FLOOR + " этаж");
        }
        return counts[floor - MIN_FLOOR];
    }

    private boolean isCounted(int floor) {
        return floor >= MIN_FLOOR && floor <= MAX_FLOOR;
    }
}
