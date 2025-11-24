package s21.domain;

import s21.datalayer.GameData;
import s21.datalayer.JsonLoader;
import s21.domain.entity.Enemy;
import s21.domain.entity.Player;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;
import s21.domain.map.GenerateMap;
import s21.domain.map.Field;

import java.util.List;

public class Model {
    private Field field;
    private GenerateMap map;
    private GameData data;

    public Model() {
        field = new Field();
        map = new GenerateMap(field);
        data = new GameData();
    }

    public void createGame() {
        map.generateMap();
    }

    public boolean loadGame() {
        GameData loadedData = JsonLoader.loadGame();
        if (loadedData == null) {
            return false;
        }
        data = loadedData;
        data.restoreToField(field);
        return true;
    }

    public void saveGame() {
        data.updateFromField(field); // тут ошибка
        JsonLoader.saveGame(data);
    }

    public void nextLevel() {
        field.getPlayer().resetTempEffects();
        map.generateMap();
    }

    public void moveCreatures() {
        field.moveCreatures();
    }

    public void movePlayer(Direction direction) {
        field.movePlayer(direction);
    }

    public CellTypes[][] goalFieldPrint() {
        return field.getPrintField();
    }

    public boolean gameOver() {
        return field.getPlayer().getHealth() <= 0;
    }

    public Player getPlayer() {
        return field.getPlayer();
    }

    public List<Enemy> getEnemies() {return field.getEnemies(); }

    public int getLevel() {
        return field.getLevel();
    }

    public List<String> getMessages() {
        return field.getMessages();
    }
}
