/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.models;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author Letak
 */
public class Statistics {

    private static final String FILE_NAME = "statistics.txt";

    public ArrayList<GameRecord> records = new ArrayList<GameRecord>();

    public void load() {
        records.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                GameRecord record = GameRecord.fromLine(line);
                if (record != null) {
                    records.add(record);
                }
            }
            reader.close();
        } catch (IOException e) {
        }
    }

    public void add(GameRecord record) throws IOException {
        FileWriter writer = new FileWriter(FILE_NAME, true);
        writer.write(record.toLine() + "\n");
        writer.close();
        records.add(record);
    }

    public int getCount() {
        return records.size();
    }

    public long getBestSeconds() {
        long best = -1;
        for (GameRecord r : records) {
            if (best == -1 || r.seconds < best) {
                best = r.seconds;
            }
        }
        return best;
    }

    public int getBestMoves() {
        int best = -1;
        for (GameRecord r : records) {
            if (best == -1 || r.moves < best) {
                best = r.moves;
            }
        }
        return best;
    }

    public long getAverageSeconds() {
        if (records.isEmpty()) {
            return -1;
        }
        long sum = 0;
        for (GameRecord r : records) {
            sum += r.seconds;
        }
        return sum / records.size();
    }
}
