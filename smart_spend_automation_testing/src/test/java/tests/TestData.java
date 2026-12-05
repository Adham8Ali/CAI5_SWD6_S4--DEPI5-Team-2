package tests;

import java.util.Locale;
import java.util.UUID;

final class TestData {

    private TestData() {
    }

    static String uniqueEmail() {
        return "smartspend-"
                + UUID.randomUUID().toString().replace("-", "")
                + "@example.test";
    }

    static String uniquePassword() {
        return "Sp-"
                + UUID.randomUUID().toString().replace("-", "")
                + "9!";
    }

    static String uniqueAmount() {
        long cents = Math.floorMod(System.nanoTime(), 99_999L);

        return String.format(
                Locale.US,
                "%.2f",
                1_500.00 + cents / 100.0
        );
    }

    static String marker() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}