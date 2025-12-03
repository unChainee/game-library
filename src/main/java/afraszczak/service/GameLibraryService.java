package afraszczak.service;

import afraszczak.model.Game;
import afraszczak.repository.GameRepository;

import java.util.List;

public class GameLibraryService {

    private final GameRepository repository;

    public GameLibraryService(GameRepository repository) {
        this.repository = repository;
    }

    public void addGame(Game game) {
        repository.save(game);
    }

    public void removeGame(Game game) {
        repository.remove(game);
    }

    public List<Game> getAllGames() {
        return repository.findAll();
    }
}
