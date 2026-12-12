package reservation.persistence;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReservationDatabase {
    private static final String DB_URL = "jdbc:sqlite:tempest_hotel.db";
    private final String databaseUrl;

    public ReservationDatabase() {
        this(DB_URL);
    }

    ReservationDatabase(String databaseUrl) {
        this.databaseUrl = databaseUrl;
        initializeDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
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

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to initialize SQLite database: " + exception.getMessage(),
                    exception
            );
        }
    }

    public boolean isRoomNumberAvailable(
            int roomNumber,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        if (checkIn == null || checkOut == null || checkOut.isBefore(checkIn)) {
            return false;
        }

        try (Connection connection = connect()) {
            return isRoomNumberAvailable(connection, roomNumber, checkIn, checkOut);
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to check room availability: " + exception.getMessage(),
                    exception
            );
        }
    }

    private boolean isRoomNumberAvailable(
            Connection connection,
            int roomNumber,
            LocalDate checkIn,
            LocalDate checkOut
    ) throws SQLException {
        if (!DemoAvailabilitySchedule.isRoomAvailableForStay(roomNumber, checkIn, checkOut)) {
            return false;
        }

        String sql = "SELECT check_in, check_out FROM reservations WHERE room_number = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomNumber);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    LocalDate existingStart = LocalDate.parse(results.getString("check_in"));
                    LocalDate existingEnd = LocalDate.parse(results.getString("check_out"));
                    // Availability checks include both the check-in and check-out dates.
                    boolean overlaps = !checkOut.isBefore(existingStart)
                            && !checkIn.isAfter(existingEnd);
                    if (overlaps) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public List<Integer> getAvailableRoomNumbers(
            String roomType,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        List<Integer> available = new ArrayList<>();
        for (int roomNumber : RoomInventory.getRoomNumbers(roomType)) {
            if (checkIn == null || checkOut == null
                    || isRoomNumberAvailable(roomNumber, checkIn, checkOut)) {
                available.add(roomNumber);
            }
        }
        return available;
    }

    public List<ReservationRecord> findExistingGuestOverlaps(
            String email,
            String phone,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        String cleanEmail = email == null ? "" : email.trim().toLowerCase();
        String cleanPhone = phone == null ? "" : phone.trim();
        List<ReservationRecord> matches = new ArrayList<>();

        if ((cleanEmail.isEmpty() && cleanPhone.isEmpty())
                || checkIn == null || checkOut == null) {
            return matches;
        }

        String sql = """
                SELECT id, guest_name, phone, email, room_type, room_number, room_count,
                       check_in, check_out, total_paid, receipt_date
                FROM reservations
                WHERE (? <> '' AND LOWER(email) = ?)
                   OR (? <> '' AND phone = ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cleanEmail);
            statement.setString(2, cleanEmail);
            statement.setString(3, cleanPhone);
            statement.setString(4, cleanPhone);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    LocalDate existingStart = LocalDate.parse(results.getString("check_in"));
                    LocalDate existingEnd = LocalDate.parse(results.getString("check_out"));
                    boolean overlaps = !checkOut.isBefore(existingStart)
                            && !checkIn.isAfter(existingEnd);
                    if (overlaps) {
                        matches.add(mapRow(results));
                    }
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to check existing guest bookings: " + exception.getMessage(),
                    exception
            );
        }

        return matches;
    }

    public void saveReservation(ReservationRecord record) {
        saveReservations(List.of(record));
    }

    public void saveReservations(List<ReservationRecord> records) {
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("At least one reservation is required.");
        }

        Set<Integer> roomNumbersInRequest = new HashSet<>();

        try (Connection connection = connect()) {
            connection.setAutoCommit(false);

            try {
                for (ReservationRecord record : records) {
                    if (record == null) {
                        throw new IllegalArgumentException("Reservation records cannot be null.");
                    }
                    if (record.getCheckIn() == null || record.getCheckOut() == null
                            || record.getCheckOut().isBefore(record.getCheckIn())) {
                        throw new IllegalArgumentException("Reservation dates are invalid.");
                    }
                    if (!RoomInventory.getRoomNumbers(record.getRoomType())
                            .contains(record.getRoomNumber())) {
                        throw new IllegalArgumentException(
                                "Room " + record.getRoomNumber()
                                        + " is not part of " + record.getRoomType() + "."
                        );
                    }
                    if (!roomNumbersInRequest.add(record.getRoomNumber())) {
                        throw new IllegalArgumentException(
                                "Room " + record.getRoomNumber()
                                        + " was selected more than once."
                        );
                    }
                    if (!isRoomNumberAvailable(
                            connection,
                            record.getRoomNumber(),
                            record.getCheckIn(),
                            record.getCheckOut()
                    )) {
                        throw new BookingConflictException(
                                "Room " + record.getRoomNumber()
                                        + " (" + record.getRoomType()
                                        + ") is already booked for "
                                        + record.getCheckIn() + " to " + record.getCheckOut() + "."
                        );
                    }
                }

                String sql = """
                        INSERT INTO reservations (
                            guest_name, phone, email, room_type, room_number, room_count,
                            check_in, check_out, total_paid, receipt_date
                        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    for (ReservationRecord record : records) {
                        statement.setString(1, record.getGuestName());
                        statement.setString(2, record.getPhone());
                        statement.setString(3, record.getEmail());
                        statement.setString(4, record.getRoomType());
                        statement.setInt(5, record.getRoomNumber());
                        statement.setInt(6, record.getRoomCount());
                        statement.setString(7, record.getCheckIn().toString());
                        statement.setString(8, record.getCheckOut().toString());
                        statement.setDouble(9, record.getTotalPaid());
                        statement.setString(10, record.getReceiptDate().toString());
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }

                connection.commit();
            } catch (RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw new IllegalStateException(
                        "Failed to save reservations: " + exception.getMessage(),
                        exception
                );
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Failed to access SQLite database: " + exception.getMessage(),
                    exception
            );
        }
    }

    private void rollback(Connection connection, Exception originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }

    private ReservationRecord mapRow(ResultSet results) throws SQLException {
        return new ReservationRecord(
                results.getInt("id"),
                results.getString("guest_name"),
                results.getString("phone"),
                results.getString("email"),
                results.getString("room_type"),
                results.getInt("room_number"),
                results.getInt("room_count"),
                LocalDate.parse(results.getString("check_in")),
                LocalDate.parse(results.getString("check_out")),
                results.getDouble("total_paid"),
                LocalDate.parse(results.getString("receipt_date"))
        );
    }
}