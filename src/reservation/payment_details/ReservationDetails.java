package reservation.payment_details;

import java.time.LocalDate;
import java.util.List;

public final class ReservationDetails {
    public record RoomCharge(String roomName, int roomNumber, double totalPrice) {
        public RoomCharge {
            roomName = roomName != null ? roomName : "";
        }
    }

    private final String guestName;
    private final String guestPhone;
    private final String guestEmail;
    private final String guestAddress;
    private final String selectedRoomType;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final List<RoomCharge> roomCharges;

    public ReservationDetails(
            String guestName,
            String guestPhone,
            String guestEmail,
            String guestAddress,
            String selectedRoomType,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        this(
                guestName,
                guestPhone,
                guestEmail,
                guestAddress,
                selectedRoomType,
                checkInDate,
                checkOutDate,
                List.of()
        );
    }

    public ReservationDetails(
            String guestName,
            String guestPhone,
            String guestEmail,
            String guestAddress,
            String selectedRoomType,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            List<RoomCharge> roomCharges
    ) {
        this.guestName = guestName != null ? guestName : "";
        this.guestPhone = guestPhone != null ? guestPhone : "";
        this.guestEmail = guestEmail != null ? guestEmail : "";
        this.guestAddress = guestAddress != null ? guestAddress : "";
        this.selectedRoomType = selectedRoomType != null ? selectedRoomType : "";
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.roomCharges = List.copyOf(roomCharges);
    }

    static ReservationDetails empty() {
        return new ReservationDetails("", "", "", "", "", null, null);
    }

    public String getGuestName() {
        return guestName;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public String getGuestAddress() {
        return guestAddress;
    }

    public String getSelectedRoomType() {
        return selectedRoomType;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public List<RoomCharge> getRoomCharges() {
        return roomCharges;
    }
}
