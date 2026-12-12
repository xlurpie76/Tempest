package reservation.booking;

import reservation.room.Room;

import java.util.Objects;

public record RoomSelection(Room room, int roomNumber) {
    public RoomSelection {
        Objects.requireNonNull(room, "room");
    }
}
