package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable Value Object representing a vehicle on the board.
 *
 * @param id          Unique character identifier ('A' = Human Hero, 'B' = AI Hero, others = obstacles)
 * @param startPos    Top-left starting position of the vehicle
 * @param length      Length of the vehicle (typically 2 or 3)
 * @param orientation Fixed orientation (HORIZONTAL or VERTICAL)
 */
public record Vehicle(char id, Position startPos, int length, Orientation orientation) {

    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(startPos.row(), startPos.col() + i));
            } else {
                positions.add(new Position(startPos.row() + i, startPos.col()));
            }
        }
        return List.copyOf(positions);
    }

    public Vehicle move(Direction direction, int steps) {
        return new Vehicle(id, startPos.move(direction, steps), length, orientation);
    }
}