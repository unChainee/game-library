package afraszczak.repository;

import afraszczak.model.Game;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class GameJsonStorage {

    private static final String FILE_NAME = "games.json";
    private final Gson gson;

    public GameJsonStorage() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void save(List<Game> games) {
        try (Writer writer = new FileWriter(FILE_NAME)) {
            gson.toJson(games, writer);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save game to JSON", e);
        }
    }

    public List<Game> load() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Reader reader = new FileReader(FILE_NAME)) {
            Type listType = new TypeToken<List<Game>>(){}.getType();
            List<Game> games = gson.fromJson(reader, listType);
            return games != null ? games : new ArrayList<>();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load games from JSON", e);
        }
    }
}
