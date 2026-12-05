package reservation.payment_details;

import java.time.LocalDate;

public final class ReservationDetails {
    private final String guestName;
    private final String guestPhone;
    private final String guestEmail;
    private final String guestAddress;
    private final String selectedRoomType;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;

    public ReservationDetails(
            String guestName,
            String guestPhone,
            String guestEmail,
            String guestAddress,
            String selectedRoomType,
            LocalDate checkInDate,
            LocalDate checkOutDate
    ) {
        this.guestName = guestName != null ? guestName : "";
        this.guestPhone = guestPhone != null ? guestPhone : "";
        this.guestEmail = guestEmail != null ? guestEmail : "";
        this.guestAddress = guestAddress != null ? guestAddress : "";
        this.selectedRoomType = selectedRoomType != null ? selectedRoomType : "";
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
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
}
