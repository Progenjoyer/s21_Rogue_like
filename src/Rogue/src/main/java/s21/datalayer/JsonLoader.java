package s21.datalayer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.*;

public class JsonLoader {

    private static final String SAVE_FILE = "savegame.json";
    private static final String SCOREBOARD_FILE = "scoreboard.json";

    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /* ======================== SAVE GAME ======================== */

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

    /* ======================== SCOREBOARD ======================== */

    public static class ScoreRecord {
        public int level;
        public int maxHP;
        public int power;
        public int agility;
        public int gold;
        public long timestamp;
    }

    public static void addScoreRecord(ScoreRecord record) {
        List<ScoreRecord> list = loadScoreboard();
        list.add(record);
        saveScoreboard(list);
    }

    public static List<ScoreRecord> loadScoreboard() {
        try (FileReader r = new FileReader(SCOREBOARD_FILE)) {
            ScoreRecord[] arr = gson.fromJson(r, ScoreRecord[].class);
            return new ArrayList<>(List.of(arr));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveScoreboard(List<ScoreRecord> list) {
        try (FileWriter w = new FileWriter(SCOREBOARD_FILE)) {
            gson.toJson(list, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
