/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.controllers;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import org.models.GameModel;

/**
 * FXML Controller class
 *
 * @author Letak
 */
public class FXMLHistoryController implements Initializable {

    @FXML
    private ListView<String> lvHistory;

    private GameModel model;

    public void setModel(GameModel model) {
        this.model = model;
        lvHistory.setItems(FXCollections.observableArrayList(model.history));
        lvHistory.scrollTo(model.history.size() - 1);
    }

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }

    @FXML
    private void handleSave(ActionEvent event) throws IOException {
        if (model.history.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText(null);
            alert.setContentText("История ходов пуста");
            alert.showAndWait();
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить историю");
        chooser.setInitialFileName("history.txt");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Текстовые файлы (*.txt)", "*.txt"));
        File file = chooser.showSaveDialog(lvHistory.getScene().getWindow());
        if (file == null) {
            return;
        }

        ArrayList<String> lines = new ArrayList<>();
        lines.add("История ходов игры «Пятнашки»");
        lines.add("Ходов: " + model.history.size());
        lines.add("Время: " + model.getTimeText());
        lines.add("");
        lines.addAll(model.history);

        try {
            FileWriter fWriter = new FileWriter(file);
            for (String line : lines) {
                fWriter.write(line + "\n");
            }
            fWriter.close();
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText(null);
            alert.setContentText("Не удалось сохранить файл: " + ex.getMessage());
            alert.showAndWait();
        }
    }

}
