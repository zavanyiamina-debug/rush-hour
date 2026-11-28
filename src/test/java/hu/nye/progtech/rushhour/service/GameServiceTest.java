package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServiceTest {

    private GameService underTest;
    private BoardState defaultBoard;

    @BeforeEach
    void setUp() {
        underTest = new GameService();
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Position(1, 3), 3, Orientation.VERTICAL)
        );
        defaultBoard = BoardState.of(6, 6, new Position(2, 6), new Position(3, -1), vehicles);
    }

    @Test
    void testIsValidMoveShouldReturnTrueWhenPathIsClear() {
        // Given - When
        boolean result = underTest.isValidMove(defaultBoard, 'A', Direction.RIGHT, 1);

        // Then
        assertTrue(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenBlockedByAnotherVehicle() {
        // Given - When ('C' áll a (2,3) mezőn, 'A' nem mehet át rajta)
        boolean result = underTest.isValidMove(defaultBoard, 'A', Direction.RIGHT, 3);

        // Then
        assertFalse(result);
    }

    @Test
    void testIsValidMoveShouldReturnFalseWhenDirectionMatchesWrongOrientation() {
        // Given - When ('A' horizontális, nem mehet fel)
        boolean result = underTest.isValidMove(defaultBoard, 'A', Direction.UP, 1);

        // Then
        assertFalse(result);
    }

    @Test
    void testApplyMoveShouldUpdateVehiclePositionWhenValid() {
        // Given - When
        BoardState updated = underTest.applyMove(defaultBoard, 'A', Direction.RIGHT, 1);

        // Then
        assertEquals(new Position(2, 1), updated.vehicles().get('A').startPos());
    }

    @Test
    void testApplyMoveShouldThrowExceptionWhenMoveIsInvalid() {
        // Given - When - Then
        assertThrows(IllegalArgumentException.class,
                () -> underTest.applyMove(defaultBoard, 'A', Direction.UP, 1));
    }

    @Test
    void testCheckWinnerShouldReturnHumanNameWhenHeroCarReachesExit() {
        // Given
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(2, 4), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL)
        );
        BoardState nearWinBoard = BoardState.of(6, 6, new Position(2, 6), new Position(3, -1), vehicles);

        // When
        BoardState wonBoard = underTest.applyMove(nearWinBoard, 'A', Direction.RIGHT, 1);
        Optional<String> winner = underTest.checkWinner(wonBoard, "Anna");

        // Then
        assertTrue(winner.isPresent());
        assertEquals("Anna", winner.get());
    }
}