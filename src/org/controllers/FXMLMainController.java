/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.controllers;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import javafx.util.Duration;
import java.util.ResourceBundle;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.models.GameModel;
import org.models.GameRecord;
import org.models.Statistics;

/**
 * FXML Controller class
 *
 * @author Letak
 */
public class FXMLMainController implements Initializable {

    @FXML
    private Label lbMoveCount;
    @FXML
    private Label lbTimeCount;
    @FXML
    private GridPane gpBoard;

    private GameModel model = new GameModel();

    private Statistics statistics = new Statistics();

    private Timeline clock;
    @FXML
    private Button btnUndo;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        model.fillAndMix();

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> showTime()));
        clock.setCycleCount(Animation.INDEFINITE);
        statistics.load();
        refresh();
    }

    @FXML
    private void handleTile(ActionEvent event) {
        Button b = (Button) event.getSource();
        int tile = Integer.parseInt(b.getText());

        boolean firstMove = (model.state == GameModel.WAITING);

        if (model.move(model.indexOf(tile))) {
            if (firstMove) {
                clock.playFromStart();
            }
            refresh();

            if (model.state == GameModel.FINISHED) {
                clock.stop();
                String date = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date());
                try {
                    statistics.add(new GameRecord(date, model.moves, model.getElapsedSeconds()));
                } catch (IOException ex) {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setHeaderText(null);
                    errorAlert.setContentText("Не удалось сохранить статистику: " + ex.getMessage());
                    errorAlert.showAndWait();
                }
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Пятнашки");
                alert.setHeaderText(null);
                alert.setContentText("Поздравляем! Головоломка решена. Ходов: "
                        + model.moves + ". Время: " + model.getTimeText());
                alert.showAndWait();

            }
        }
    }

    @FXML
    private void handleNewGame(ActionEvent event) {
        clock.stop();
        model.fillAndMix();
        refresh();
    }

    private void refresh() {
        for (Node n : gpBoard.getChildren()) {
            Button b = (Button) n;
            int index = model.indexOf(Integer.parseInt(b.getText()));
            GridPane.setRowIndex(b, index / 4);
            GridPane.setColumnIndex(b, index % 4);
        }
        lbMoveCount.setText("Ходы: " + model.moves);
        showTime();
        btnUndo.setDisable(model.state != GameModel.PLAYING || model.moveStack.isEmpty());
    }

    private void showTime() {
        lbTimeCount.setText("Время: " + model.getTimeText());
    }

    @FXML
    private void handleHistory(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/views/FXMLhistory.fxml"));
        BorderPane root = (BorderPane) loader.load();
        FXMLHistoryController controller = loader.getController();
        controller.setModel(model);

        Stage historyStage = new Stage();
        historyStage.initModality(Modality.APPLICATION_MODAL);
        historyStage.setTitle("История ходов");
        historyStage.getIcons().add(new Image(getClass().getResourceAsStream("/org/icon/icon.png")));
        historyStage.setScene(new Scene(root));
        historyStage.showAndWait();
    }

    @FXML
    private void handleStatistic(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/views/FXMLStatistic.fxml"));
        VBox root = (VBox) loader.load();
        FXMLStatisticController controller = loader.getController();
        controller.setStatistics(statistics);

        Stage statisticsStage = new Stage();
        statisticsStage.initModality(Modality.APPLICATION_MODAL);
        statisticsStage.setTitle("Статистика");
        statisticsStage.getIcons().add(new Image(getClass().getResourceAsStream("/org/icon/icon.png")));
        statisticsStage.setScene(new Scene(root));
        statisticsStage.showAndWait();
    }

    @FXML
    private void handleUndo(ActionEvent event) {
        if (model.undo()) {
            refresh();
        }
    }
}
