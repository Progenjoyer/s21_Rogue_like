package s21.datalayer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.*;

public class JsonLoader {

    private static final String SAVE_FILE = "savegame.json";

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static void saveGame(GameData data) {
        try (FileWriter w = new FileWriter(SAVE_FILE)) {
            gson.toJson(data, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static GameData loadGame() {
        try (FileReader r = new FileReader(SAVE_FILE)) {
            return gson.fromJson(r, GameData.class);
        } catch (Exception e) {
            return null;
        }
    }
}
