package parksmart;

public class FeeCalculator {
    public static long billableHours(long elapsedSeconds) {
        if (elapsedSeconds < 0) throw new IllegalArgumentException("Exit time is before entry time");
        if (elapsedSeconds == 0) return 1;           // minimum one hour
        return (elapsedSeconds + 3599) / 3600;       // ceiling of seconds / 3600
    }

    public static long fee(long entryMillis, long exitMillis, int hourlyRate) {
        if (hourlyRate < 0) throw new IllegalArgumentException("Rate cannot be negative");
        if (exitMillis < entryMillis) throw new IllegalArgumentException("Exit time is before entry time");
        long elapsedSeconds = (exitMillis - entryMillis) / 1000;
        return billableHours(elapsedSeconds) * hourlyRate;
    }
}