package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fájlformátum (pl. board1.txt):
 * 6 12
 * 2 12
 * 3 -1
 * A 2 1 2 HORIZONTAL
 * B 3 9 2 HORIZONTAL
 * C 1 4 3 VERTICAL
 */
public class FileService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileService.class);

    public BoardState loadRandomBoard(List<Path> boardPaths, Random random) {
        if (boardPaths == null || boardPaths.isEmpty()) {
            return createDefaultBoard();
        }
        Path chosenPath = boardPaths.get(random.nextInt(boardPaths.size()));
        LOGGER.info("Véletlenszerűen kiválasztott pálya: {}", chosenPath);
        return loadBoard(chosenPath);
    }

    public BoardState loadBoard(Path path) {
        if (path == null || !Files.exists(path)) {
            LOGGER.warn("A bemeneti fájl nem található ({}), alapértelmezett 6x12 pálya betöltése.", path);
            return createDefaultBoard();
        }
        try {
            List<String> lines = Files.readAllLines(path).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .toList();

            String[] dims = lines.get(0).split("\\s+");
            int rows = Integer.parseInt(dims[0]);
            int cols = Integer.parseInt(dims[1]);

            String[] hExit = lines.get(1).split("\\s+");
            Position humanExit = new Position(Integer.parseInt(hExit[0]), Integer.parseInt(hExit[1]));

            String[] aExit = lines.get(2).split("\\s+");
            Position aiExit = new Position(Integer.parseInt(aExit[0]), Integer.parseInt(aExit[1]));

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 3; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\s+");
                char id = parts[0].charAt(0);
                int r = Integer.parseInt(parts[1]);
                int c = Integer.parseInt(parts[2]);
                int len = Integer.parseInt(parts[3]);
                Orientation orientation = Orientation.valueOf(parts[4].toUpperCase());
                vehicles.add(new Vehicle(id, new Position(r, c), len, orientation));
            }
            return BoardState.of(rows, cols, humanExit, aiExit, vehicles);
        } catch (Exception e) {
            LOGGER.error("Hiba a fájl beolvasásakor, alapértelmezett pálya indul.", e);
            return createDefaultBoard();
        }
    }

    public void saveBoard(Path path, BoardState state) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(state.rows() + " " + state.cols());
        lines.add(state.humanExit().row() + " " + state.humanExit().col());
        lines.add(state.aiExit().row() + " " + state.aiExit().col());
        for (Vehicle v : state.vehicles().values()) {
            lines.add(String.format("%c %d %d %d %s",
                    v.id(), v.startPos().row(), v.startPos().col(), v.length(), v.orientation()));
        }
        Files.write(path, lines);
        LOGGER.info("Játékállás elmentve ide: {}", path);
    }

    public BoardState createDefaultBoard() {
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                new Vehicle('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                new Vehicle('C', new Position(1, 4), 3, Orientation.VERTICAL),
                new Vehicle('D', new Position(2, 7), 3, Orientation.VERTICAL),
                new Vehicle('E', new Position(0, 8), 2, Orientation.HORIZONTAL)
        );
        return BoardState.of(6, 12, new Position(2, 12), new Position(3, -1), vehicles);
    }
}