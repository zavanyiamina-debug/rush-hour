package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileServiceTest {

    private FileService underTest;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        underTest = new FileService();
    }

    @Test
    void testSaveAndLoadBoardShouldPreserveBoardState() throws IOException {
        // Given
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL)
        );
        BoardState original = BoardState.of(6, 6, new Position(2, 6), new Position(3, -1), vehicles);
        Path saveFile = tempDir.resolve("test_board.txt");

        // When
        underTest.saveBoard(saveFile, original);
        BoardState loaded = underTest.loadBoard(saveFile);

        // Then
        assertTrue(Files.exists(saveFile));
        assertEquals(original, loaded);
    }

    @Test
    void testLoadBoardShouldReturnDefaultBoardWhenFileDoesNotExist() {
        // Given
        Path missingFile = tempDir.resolve("non_existent.txt");

        // When
        BoardState loaded = underTest.loadBoard(missingFile);

        // Then
        assertNotNull(loaded);
        assertEquals(6, loaded.rows());
        assertEquals(12, loaded.cols());
        assertTrue(loaded.vehicles().containsKey('A'));
        assertTrue(loaded.vehicles().containsKey('B'));
    }

    @Test
    void testLoadBoardShouldReturnDefaultBoardWhenFileIsCorrupted() throws IOException {
        // Given
        Path corruptedFile = tempDir.resolve("corrupted.txt");
        Files.writeString(corruptedFile, "hibas adat nem szam");

        // When
        BoardState loaded = underTest.loadBoard(corruptedFile);

        // Then
        assertNotNull(loaded);
        assertEquals(6, loaded.rows());
        assertEquals(12, loaded.cols());
    }
}