package reservation.persistence;

import java.util.List;
import java.util.Map;

public final class RoomInventory {
    private static final Map<String, List<Integer>> ROOMS_BY_TYPE = Map.of(
            "Veldorra King", List.of(101, 102, 105, 106),
            "Rigurd Deluxe", List.of(103, 104, 107, 108),
            "Diablo Twin", List.of(109, 110),
            "Rimuru Suite", List.of(111),
            "KNF Presidential", List.of(112)
    );

    private RoomInventory() {
    }

    public static List<Integer> getRoomNumbers(String roomType) {
        if (roomType == null) {
            return List.of();
        }
        return ROOMS_BY_TYPE.getOrDefault(roomType.trim(), List.of());
    }
}