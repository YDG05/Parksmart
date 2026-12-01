package parksmart;

public record Receipt(String plate, String spaceId, long entryMillis, long exitMillis,
                      long fee, String admittedFromQueue) {

}