package s21.presentation;

import com.googlecode.lanterna.*;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import s21.domain.Controller;
import s21.domain.Model;
import s21.domain.entity.Items.Item;
import s21.domain.entity.Player;
import s21.domain.utill.CellTypes;
import s21.domain.utill.Direction;
import s21.domain.utill.Utillity;

import java.io.IOException;
import java.util.List;

public class RogueGame {
    private final Screen screen;
    private final TextGraphics tg;
    private final Model model;
    private final Controller controller;
    private final Menu menu;

    public RogueGame() throws IOException {
        Terminal terminal = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(120, 45))
                .createTerminal();
        screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.doResizeIfNecessary();
        tg = screen.newTextGraphics();
        model = new Model();
        controller = new Controller(model);
        menu = new Menu();
    }

    public void run() throws IOException {
        int menuChoice = menu.showAndWait(screen, tg);
        if (menuChoice == Menu.NEW_GAME) {
            controller.createGame();
    } else if (menuChoice == Menu.LOAD_GAME) {
            controller.loadGame();
        } else if (menuChoice == Menu.SCOREBOARD) {
            // controller.getRecords();
            // showrecordTable()
        } else {
            screen.stopScreen();
            return;
        }
        while (true) {
            drawAll();
            KeyStroke key = screen.readInput();
            if (key == null) continue;
            char ch = Character.toLowerCase(key.getCharacter());
            if (ch == 'q') {
                if (!controller.isGameOver()) {
                    controller.saveGame();
                }
                break;
            }
            Direction dir = switch (ch) {
                case 'w' -> Direction.UP;
                case 's' -> Direction.DOWN;
                case 'a' -> Direction.LEFT;
                case 'd' -> Direction.RIGHT;
                default -> null;
            };
            if (dir != null) controller.movePlayer(dir);
            if (ch == 'h') useWeapon();
            else if (ch == 'j') useFood();
            else if (ch == 'k') usePotion();
            else if (ch == 'e') useScroll();

            if (controller.isOnNextLevelStair()) {
                controller.saveGame(); // Сохраняем текущий прогресс
                controller.nextLevel();
            }
            if (controller.isGameOver()) {
                drawAll();
                tg.putString(25, 20, "=== GAME OVER === Нажмите любую клавишу...");
                screen.refresh();
                screen.readInput();
                break;
            }
        }
        screen.stopScreen();
    }

    private void drawAll() {
        screen.clear();
        drawMap();
        drawStatusBar();
        try { screen.refresh(); } catch (IOException ignored) {}
    }

    private void drawMap() {
        CellTypes[][] field = controller.getFieldForRender();
        Player player = controller.getPlayer();
        for (int y = 0; y < Utillity.GAME_HEIGHT; y++) {
            for (int x = 0; x < Utillity.GAME_WIDTH; x++) {
                boolean isPlayer = (x == player.getPosition().x() && y == player.getPosition().y());
                char sym = getSymbol(field[y][x], isPlayer);
                tg.setForegroundColor(getColor(field[y][x]));
                tg.putString(x, y, String.valueOf(sym));
            }
        }
    }

    private void drawStatusBar() {
        Player p = controller.getPlayer();
        int x = Utillity.GAME_WIDTH + 2;
        int y = 1;
        tg.drawLine(Utillity.GAME_WIDTH, 0, Utillity.GAME_WIDTH, Utillity.GAME_HEIGHT - 1, '│');
        tg.putString(x, y++, "=== ИНФО ===");
        tg.putString(x, y++, String.format("Уровень: %d", controller.getLevel()));
        tg.putString(x, y++, String.format("HP: %d/%d", p.getHealth(), p.getMaxHealth()));
        tg.putString(x, y++, String.format("Сила: %d", p.getPower()));
        tg.putString(x, y++, String.format("Ловкость: %d", p.getAgility()));
        tg.putString(x, y++, String.format("Золото: %d", controller.getGold()));
        tg.putString(x, y++, String.format("Рюкзак: %d", controller.getBackpackSize()));
        y++;
        tg.putString(x, y++, "=== Управление ===");
        tg.putString(x, y++, "WASD — движение");
        tg.putString(x, y++, "H — оружие");
        tg.putString(x, y++, "J — еда");
        tg.putString(x, y++, "K — эликсиры");
        tg.putString(x, y++, "E — свитки");
        tg.putString(x, y++, "Q — выход");
        y++;
        Item weapon = p.getCurrentWeapon();
        tg.putString(x, y++, "Оружие:");
        tg.putString(x, y++, weapon != null ? weapon.toString() : "нет");
        y += 1;
        tg.putString(x, y++, "=== Сообщения ===");

        List<String> messages = controller.getMessages();
        int maxLines = 8;
        int count = Math.min(maxLines, messages.size());

        for (int i = 0; i < count; i++) {
            String msg = messages.get(i);
            int maxLen = 28;
            if (msg.length() > maxLen) msg = msg.substring(0, maxLen - 1) + "…";
            tg.putString(x, y++, msg);
        }
    }

    private void useFood() {
        useItemType(controller.getFoodList(), "ЕДА", TextColor.ANSI.YELLOW, 'j');
    }

    private void usePotion() {
        useItemType(controller.getPotionsList(), "ЭЛИКСИРЫ", TextColor.ANSI.BLUE, 'k');
    }

    private void useScroll() {
        useItemType(controller.getScrollsList(), "СВИТКИ", TextColor.ANSI.CYAN, 'e');
    }

    private void useWeapon() {
        List<Item> weapons = controller.getWeaponsList();
        if (weapons.isEmpty()) {
            //showMessage("Нет оружия в рюкзаке!");
            return;
        }

        drawAll();
        int startY = 12;
        int startX = 25;

        tg.putString(startX, startY - 2, "╔══════════════════════════╗");
        tg.putString(startX, startY - 1, "║         ОРУЖИЕ          ║");
        tg.putString(startX, startY,     "╠══════════════════════════╣");

        for (int i = 0; i < weapons.size(); i++) {
            tg.setForegroundColor(TextColor.ANSI.GREEN);
            String itemText = String.format("║ %d. %-20s ║", i + 1, weapons.get(i).getDisplayName());
            tg.putString(startX, startY + i + 1, itemText);
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }

        int bottomY = startY + weapons.size() + 1;
        tg.putString(startX, bottomY,     "╠══════════════════════════╣");
        tg.putString(startX, bottomY + 1, "║ 1-9 - выбрать оружие     ║");
        tg.putString(startX, bottomY + 2, "║ другая клавиша - отмена  ║");
        tg.putString(startX, bottomY + 3, "╚══════════════════════════╝");

        try {
            screen.refresh();
            KeyStroke key = screen.readInput();
            if (key != null) {
                char choice = key.getCharacter();
                if (choice == '0') {
                    controller.getPlayer().setCurrentWeapon(null);
                } else if (choice >= '1' && choice <= '9') {
                    int idx = choice - '1';
                    if (idx < weapons.size()) {
                        controller.useItemFromBackpack(Item.ItemType.WEAPON, idx);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private void useItemType(List<Item> items, String title, TextColor color, char typeKey) {
        if (items.isEmpty()) {
            //showMessage("Нет " + title.toLowerCase() + " в рюкзаке!");
            return;
        }

        drawAll();
        int startY = 12;
        int startX = 25;

        tg.putString(startX, startY - 2, "╔══════════════════════════╗");
        tg.putString(startX, startY - 1, String.format("║        %-15s ║", title));
        tg.putString(startX, startY,     "╠══════════════════════════╣");

        for (int i = 0; i < items.size(); i++) {
            tg.setForegroundColor(color);
            String itemText = String.format("║ %d. %-20s ║", i + 1, items.get(i).getDisplayName());
            tg.putString(startX, startY + i + 1, itemText);
            tg.setForegroundColor(TextColor.ANSI.DEFAULT);
        }

        tg.putString(startX, startY + items.size() + 1, "╠══════════════════════════╣");
        tg.putString(startX, startY + items.size() + 2, "║ 1-9 - использовать       ║");
        tg.putString(startX, startY + items.size() + 3, "║ другая клавиша - отмена  ║");
        tg.putString(startX, startY + items.size() + 4, "╚══════════════════════════╝");

        try {
            screen.refresh();
            KeyStroke key = screen.readInput();
            if (key != null && key.getCharacter() >= '1' && key.getCharacter() <= '9') {
                int idx = key.getCharacter() - '1';
                if (idx < items.size()) {
                    switch (typeKey) {
                        case 'j' -> controller.useItemFromBackpack(Item.ItemType.FOOD, idx);
                        case 'k' -> controller.useItemFromBackpack(Item.ItemType.POTION, idx);
                        case 'e' -> controller.useItemFromBackpack(Item.ItemType.SCROLL, idx);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private char getSymbol(CellTypes type, boolean isPlayer) {
        if (isPlayer) return '@';
        return switch (type) {
            case WALL -> '#'; case ROOM, ROAD -> '.';
            case DOOR -> '+'; case NEXT_LEVEL -> '>';
            case FOOD -> '%'; case POTION -> '!';
            case SCROLL -> '?'; case WEAPON -> '(';
            case GOLD -> '$';
            case ZOMBIE -> 'z'; case VAMPIRE -> 'V';
            case GHOST -> 'G'; case OGRE -> 'O';
            case SNAKE -> 'S';
            default -> ' ';
        };
    }

    private TextColor getColor(CellTypes type) {
        return switch (type) {
            case ZOMBIE -> TextColor.ANSI.GREEN;
            case VAMPIRE -> TextColor.ANSI.RED;
            case GHOST -> TextColor.ANSI.WHITE;
            case OGRE -> TextColor.ANSI.YELLOW;
            case SNAKE -> TextColor.ANSI.CYAN;
            case GOLD, NEXT_LEVEL -> TextColor.ANSI.MAGENTA;
            case FOOD -> TextColor.ANSI.YELLOW;
            case POTION -> TextColor.ANSI.BLUE;
            case SCROLL -> TextColor.ANSI.CYAN;
            case WEAPON -> TextColor.ANSI.GREEN;
            default -> TextColor.ANSI.DEFAULT;
        };
    }
}