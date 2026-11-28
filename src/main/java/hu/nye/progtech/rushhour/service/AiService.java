package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.BoardState;

import java.util.List;
import java.util.Random;

public class AiService {

    private final GameService gameService;
    private final Random random;

    public AiService(GameService gameService, Random random) {
        this.gameService = gameService;
        this.random = random;
    }

    public BoardState makeRandomMove(BoardState state) {
        List<GameService.MoveOption> validMoves = gameService.getAllValidMoves(state);
        if (validMoves.isEmpty()) {
            return state;
        }
        GameService.MoveOption chosen = validMoves.get(random.nextInt(validMoves.size()));
        return gameService.applyMove(state, chosen.vehicleId(), chosen.direction(), chosen.steps());
    }
}