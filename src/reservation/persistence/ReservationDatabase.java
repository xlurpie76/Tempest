package reservation.persistence;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationDatabase {
    private static final String DB_URL = "jdbc:sqlite:tempest_hotel.db";

    public ReservationDatabase() {
        initializeDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        String sql = """
                CREATE TABLE IF NOT EXISTS reservations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    guest_name TEXT NOT NULL,
                    phone TEXT NOT NULL,
                    email TEXT NOT NULL,
                    room_type TEXT NOT NULL,
                    room_number INTEGER NOT NULL,
                    room_count INTEGER NOT NULL DEFAULT 1,
                    check_in TEXT NOT NULL,
                    check_out TEXT NOT NULL,
                    total_paid REAL NOT NULL,
                    receipt_date TEXT NOT NULL
                );
                """;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize SQLite database: " + e.getMessage(), e);
        }
    }

    public boolean isRoomNumberAvailable(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null || checkOut.isBefore(checkIn)) {
            return false;
        }
        String sql = "SELECT check_in, check_out FROM reservations WHERE room_number = ?;";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LocalDate existingStart = LocalDate.parse(rs.getString("check_in"));
                    LocalDate existingEnd = LocalDate.parse(rs.getString("check_out"));
                    // Inclusive overlap check: e.g., Day 1..4 overlaps Day 2..5
                    boolean overlaps = !checkOut.isBefore(existingStart) && !checkIn.isAfter(existingEnd);
                    if (overlaps) {
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to check room availability: " + e.getMessage(), e);
        }
        return true;
    }

    public List<Integer> getAvailableRoomNumbers(String roomType, LocalDate checkIn, LocalDate checkOut) {
        List<Integer> available = new ArrayList<>();
        for (int roomNumber : RoomInventory.getRoomNumbers(roomType)) {
            if (checkIn == null || checkOut == null || isRoomNumberAvailable(roomNumber, checkIn, checkOut)) {
                available.add(roomNumber);
            }
        }
        return available;
    }

    public List<ReservationRecord> findExistingGuestOverlaps(String email, String phone, LocalDate checkIn, LocalDate checkOut) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanPhone = phone == null ? "" : phone.trim();
        List<ReservationRecord> matches = new ArrayList<>();
        if ((cleanEmail.isEmpty() && cleanPhone.isEmpty()) || checkIn == null || checkOut == null) {
            return matches;
        }

        String sql = """
                SELECT id, guest_name, phone, email, room_type, room_number, room_count,
                       check_in, check_out, total_paid, receipt_date
                FROM reservations
                WHERE (? <> '' AND LOWER(email) = ?)
                   OR (? <> '' AND phone = ?);
                """;
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cleanEmail);
            pstmt.setString(2, cleanEmail);
            pstmt.setString(3, cleanPhone);
            pstmt.setString(4, cleanPhone);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    LocalDate existingStart = LocalDate.parse(rs.getString("check_in"));
                    LocalDate existingEnd = LocalDate.parse(rs.getString("check_out"));
                    boolean overlaps = !checkOut.isBefore(existingStart) && !checkIn.isAfter(existingEnd);
                    if (overlaps) {
                        matches.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to check existing guest bookings: " + e.getMessage(), e);
        }
        return matches;
    }

    public void saveReservation(ReservationRecord record) {
        if (!isRoomNumberAvailable(record.getRoomNumber(), record.getCheckIn(), record.getCheckOut())) {
            throw new BookingConflictException(
                    "Room " + record.getRoomNumber() + " (" + record.getRoomType() + ") is already booked for "
                            + record.getCheckIn() + " to " + record.getCheckOut() + "."
            );
        }

        List<ReservationRecord> guestOverlaps = findExistingGuestOverlaps(
                record.getEmail(), record.getPhone(), record.getCheckIn(), record.getCheckOut()
        );
        if (!guestOverlaps.isEmpty()) {
            ReservationRecord existing = guestOverlaps.get(0);
            throw new BookingConflictException(
                    "You already have a booking for Room " + existing.getRoomNumber()
                            + " (" + existing.getRoomType() + ") from " + existing.getCheckIn()
                            + " to " + existing.getCheckOut() + " under contact "
                            + existing.getEmail() + " / " + existing.getPhone()
                            + ", which conflicts with " + record.getCheckIn() + " to " + record.getCheckOut() + "."
            );
        }

        String sql = """
                INSERT INTO reservations (
                    guest_name, phone, email, room_type, room_number, room_count,
                    check_in, check_out, total_paid, receipt_date
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getGuestName());
            pstmt.setString(2, record.getPhone());
            pstmt.setString(3, record.getEmail());
            pstmt.setString(4, record.getRoomType());
            pstmt.setInt(5, record.getRoomNumber());
            pstmt.setInt(6, record.getRoomCount());
            pstmt.setString(7, record.getCheckIn().toString());
            pstmt.setString(8, record.getCheckOut().toString());
            pstmt.setDouble(9, record.getTotalPaid());
            pstmt.setString(10, record.getReceiptDate().toString());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save reservation: " + e.getMessage(), e);
        }
    }

    private ReservationRecord mapRow(ResultSet rs) throws SQLException {
        return new ReservationRecord(
                rs.getInt("id"),
                rs.getString("guest_name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("room_type"),
                rs.getInt("room_number"),
                rs.getInt("room_count"),
                LocalDate.parse(rs.getString("check_in")),
                LocalDate.parse(rs.getString("check_out")),
                rs.getDouble("total_paid"),
                LocalDate.parse(rs.getString("receipt_date"))
        );
    }
}