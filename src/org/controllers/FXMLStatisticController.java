/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.controllers;

import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import org.models.GameRecord;
import org.models.Statistics;

/**
 * FXML Controller class
 *
 * @author Letak
 */
public class FXMLStatisticController implements Initializable {

    @FXML
    private Label lbCount;
    @FXML
    private Label lbBestTime;
    @FXML
    private Label lbBestMoves;
    @FXML
    private Label lbAvgTime;
    @FXML
    private ListView<String> lvGames;

    /**
     * Initializes the controller class.
     * @param url
     * @param rb
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    public void setStatistics(Statistics statistic) {
        lbCount.setText(String.valueOf(statistic.getCount()));
        if (statistic.getCount() == 0) {
            lbBestTime.setText("–");
            lbBestMoves.setText("-");
            lbAvgTime.setText("–");
        } else {
            lbBestTime.setText(GameRecord.formatTime(statistic.getBestSeconds()));
            lbBestMoves.setText(String.valueOf(statistic.getBestMoves()));
            lbAvgTime.setText(GameRecord.formatTime(statistic.getAverageSeconds()));
        }

        ArrayList<String> lines = new ArrayList<>();
        for (int i = statistic.records.size() - 1; i >= 0; i--) {
            GameRecord r = statistic.records.get(i);
            lines.add(r.date + " | Ходы: " + r.moves + " | Время: " + GameRecord.formatTime(r.seconds));
        }
        lvGames.setItems(FXCollections.observableArrayList(lines));
    }
}
