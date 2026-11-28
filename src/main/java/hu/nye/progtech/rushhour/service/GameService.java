package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class GameService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameService.class);
    public static final char HUMAN_HERO_ID = 'A';
    public static final char AI_HERO_ID = 'B';

    public boolean isValidMove(BoardState state, char vehicleId, Direction direction, int steps) {
        if (steps <= 0 || !state.vehicles().containsKey(vehicleId)) {
            return false;
        }
        Vehicle vehicle = state.vehicles().get(vehicleId);

        if (!isDirectionAllowed(vehicle.orientation(), direction)) {
            return false;
        }

        Set<Position> occupiedByOthers = getOccupiedPositionsExcept(state, vehicleId);

        // Ellenőrizzük az út minden egyes mezőjét lépésenként (nem ugorhat át más járművön)
        for (int step = 1; step <= steps; step++) {
            Vehicle steppedVehicle = vehicle.move(direction, step);
            for (Position pos : steppedVehicle.getOccupiedPositions()) {
                boolean isExitMove = isHeroReachingExit(vehicleId, pos, state);
                if (!isExitMove && isOutOfBounds(pos, state)) {
                    return false;
                }
                if (occupiedByOthers.contains(pos)) {
                    return false;
                }
            }
        }
        return true;
    }

    public BoardState applyMove(BoardState state, char vehicleId, Direction direction, int steps) {
        if (!isValidMove(state, vehicleId, direction, steps)) {
            throw new IllegalArgumentException(
                    String.format("Érvénytelen lépés: jármű=%c, irány=%s, lépésszám=%d", vehicleId, direction, steps)
            );
        }
        Vehicle updated = state.vehicles().get(vehicleId).move(direction, steps);
        Map<Character, Vehicle> newVehicles = new HashMap<>(state.vehicles());
        newVehicles.put(vehicleId, updated);
        LOGGER.info("Jármű {} elmozdítva: {} ({} lépés)", vehicleId, direction, steps);
        return new BoardState(state.rows(), state.cols(), state.humanExit(), state.aiExit(), newVehicles);
    }

    public Optional<String> checkWinner(BoardState state, String humanName) {
        Vehicle humanCar = state.vehicles().get(HUMAN_HERO_ID);
        if (humanCar != null && humanCar.getOccupiedPositions().contains(state.humanExit())) {
            return Optional.of(humanName);
        }
        Vehicle aiCar = state.vehicles().get(AI_HERO_ID);
        if (aiCar != null && aiCar.getOccupiedPositions().contains(state.aiExit())) {
            return Optional.of("AI");
        }
        return Optional.empty();
    }

    public List<MoveOption> getAllValidMoves(BoardState state) {
        List<MoveOption> validMoves = new ArrayList<>();
        for (Vehicle vehicle : state.vehicles().values()) {
            List<Direction> dirs = vehicle.orientation() == Orientation.HORIZONTAL
                    ? List.of(Direction.LEFT, Direction.RIGHT)
                    : List.of(Direction.UP, Direction.DOWN);

            int maxSteps = Math.max(state.rows(), state.cols());
            for (Direction dir : dirs) {
                for (int step = 1; step <= maxSteps; step++) {
                    if (isValidMove(state, vehicle.id(), dir, step)) {
                        validMoves.add(new MoveOption(vehicle.id(), dir, step));
                    } else {
                        break;
                    }
                }
            }
        }
        return validMoves;
    }

    private boolean isDirectionAllowed(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private Set<Position> getOccupiedPositionsExcept(BoardState state, char excludedId) {
        return state.vehicles().values().stream()
                .filter(v -> v.id() != excludedId)
                .flatMap(v -> v.getOccupiedPositions().stream())
                .collect(Collectors.toSet());
    }

    private boolean isOutOfBounds(Position pos, BoardState state) {
        return pos.row() < 0 || pos.row() >= state.rows() || pos.col() < 0 || pos.col() >= state.cols();
    }

    private boolean isHeroReachingExit(char vehicleId, Position pos, BoardState state) {
        if (vehicleId == HUMAN_HERO_ID) {
            return pos.equals(state.humanExit());
        }
        if (vehicleId == AI_HERO_ID) {
            return pos.equals(state.aiExit());
        }
        return false;
    }

    public record MoveOption(char vehicleId, Direction direction, int steps) {
    }
}