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
        model.movePlayer(direction);  // ход игрока
        model.moveCreatures(); // враги ходят после хода игрока
    }

    public void useItemFromBackpack(Item.ItemType type, int index) {
        Player player = model.getPlayer();
        player.getBackpack().useItem(player, type, index);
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

    public List<String> getMessages() {
        return model.getMessages();
    }
    //    public List<Item> getBackpackItems() {
//        return model.getPlayer().getBackpack().getAllItems();
//    }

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

    public List<Item> getFoodList() {
        return model.getPlayer().getBackpack().getFood();
    }

    public List<Item> getPotionsList() {
        return model.getPlayer().getBackpack().getPotions();
    }

    public List<Item> getScrollsList() {
        return model.getPlayer().getBackpack().getScrolls();
    }

    public List<Item> getWeaponsList() {
        return model.getPlayer().getBackpack().getWeapons();
    }
}
