package afraszczak.repository;

import afraszczak.model.Game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameRepository {

    private final List<Game> games = new ArrayList<>();
    private final GameJsonStorage storage = new GameJsonStorage();

    public GameRepository() {
        games.addAll(storage.load());
    }

    public void save(Game game) {
        games.add(game);
        storage.save(games);
    }

    public List<Game> findAll() {
        return Collections.unmodifiableList(games);
    }

    public void remove(Game game) {
        games.remove(game);
        storage.save(games);
    }
}
