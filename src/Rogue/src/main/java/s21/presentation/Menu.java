package s21.presentation;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;

public class Menu {
    public static final int NEW_GAME = 0;
    public static final int LOAD_GAME = 1;
    public static final int EXIT_GAME = 2;

    private int selected = 0;

    public Menu() {
    }

    public int showAndWait(Screen screen, TextGraphics tg) throws IOException {
        draw(screen, tg);
        while (true) {
            KeyStroke key = screen.readInput();
            if (key == null) continue;
            KeyType kt = key.getKeyType();
            if (kt == KeyType.ArrowUp || (kt == KeyType.Character && isChar(key, 'w'))) {
                moveUp();
                draw(screen, tg);
                continue;
            }
            if (kt == KeyType.ArrowDown || (kt == KeyType.Character && isChar(key, 's'))) {
                moveDown();
                draw(screen, tg);
                continue;
            }
            if (kt == KeyType.Enter) {
                return selected;
            }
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
        if (selected < 0) selected = 2;
    }

    private void moveDown() {
        selected++;
        if (selected > 2) selected = 0;
    }

    private int optionIndexFromLine(String line) {
        if (line == null) return -1;
        String cleaned = line.replaceAll("[^A-Za-zА-Яа-я0-9 ]", "").toUpperCase().trim();
        if (cleaned.contains("NEW")) return NEW_GAME;
        if (cleaned.contains("LOAD")) return LOAD_GAME;
        if (cleaned.contains("EXIT")) return EXIT_GAME;
        return -1;
    }

    private void draw(Screen screen, TextGraphics tg) throws IOException {
        String[] art = ScreenUtill.MENU_SCREEN_ART;
        if (art.length == 0) return;
        int artWidth = 0;
        for (String s : art) {
            if (s != null && s.length() > artWidth) artWidth = s.length();
        }
        int artHeight = art.length;
        int columns = screen.getTerminalSize().getColumns();
        int rows = screen.getTerminalSize().getRows();
        int startX = Math.max(0, (columns - artWidth) / 2);
        int startY = Math.max(0, (rows - artHeight) / 2);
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
        String hint = "Use W/S to navigate, Enter to select, Q/Esc to cancel";
        int hintWidth = Math.min(columns - startX, Math.max(artWidth, hint.length()));
        tg.putString(startX, startY + artHeight + 1, padOrTrim(hint, hintWidth));

        screen.refresh();
    }

    private String padOrTrim(String s, int width) {
        if (s == null) return " ".repeat(width);
        if (s.length() > width) return s.substring(0, width);
        if (s.length() == width) return s;
        return s + " ".repeat(width - s.length());
    }
}