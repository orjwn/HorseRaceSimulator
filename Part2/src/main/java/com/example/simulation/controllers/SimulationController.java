package com.example.simulation.controllers;

import com.example.simulation.storage.SimulationStorage;
import com.example.simulation.models.Horse;
import com.example.simulation.utils.NotificationUtils;
import javafx.animation.AnimationTimer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.*;

public class SimulationController implements Initializable {
    private static final long RACE_STEP_NS = 1_000_000_000 / 60;

    @FXML
    private Label raceDetail;
    @FXML
    private Label raceStatus;
    @FXML
    private ProgressBar raceProgress;
    @FXML
    private HBox raceControls;
    @FXML
    private Button btnSave;
    @FXML
    private TextField tBreed;
    @FXML
    private ComboBox<String> cbCoatColour;
    @FXML
    private TextField tName;
    @FXML
    private TableColumn<Horse, String> colBreed;
    @FXML
    private TableColumn<Horse, String> colCoatColour;
    @FXML
    private TableColumn<Horse, String> colName;
    @FXML
    private TableColumn<Horse, Integer> colTotalRaceWon;
    @FXML
    private TableColumn<Horse, Double> colWinningOdds;
    @FXML
    private TableView<Horse> horseDataTable;
    @FXML
    private TextField betAmountField;
    @FXML
    private ComboBox<Horse> horseComboBox;
    @FXML
    private ComboBox<String> raceTrackLengthComboBox;
    @FXML
    private StackPane trackPane;
    @FXML
    private Canvas canvas;

    private RaceTrackView trackView;
    private final Random random;
    private Horse winner;
    private double raceDistance;
    private double animationSeconds;
    private boolean raceRunning;
    private int selectedHorseIndex;
    private ObservableList<Horse> horses;
    private NotificationUtils notificationUtils;


