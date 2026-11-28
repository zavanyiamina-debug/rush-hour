package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.BoardState;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.service.AiService;
import hu.nye.progtech.rushhour.service.FileService;
import hu.nye.progtech.rushhour.service.GameService;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

public class GameEngine {

    private final GameService gameService;
    private final AiService aiService;
    private final FileService fileService;
    private final HighScoreRepository repository;
    private final Scanner scanner;

    public GameEngine(GameService gameService, AiService aiService,
                      FileService fileService, HighScoreRepository repository) {
        this.gameService = gameService;
        this.aiService = aiService;
        this.fileService = fileService;
        this.repository = repository;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("=== RUSH HOUR NxM (2 Játékos) ===");
        System.out.print("Add meg a neved: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Játékos";
        }

        printHighScores();

        boolean keepPlaying = true;
        while (keepPlaying) {
            boolean exitedMidGame = playSingleGame(playerName);
            if (exitedMidGame) {
                break;
            }

            System.out.print("\nVálassz: [U] Új játék | [K] Kilépés: ");
            String choice = scanner.nextLine().trim();
            if (!choice.equalsIgnoreCase("U") && !choice.equalsIgnoreCase("UJ")) {
                keepPlaying = false;
                System.out.println("Köszönjük a játékot! Viszlát!");
            }
        }
    }

    private boolean playSingleGame(String playerName) {
        List<Path> availableBoards = List.of(
                Path.of("board1.txt"),
                Path.of("board2.txt"),
                Path.of("board3.txt")
        );
        BoardState state = fileService.loadRandomBoard(availableBoards, new Random());
        int moveCount = 0;

        while (true) {
            printBoard(state);
            Optional<String> winner = gameService.checkWinner(state, playerName);
            if (winner.isPresent()) {
                System.out.println("GRATULÁLOK! A győztes: " + winner.get()
                        + " (Összes lépés: " + moveCount + ")");
                repository.recordWin(winner.get());
                printHighScores();
                return false;
            }

            System.out.println("\nEddigi lépések száma: " + moveCount);
            System.out.println("Parancsok: <JÁRMŰ> <IRÁNY: UP/DOWN/LEFT/RIGHT> <LÉPÉS> (pl. A RIGHT 2) | SAVE | LOAD | EXIT");
            System.out.print(playerName + " lépése: ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("EXIT")) {
                System.out.println("Kilépés...");
                return true;
            }
            if (input.equalsIgnoreCase("SAVE")) {
                try {
                    fileService.saveBoard(Path.of("saved_game.txt"), state);
                    System.out.println("Játék elmentve (saved_game.txt)!");
                } catch (Exception e) {
                    System.out.println("Mentés sikertelen: " + e.getMessage());
                }
                continue;
            }
            if (input.equalsIgnoreCase("LOAD")) {
                state = fileService.loadBoard(Path.of("saved_game.txt"));
                System.out.println("Mentett állás betöltve!");
                continue;
            }

            try {
                String[] parts = input.split("\\s+");
                char vehicleId = Character.toUpperCase(parts[0].charAt(0));
                Direction direction = Direction.valueOf(parts[1].toUpperCase());
                int steps = Integer.parseInt(parts[2]);

                state = gameService.applyMove(state, vehicleId, direction, steps);
                moveCount++;

                Optional<String> humanWin = gameService.checkWinner(state, playerName);
                if (humanWin.isPresent()) {
                    printBoard(state);
                    System.out.println("GRATULÁLOK! Nyertél: " + humanWin.get()
                            + " (" + moveCount + " lépésből)!");
                    repository.recordWin(humanWin.get());
                    printHighScores();
                    return false;
                }

                System.out.println("AI lép...");
                state = aiService.makeRandomMove(state);

            } catch (Exception e) {
                System.out.println("Hibás bemenet vagy szabálytalan lépés! (" + e.getMessage() + ")");
            }
        }
    }

    private void printBoard(BoardState state) {
        char[][] grid = new char[state.rows()][state.cols()];
        for (int r = 0; r < state.rows(); r++) {
            for (int c = 0; c < state.cols(); c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : state.vehicles().values()) {
            for (Position pos : v.getOccupiedPositions()) {
                if (pos.row() >= 0 && pos.row() < state.rows() && pos.col() >= 0 && pos.col() < state.cols()) {
                    grid[pos.row()][pos.col()] = v.id();
                }
            }
        }

        System.out.print("\n   ");
        for (int c = 0; c < state.cols(); c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < state.rows(); r++) {
            String leftMarker = (state.aiExit().row() == r && state.aiExit().col() == -1) ? "<" : " ";
            String rightMarker = (state.humanExit().row() == r && state.humanExit().col() == state.cols()) ? ">" : " ";
            System.out.printf("%2d%s", r + 1, leftMarker);
            for (int c = 0; c < state.cols(); c++) {
                System.out.print(grid[r][c] + " ");
            }
            System.out.println(rightMarker);
        }
    }

    private void printHighScores() {
        System.out.println("\n--- HIGH SCORES ---");
        Map<String, Integer> scores = repository.getTopScores();
        if (scores.isEmpty()) {
            System.out.println("Még nincs rögzített győzelem.");
        } else {
            scores.forEach((name, wins) -> System.out.printf("%-15s : %d győzelem%n", name, wins));
        }
    }
}