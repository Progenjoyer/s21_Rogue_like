package s21.domain;

import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;

public class Controller {
    private Model model;

    public Controller(Model model) {
        this.model = model;
    }

    public void createGame() {
        model.createGame();
    }

    public void nextLevel() {
        model.nextLevel();
    }

    public void moveCreatures() {
        model.moveCreatures();
    }

    public void movePlayer(Direction direction) {
        model.movePlayer(direction);
    }

    public CellTypes[][] goalFieldPrint() {
        return model.goalFieldPrint();
    }

    public boolean gameOver() {
        return model.gameOver();
    }




}
