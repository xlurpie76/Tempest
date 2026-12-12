package reservation.booking;

import reservation.calendar.Day;
import reservation.payment_details.ReservationDetails;
import reservation.persistence.ReservationDatabase;
import reservation.persistence.ReservationRecord;
import reservation.persistence.RoomInventory;
import reservation.room.Room;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BookingFacade {
    private final ReservationDatabase reservationDatabase;

    public BookingFacade(ReservationDatabase reservationDatabase) {
        this.reservationDatabase = Objects.requireNonNull(reservationDatabase, "reservationDatabase");
    }

    public ReservationDetails prepareBooking(
            ReservationDetails bookingDraft,
            List<RoomSelection> selectedRooms
    ) {
        Objects.requireNonNull(bookingDraft, "bookingDraft");
        if (selectedRooms == null || selectedRooms.isEmpty()) {
            throw new IllegalArgumentException("Select at least one room before payment.");
        }

        LocalDate checkIn = bookingDraft.getCheckInDate();
        LocalDate checkOut = bookingDraft.getCheckOutDate();
        validateDates(checkIn, checkOut);

        List<ReservationDetails.RoomCharge> roomCharges = new ArrayList<>(selectedRooms.size());
        for (RoomSelection selection : selectedRooms) {
            Objects.requireNonNull(selection, "Room selections cannot contain null.");
            Room room = selection.room();
            if (!RoomInventory.getRoomNumbers(room.getName()).contains(selection.roomNumber())) {
                throw new IllegalArgumentException(
                        "Room " + selection.roomNumber() + " is not part of " + room.getName() + "."
                );
            }
            if (!reservationDatabase.isRoomNumberAvailable(
                    selection.roomNumber(), checkIn, checkOut)) {
                throw new IllegalArgumentException(
                        "Room " + selection.roomNumber() + " is unavailable for the selected dates."
                );
            }
            roomCharges.add(new ReservationDetails.RoomCharge(
                    room.getName(),
                    selection.roomNumber(),
                    calculateRoomTotal(room.getPricePerNight(), checkIn, checkOut)
            ));
        }

        return new ReservationDetails(
                bookingDraft.getGuestName(),
                bookingDraft.getGuestPhone(),
                bookingDraft.getGuestEmail(),
                bookingDraft.getGuestAddress(),
                bookingDraft.getSelectedRoomType(),
                checkIn,
                checkOut,
                roomCharges
        );
    }

    public void confirmBooking(ReservationDetails booking) {
        Objects.requireNonNull(booking, "booking");
        if (booking.getRoomCharges().isEmpty()) {
            throw new IllegalArgumentException("At least one reservation is required.");
        }

        LocalDate checkIn = booking.getCheckInDate();
        LocalDate checkOut = booking.getCheckOutDate();
        validateDates(checkIn, checkOut);

        List<ReservationRecord> records = new ArrayList<>(booking.getRoomCharges().size());
        for (ReservationDetails.RoomCharge roomCharge : booking.getRoomCharges()) {
            records.add(new ReservationRecord(
                    booking.getGuestName(),
                    booking.getGuestPhone(),
                    booking.getGuestEmail(),
                    roomCharge.roomName(),
                    roomCharge.roomNumber(),
                    1,
                    checkIn,
                    checkOut,
                    roomCharge.totalPrice(),
                    LocalDate.now()
            ));
        }

        // Recheck availability when saving because payment can take time.
        try {
            reservationDatabase.saveReservations(records);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(
                    "Could not save the booking: " + exception.getMessage(),
                    exception
            );
        }
    }

    private static double calculateRoomTotal(double nightlyRate, LocalDate start, LocalDate end) {
        double total = 0.0;
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            total += new Day(date).getPrice(nightlyRate);
        }
        return total;
    }

    private static void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || checkOut.isBefore(checkIn)) {
            throw new IllegalArgumentException("Reservation dates are invalid.");
        }
    }
}
