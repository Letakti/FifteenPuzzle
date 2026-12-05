/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.models;

import java.util.ArrayList;
import java.util.Random;

/**
 *
 * @author Letak
 */
public class GameModel {
    public static int[] board = new int[16];
    private final Random RANDOM = new Random();
    public int moves = 0;
    public ArrayList<String> history = new ArrayList<String>();

    public static final int WAITING = 0;   
    public static final int PLAYING = 1;   
    public static final int FINISHED = 2;  

    public int state = WAITING;
    private long startMillis;
    private long finalMillis;
    public ArrayList<Integer> moveStack = new ArrayList<Integer>();

    public void fillAndMix() {
        do {
            for (int i = 0; i <= 15; i++) {
                board[i] = i;
            }
            for (int i = board.length - 1; i > 0; i--) {
                int j = RANDOM.nextInt(i + 1);

                int temp = board[i];
                board[i] = board[j];
                board[j] = temp;
            }
        } while (!isSolvable() || isSolved());
        moves = 0;
        history.clear();
        state = WAITING;
        moveStack.clear();
    }

    public int countInversions() {
        int inversions = 0;
        for (int i = 0; i < board.length - 1; i++) {
            for (int j = i + 1; j < board.length; j++) {
                if (board[i] != 0 && board[j] != 0 && board[i] > board[j]) {
                    inversions++;
                }
            }
        }
        return inversions;
    }

    public int emptyRow() {
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) {
                return i / 4 + 1;
            }
        }
        throw new IllegalArgumentException("На поле нет путого элемента");
    }

    public boolean isSolvable() {
        return (countInversions() + emptyRow()) % 2 == 0;
    }

    public boolean isSolved() {
        for (int i = 0; i < 15; i++) {
            if (board[i] != i + 1) {
                return false;
            }
        }

        return board[15] == 0;
    }

    public boolean move(int index) {
        if (state == FINISHED) {
            return false;
        }
        int tile = board[index];
        int empty = 0;
        for (int i = 0; i < board.length; i++) {
            if (board[i] == 0) {
                empty = i;
            }
        }

        int row = index / 4;
        int col = index % 4;
        int emptyRow = empty / 4;
        int emptyCol = empty % 4;

        if (Math.abs(row - emptyRow) + Math.abs(col - emptyCol) != 1) {
            return false;
        }

        String direction = getDirection(index, empty);

        board[empty] = board[index];
        board[index] = 0;

        moves++;
        history.add(moves + ". Костяшка " + tile + ": " + direction);
        moveStack.add(tile);
        if (state == WAITING) {
            startMillis = System.currentTimeMillis();
            state = PLAYING;
        }
        if (isSolved()) {
            finalMillis = System.currentTimeMillis() - startMillis;
            state = FINISHED;
        }

        return true;
    }

    public boolean undo() {
        if (state != PLAYING || moveStack.isEmpty()) {
            return false;
        }
        int tile = moveStack.remove(moveStack.size() - 1);
        int index = indexOf(tile);
        int empty = indexOf(0);
        String direction = getDirection(index, empty);

        board[empty] = tile;
        board[index] = 0;
        moves++;
        history.add(moves + ". Отмена хода, костяшка " + tile + ": " + direction);
        return true;
    }

    public long getElapsedSeconds() {
        if (state == PLAYING) {
            return (System.currentTimeMillis() - startMillis) / 1000;
        }
        if (state == FINISHED) {
            return finalMillis / 1000;
        }
        return 0;
    }

    public String getTimeText() {
        long s = getElapsedSeconds();
        return String.format("%02d:%02d", s / 60, s % 60);
    }

    public int indexOf(int tile) {
        for (int i = 0; i < 16; i++) {
            if (board[i] == tile) {
                return i;
            }
        }
        return -1;
    }

    private String getDirection(int index, int empty) {
        int row = index / 4;
        int col = index % 4;
        int emptyRow = empty / 4;
        int emptyCol = empty % 4;
        if (emptyRow < row) {
            return "вверх";
        } else if (emptyRow > row) {
            return "вниз";
        } else if (emptyCol < col) {
            return "влево";
        } else {
            return "вправо";
        }
    }
}