    public SimulationController() {
        this.notificationUtils = new NotificationUtils();
        this.random = new Random();
        this.selectedHorseIndex = -1;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        this.cbCoatColour.getItems().setAll(SimulationStorage.getCoatColours());
        this.raceTrackLengthComboBox.getItems().setAll(SimulationStorage.getRaceDistance());

        this.horses = FXCollections.observableArrayList(SimulationStorage.getHorses());

        showHorses();

        horseDataTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        horseDataTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, previousHorse, horse) -> showSelectedHorse(horse));
        trackView = new RaceTrackView(canvas);
        canvas.widthProperty().bind(trackPane.widthProperty());
        canvas.widthProperty().addListener(observable -> drawTrack());
        updateHorseComboBox();
        resetTrack();
    }

    private void showHorses() {
        horseDataTable.setItems(horses);
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colBreed.setCellValueFactory(new PropertyValueFactory<>("breed"));
        colCoatColour.setCellValueFactory(new PropertyValueFactory<>("coatColour"));
        colTotalRaceWon.setCellValueFactory(new PropertyValueFactory<>("totalRaceWon"));
        colWinningOdds.setCellValueFactory(new PropertyValueFactory<>("winningOdds"));
    }

    private void showSelectedHorse(Horse horse) {
        if (horse == null) {
            selectedHorseIndex = -1;
            btnSave.setDisable(false);
            return;
        }
        selectedHorseIndex = horses.indexOf(horse);
        tName.setText(horse.getName());
        tBreed.setText(horse.getBreed());
        cbCoatColour.setValue(horse.getCoatColour());
        btnSave.setDisable(true);
    }

    @FXML
    private void clearFields(ActionEvent event) {
        tName.clear();
        tBreed.clear();
        horseDataTable.getSelectionModel().clearSelection();
        cbCoatColour.setValue(null);
        btnSave.setDisable(false);
        showHorses();
        horseComboBox.setValue(null);
        betAmountField.clear();
        raceTrackLengthComboBox.setValue(null);
        selectedHorseIndex = -1;
        resetTrack();
    }

    @FXML
    private void createHorse(ActionEvent event) {
        String name = tName.getText();
        String breed = tBreed.getText();
        String coatColour = cbCoatColour.getValue();
        double horseConfidence = Math.round((0.5 + Math.random() * 0.5) * 10.0) / 10.0;

        if (name.isEmpty() || breed == null || coatColour == null) {
            notificationUtils.showNotification("Missing Information", "Please fill in all fields.");
            return;
        }

        Horse horse = new Horse(name, breed, coatColour);
        horse.setHorseConfidence(horseConfidence);
        SimulationStorage.addHorse(horse);
        horses.setAll(SimulationStorage.getHorses());
        updateHorseComboBox();
        showHorses();
        clearFields(null);
    }

    @FXML
    private void deleteHorse(ActionEvent event) {
        if (selectedHorseIndex == -1) {
            notificationUtils.showNotification("No Horse Selected", "Please select a horse to delete.");
            return;
        }

        notificationUtils.showNotification("Horse Deleted", "The horse has been deleted.");
        SimulationStorage.deleteHorse(horses.get(selectedHorseIndex).getName());
        horses.setAll(SimulationStorage.getHorses());
        updateHorseComboBox();
        showHorses();
        clearFields(null);
    }

    @FXML
    private void updateHorse(ActionEvent event) {
        if (selectedHorseIndex == -1) {
            notificationUtils.showNotification("No Horse Selected", "Please select a horse to update.");
            return;
        }

        String name = tName.getText();
        String breed = tBreed.getText();
        String coatColour = cbCoatColour.getValue();

        if (name.isEmpty() || breed == null || coatColour == null) {
            notificationUtils.showNotification("Missing Information", "Please fill in all fields.");
            return;
        }

        Horse updatedHorse = new Horse(name, breed, coatColour);
        updatedHorse.setHorseConfidence(horses.get(selectedHorseIndex).getHorseConfidence());
        updatedHorse.setDistanceTravelled(horses.get(selectedHorseIndex).getDistanceTravelled());
        updatedHorse.setHasFallen(horses.get(selectedHorseIndex).isHasFallen());
        updatedHorse.setTotalRaceWon(horses.get(selectedHorseIndex).getTotalRaceWon());
        updatedHorse.setWinningOdds(horses.get(selectedHorseIndex).getWinningOdds());
        SimulationStorage.deleteHorse(horses.get(selectedHorseIndex).getName());
        SimulationStorage.addHorse(updatedHorse);
        horses.setAll(SimulationStorage.getHorses());
        updateHorseComboBox();
        showHorses();
        clearFields(null);
    }

    private void updateHorseComboBox() {
        horseComboBox.setItems(FXCollections.observableArrayList(SimulationStorage.getHorses()));
    }

    @FXML
    private void startRace() {
        if (raceRunning) {
            return;
        }
        Horse selectedHorse = horseComboBox.getValue();
        String betAmountText = betAmountField.getText();
        String raceTrackLengthString = raceTrackLengthComboBox.getValue();

        if (selectedHorse == null || betAmountText.isEmpty() || raceTrackLengthString == null) {
            notificationUtils.showNotification("Missing Information", "Please select a horse, track length, and enter the bet amount.");
            return;
        }

        double betAmount;
        try {
            betAmount = Double.parseDouble(betAmountText);
        } catch (NumberFormatException e) {
            notificationUtils.showNotification("Invalid Information", "Please provide a valid bet amount.");
            return;
        }

        resetTrack();
        raceDistance = Double.parseDouble(raceTrackLengthString);
        raceRunning = true;
        raceControls.setDisable(true);
        raceStatus.setText("LIVE");
        String betSummary = String.format(Locale.US, "Distance %s  ·  $%.2f on %s",
                raceTrackLengthString, betAmount, selectedHorse.getName());
        raceDetail.setText(betSummary);
        startAnimation(betSummary);
    }

    private void startAnimation(String betSummary) {
        new AnimationTimer() {
            private long previousFrame;
            private long pendingTime;
            private Horse currentLeader;

            @Override
            public void handle(long now) {
                if (previousFrame == 0) {
                    previousFrame = now;
                }
                long elapsed = Math.min(now - previousFrame, 100_000_000);
                previousFrame = now;
                pendingTime += elapsed;
                animationSeconds += elapsed / 1_000_000_000.0;
                while (pendingTime >= RACE_STEP_NS && winner == null) {
                    updateHorsePositions();
                    pendingTime -= RACE_STEP_NS;
                }

                if (winner == null) {
                    Horse leader = Collections.max(horses, Comparator.comparingDouble(Horse::getDistanceTravelled));
                    raceProgress.setProgress(leader.getDistanceTravelled() / raceDistance);
                    if (leader != currentLeader) {
                        raceDetail.setText("Leader: " + leader.getName() + "  ·  " + betSummary);
                        currentLeader = leader;
                    }
                } else {
                    stop();
                    finishRace();
                }
                drawTrack();
            }
        }.start();
    }

    private void updateHorsePositions() {
        int fallenCount = (int) horses.stream().filter(Horse::isHasFallen).count();
        int maxFallen = horses.size() / 2;
        double midDistance = raceDistance / 2;

        for (Horse horse : horses) {
            if (horse.isHasFallen()) {
                continue;
            }
            if (random.nextDouble() < horse.getHorseConfidence()) {
                horse.moveForward(random.nextDouble());
            }
            if (horse.getDistanceTravelled() >= raceDistance) {
                winner = horse;
                return;
            }
            if (horse.getDistanceTravelled() >= midDistance && fallenCount < maxFallen
                    && !horses.getFirst().getName().equalsIgnoreCase(horse.getName())
                    && random.nextDouble() < 0.1 * horse.getHorseConfidence()) {
                horse.setHasFallen(true);
                fallenCount++;
            }
        }
    }

    private void finishRace() {
        winner.incrementTotalRaceWon();
        horses.forEach(Horse::updateWinningOdds);
        horseDataTable.refresh();
        raceRunning = false;
        raceControls.setDisable(false);
        raceProgress.setProgress(1);
        raceStatus.setText("FINISHED");
        raceDetail.setText(winner.getName() + " wins the race.");
    }

    private void resetTrack() {
        for (Horse horse : horses) {
            horse.setDistanceTravelled(0);
            horse.setHasFallen(false);
        }
        raceDistance = 1;
        animationSeconds = 0;
        winner = null;
        raceProgress.setProgress(0);
        raceStatus.setText("READY");
        raceDetail.setText(horses.isEmpty() ? "Create a horse to build the race field."
                : "Place a bet and start the race.");
        double trackHeight = RaceTrackView.heightFor(horses.size());
        trackPane.setPrefHeight(trackHeight);
        trackPane.setMinHeight(trackHeight);
        canvas.setHeight(trackHeight);
        drawTrack();
    }

    private void drawTrack() {
        trackView.draw(horses, raceDistance, animationSeconds, raceRunning, winner);
    }

}
