package s21.presentation;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;

/**
 * Отображает меню и возвращает выбранный пункт:
 * 0 - NEW GAME
 * 1 - LOAD GAME
 * 2 - SCOREBOARD
 * 3 - EXIT GAME
 * -1 - отмена (Esc, q)
 */
public class Menu {
    // Индексы пунктов меню в порядке их отображения
    public static final int NEW_GAME = 0;
    public static final int LOAD_GAME = 1;
    public static final int SCOREBOARD = 2;
    public static final int EXIT_GAME = 3;

    private int selected = 0;

    public Menu() {
    }

    /**
     * Показывает меню и ждёт выбора. Блокирующий вызов.
     *
     * @param screen текущий Screen (уже стартован)
     * @param tg     TextGraphics для рисования
     * @return индекс выбранного пункта (0..3) или -1 при отмене
     * @throws IOException при ошибке I/O с экраном
     */
    public int showAndWait(Screen screen, TextGraphics tg) throws IOException {
        draw(screen, tg);

        while (true) {
            KeyStroke key = screen.readInput();
            if (key == null) continue;

            KeyType kt = key.getKeyType();

            // навигация стрелками и WASD
            if (kt == KeyType.ArrowUp || kt == KeyType.Character && isChar(key, 'w')) {
                moveUp();
                draw(screen, tg);
                continue;
            }
            if (kt == KeyType.ArrowDown || kt == KeyType.Character && isChar(key, 's')) {
                moveDown();
                draw(screen, tg);
                continue;
            }

            // цифры 1..4 быстро выбирают соответствующий пункт
            if (kt == KeyType.Character && key.getCharacter() >= '1' && key.getCharacter() <= '4') {
                int num = key.getCharacter() - '1';
                if (num >= 0 && num <= 3) {
                    selected = num;
                    return selected;
                }
            }

            // Enter подтверждает
            if (kt == KeyType.Enter) {
                return selected;
            }

            // Esc или q — отмена / выход
            if (kt == KeyType.Escape || (kt == KeyType.Character && isChar(key, 'q'))) {
                return -1;
            }
        }
    }

    private boolean isChar(KeyStroke key, char c) {
        Character ch = key.getCharacter();
        if (ch == null) return false;
        return Character.toLowerCase(ch) == Character.toLowerCase(c);
    }

    private void moveUp() {
        selected--;
        if (selected < 0) selected = 3;
    }

    private void moveDown() {
        selected++;
        if (selected > 3) selected = 0;
    }

    // Определяем — является ли строка одной из строк с пунктом меню (NEW / LOAD / SCOREBOARD / EXIT)
    private boolean isMenuOptionLine(String line) {
        String trimmed = line.trim().toUpperCase();
        return trimmed.startsWith("NEW") || trimmed.startsWith("LOAD") || trimmed.startsWith("SCOREBOARD") || trimmed.startsWith("EXIT");
    }

    // В Menu.java: замените optionIndexFromLine и draw на этот код

    private int optionIndexFromLine(String line) {
        if (line == null) return -1;
        // Удаляем ненужные символы вокруг, оставляем буквы/цифры/пробелы
        String cleaned = line.replaceAll("[^A-Za-zА-Яа-я0-9 ]", "").toUpperCase().trim();
        if (cleaned.contains("NEW")) return NEW_GAME;
        if (cleaned.contains("LOAD")) return LOAD_GAME;
        if (cleaned.contains("SCOREBOARD") || cleaned.contains("SCORE")) return SCOREBOARD;
        if (cleaned.contains("EXIT")) return EXIT_GAME;
        return -1;
    }

    private void draw(Screen screen, TextGraphics tg) throws IOException {
        String[] art = ScreenUtill.MENU_SCREEN_ART;
        if (art == null || art.length == 0) return;

        // вычислим максимальную ширину строк арта (на случай, если строки разной длины)
        int artWidth = 0;
        for (String s : art) if (s != null && s.length() > artWidth) artWidth = s.length();
        int artHeight = art.length;

        // получаем размеры экрана без объявления TerminalSize
        int columns = screen.getTerminalSize().getColumns();
        int rows = screen.getTerminalSize().getRows();

        int startX = Math.max(0, (columns - artWidth) / 2);
        int startY = Math.max(0, (rows - artHeight) / 2);

        // Очищаем небольшую область под меню
        for (int yy = startY - 1; yy <= startY + artHeight + 1; yy++) {
            for (int xx = startX - 1; xx <= startX + artWidth + 1; xx++) {
                if (xx >= 0 && yy >= 0 && xx < columns && yy < rows) {
                    tg.putString(xx, yy, " ");
                }
            }
        }

        for (int i = 0; i < art.length; i++) {
            String line = art[i] == null ? "" : art[i];
            int optionIndex = optionIndexFromLine(line);
            String padded = padOrTrim(line, artWidth);
            if (optionIndex >= 0 && optionIndex == selected) {
                tg.setBackgroundColor(TextColor.ANSI.WHITE);
                tg.setForegroundColor(TextColor.ANSI.BLACK);
                tg.putString(startX, startY + i, padded);
                tg.setBackgroundColor(TextColor.ANSI.DEFAULT);
                tg.setForegroundColor(TextColor.ANSI.DEFAULT);
            } else {
                tg.putString(startX, startY + i, padded);
            }
        }

        String hint = "Use ↑/↓ or W/S to navigate, Enter to select, 1-4 quick select, Q/Esc to cancel";
        tg.putString(startX, startY + artHeight + 1, padOrTrim(hint, Math.min(columns - startX, Math.max(artWidth, hint.length()))));

        screen.refresh();
    }


    private String padOrTrim(String s, int width) {
        if (s == null) return " ".repeat(width);
        if (s.length() > width) return s.substring(0, width);
        if (s.length() == width) return s;
        return s + " ".repeat(width - s.length());
    }
}

