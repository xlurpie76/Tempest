package reservation.room;

import java.util.List;

public class Room {

    private String name;
    private String bedType;
    private String capacity;
    private String roomSize;
    private String description;
    private boolean available;
    private double pricePerNight;
    // [Floor 1 Inventory] Assigned floor-1 room numbers for this room type
    private List<Integer> roomNumbers;

    public Room(String name, String bedType,
                String capacity, String roomSize,
                String description, boolean available,
                double pricePerNight) {
        this(name, bedType, capacity, roomSize, description, available, pricePerNight, List.of());
    }

    public Room(String name, String bedType,
                String capacity, String roomSize,
                String description, boolean available,
                double pricePerNight, List<Integer> roomNumbers) {
        this.name = name;
        this.bedType = bedType;
        this.capacity = capacity;
        this.roomSize = roomSize;
        this.description = description;
        this.available = available;
        this.pricePerNight = pricePerNight;
        this.roomNumbers = roomNumbers != null ? List.copyOf(roomNumbers) : List.of();
    }

    public String getName() {
        return name;
    }

    public String getBedType() {
        return bedType;
    }

    public String getCapacity() {
        return capacity;
    }

    public String getRoomSize() {
        return roomSize;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAvailable() {
        return available;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public List<Integer> getRoomNumbers() {
        return roomNumbers;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setPricePerNight(double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public void setRoomNumbers(List<Integer> roomNumbers) {
        this.roomNumbers = roomNumbers != null ? List.copyOf(roomNumbers) : List.of();
    }
}