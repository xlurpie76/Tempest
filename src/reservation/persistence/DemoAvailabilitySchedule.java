package reservation.persistence;

import java.time.LocalDate;

public final class DemoAvailabilitySchedule {
    private static final long ROOM_MIX = 0xC2B2AE3D27D4EB4FL;
    private static final long MIX_1 = 0xBF58476D1CE4E5B9L;
    private static final long MIX_2 = 0x94D049BB133111EBL;
    private static final int UNAVAILABLE_PERCENT = 25;

    private DemoAvailabilitySchedule() {
    }

    public static boolean isRoomAvailable(int roomNumber, LocalDate date) {
        if (roomNumber <= 0 || date == null) {
            return false;
        }

        // A room/date hash keeps demo availability the same after refreshes.
        long value = date.toEpochDay() * 0x9E3779B97F4A7C15L + roomNumber * ROOM_MIX;
        value = (value ^ (value >>> 30)) * MIX_1;
        value = (value ^ (value >>> 27)) * MIX_2;
        value ^= value >>> 31;
        return Long.remainderUnsigned(value, 100) >= UNAVAILABLE_PERCENT;
    }

    public static boolean isRoomAvailableForStay(
            int roomNumber,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        if (checkIn == null || checkOut == null || checkOut.isBefore(checkIn)) {
            return false;
        }

        LocalDate date = checkIn;
        while (true) {
            if (!isRoomAvailable(roomNumber, date)) {
                return false;
            }
            if (date.equals(checkOut)) {
                return true;
            }
            date = date.plusDays(1);
        }
    }
}
