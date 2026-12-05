/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.models;

/**
 *
 * @author Letak
 */
public class GameRecord {
    public String date;     
    public int moves;
    public long seconds;

    public GameRecord(String date, int moves, long seconds) {
        this.date = date;
        this.moves = moves;
        this.seconds = seconds;
    }
    
    public String toLine() {
        return date + ";" + moves + ";" + seconds;
    }
    
    public static GameRecord fromLine(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            return null;
        }
        try {
            return new GameRecord(parts[0], Integer.parseInt(parts[1]), Long.parseLong(parts[2]));
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    public static String formatTime(long seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
