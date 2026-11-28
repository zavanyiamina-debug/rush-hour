package hu.nye.progtech.rushhour.model;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Immutable representation of the NxM Rush Hour game board.
 */
public record BoardState(
        int rows,
        int cols,
        Position humanExit,
        Position aiExit,
        Map<Character, Vehicle> vehicles
) {
    public BoardState {
        vehicles = Map.copyOf(vehicles);
    }

    public static BoardState of(int rows, int cols, Position humanExit, Position aiExit, List<Vehicle> vehicleList) {
        Map<Character, Vehicle> map = vehicleList.stream()
                .collect(Collectors.toUnmodifiableMap(Vehicle::id, Function.identity()));
        return new BoardState(rows, cols, humanExit, aiExit, map);
    }
}