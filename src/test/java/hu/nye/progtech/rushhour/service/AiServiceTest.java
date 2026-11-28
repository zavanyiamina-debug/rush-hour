package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private Random mockRandom;

    @Test
    void testMakeRandomMoveShouldExecuteChosenValidMoveWhenMovesExist() {
        // Given
        GameService gameService = new GameService();
        AiService underTest = new AiService(gameService, mockRandom);
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL)
        );
        BoardState initialState = BoardState.of(6, 6, new Position(2, 6), new Position(3, -1), vehicles);
        when(mockRandom.nextInt(anyInt())).thenReturn(0);

        // When
        BoardState resultState = underTest.makeRandomMove(initialState);

        // Then
        assertNotEquals(initialState, resultState);
        assertEquals(new Position(2, 1), resultState.vehicles().get('A').startPos());
        verify(mockRandom).nextInt(anyInt());
    }

    @Test
    void testMakeRandomMoveShouldReturnUnchangedStateWhenNoValidMovesExist() {
        // Given
        GameService gameService = new GameService();
        AiService underTest = new AiService(gameService, mockRandom);
        List<Vehicle> blockedVehicles = List.of(
                new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Position(0, 2), 2, Orientation.VERTICAL)
        );
        BoardState trappedState = BoardState.of(2, 3, new Position(1, 3), new Position(1, -1), blockedVehicles);

        // When
        BoardState resultState = underTest.makeRandomMove(trappedState);

        // Then
        assertEquals(trappedState, resultState);
    }
}