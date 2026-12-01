package parksmart;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FeeCalculatorTest {
    private static final long MIN = 60_000L;

    @Test void oneHundredTwentyFiveMinutesIsThreeHours() {
        assertEquals(300, FeeCalculator.fee(0, 125 * MIN, 100));
    }

    @Test void exactlyOneHourIsOneHour() {
        assertEquals(1, FeeCalculator.billableHours(3600));
        assertEquals(100, FeeCalculator.fee(0, 60 * MIN, 100));
    }

    @Test void oneSecondOverAnHourIsTwoHours() {
        assertEquals(2, FeeCalculator.billableHours(3601));
    }

    @Test void zeroDurationStillCostsMinimumOneHour() {
        assertEquals(1, FeeCalculator.billableHours(0));
        assertEquals(100, FeeCalculator.fee(5000, 5000, 100));
    }

    @Test void exitBeforeEntryIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FeeCalculator.fee(1000, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> FeeCalculator.billableHours(-1));
    }

    @Test void negativeRateIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> FeeCalculator.fee(0, MIN, -5));
    }
}