package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.service.AiService;
import hu.nye.progtech.rushhour.service.FileService;
import hu.nye.progtech.rushhour.service.GameService;
import hu.nye.progtech.rushhour.ui.GameEngine;

import java.util.Random;

public class Main {
    public static void main(String[] args) {
        GameService gameService = new GameService();
        AiService aiService = new AiService(gameService, new Random());
        FileService fileService = new FileService();
        HighScoreRepository repository = new HighScoreRepository("jdbc:h2:./rushhour_db");

        GameEngine engine = new GameEngine(gameService, aiService, fileService, repository);
        engine.start();
    }
}