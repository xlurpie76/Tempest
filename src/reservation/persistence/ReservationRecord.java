package reservation.persistence;

import java.time.LocalDate;

public class ReservationRecord {
    private final int id;
    private final String guestName;
    private final String phone;
    private final String email;
    private final String roomType;
    private final int roomNumber;
    private final int roomCount;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double totalPaid;
    private final LocalDate receiptDate;

    public ReservationRecord(
            String guestName,
            String phone,
            String email,
            String roomType,
            int roomNumber,
            int roomCount,
            LocalDate checkIn,
            LocalDate checkOut,
            double totalPaid,
            LocalDate receiptDate
    ) {
        this(0, guestName, phone, email, roomType, roomNumber, roomCount, checkIn, checkOut, totalPaid, receiptDate);
    }

    public ReservationRecord(
            int id,
            String guestName,
            String phone,
            String email,
            String roomType,
            int roomNumber,
            int roomCount,
            LocalDate checkIn,
            LocalDate checkOut,
            double totalPaid,
            LocalDate receiptDate
    ) {
        this.id = id;
        this.guestName = guestName;
        this.phone = phone;
        this.email = email;
        this.roomType = roomType;
        this.roomNumber = roomNumber;
        this.roomCount = roomCount;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPaid = totalPaid;
        this.receiptDate = receiptDate;
    }

    public int getId() { return id; }
    public String getGuestName() { return guestName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getRoomType() { return roomType; }
    public int getRoomNumber() { return roomNumber; }
    public int getRoomCount() { return roomCount; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalPaid() { return totalPaid; }
    public LocalDate getReceiptDate() { return receiptDate; }
}