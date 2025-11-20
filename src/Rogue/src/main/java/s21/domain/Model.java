package s21.domain;

import s21.datalayer.GameData;
import s21.domain.entity.Player;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;
import s21.domain.map.GenerateMap;
import s21.domain.map.Field;

public class Model {
    private Field field;
    private GenerateMap map;
    private GameData data;

    public Model() {
        field = new Field();
        map = new GenerateMap(field);
        data = new GameData(field);
    }

    public void createGame() {
        map.generateMap();
    }

    public void nextLevel() {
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
        return field.getPlayer().getHealth() < 0;
    }

    public Player getPlayer() {
        return field.getPlayer();
    }

    public int getLevel() {
        return field.getLevel();
    }

}
