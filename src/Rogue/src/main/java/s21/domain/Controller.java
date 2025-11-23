package s21.domain;

import s21.domain.entity.Enemy;
import s21.domain.entity.Items.Item;
import s21.domain.entity.Player;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;

import java.util.List;

public class Controller {
    private final Model model;

    public Controller(Model model) {
        this.model = model;
    }

    public void createGame() {
        model.createGame();
    }

    public void nextLevel() {
        model.nextLevel();
    }

    public void movePlayer(Direction direction) {
        model.movePlayer(direction);
        model.moveCreatures();
    }


    public void useItemFromBackpack(int index) {
        Player player = model.getPlayer();
        player.getBackpack().useItem(player, index);
    }

    public boolean loadGame() {
        return model.loadGame();
    }

    public void saveGame() {
        model.saveGame();
    }

    public boolean isGameOver() {
        return model.gameOver();
    }

    public CellTypes[][] getFieldForRender() {
        return model.goalFieldPrint();
    }

    public Player getPlayer() {
        return model.getPlayer();
    }

    public List<Enemy> getEnemies() { return model.getEnemies(); }

    public int getLevel() {
        return model.getLevel();
    }

    public List<Item> getBackpackItems() {
        return model.getPlayer().getBackpack().getAllItems();
    }

    public int getBackpackSize() {
        return model.getPlayer().getBackpack().size();
    }

    public int getGold() {
        return model.getPlayer().getBackpack().getGold();
    }

    public boolean isOnNextLevelStair() {
        Player p = model.getPlayer();
        CellTypes under = model.goalFieldPrint()[p.getPosition().y()][p.getPosition().x()];
        return under == CellTypes.NEXT_LEVEL;
    }
}
