package com.example.adventskalendar;

import java.io.*;

import javafx.animation.Animation;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;

import java.time.Duration;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class SceneController {
    private Stage stage;
    private Scene scene;
    private Parent root;
    @FXML
    private Button btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btn10, btn11, btn12, btn13, btn14, btn15, btn16, btn17, btn18, btn19, btn20, btn21, btn22, btn23, btn24;
    @FXML
    private Label lbCountdown, lbCurrentDate;
    @FXML
    private Slider sliderVolume;
    @FXML
    private ImageView imgLockLocked, imgLockUnlocked, imgResetClicked;
    private Scene2Controller _scene2Controller;
    private MediaPlayer mediaPlayer;
    private Alert alert;
    private boolean hackerMode, buttonPressed;
    private Button[] buttonArray;

    public void initialize() {
        hackerMode = false;
        buttonPressed = true;
        buttonArray = new Button[]{btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9, btn10, btn11, btn12, btn13, btn14, btn15, btn16, btn17, btn18, btn19, btn20, btn21, btn22, btn23, btn24};
        setButtonColor();
        playMusic();

        Timeline timeline = new Timeline(new KeyFrame(javafx.util.Duration.seconds(1), actionEvent -> updateCountdown()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();

        LocalDate currentDate = LocalDate.now();
        lbCurrentDate.setText(currentDate.getDayOfMonth() + "/" + currentDate.getMonthValue() + "/" + currentDate.getYear());
    }

    public void setScene2Controller(Scene2Controller scene2Controller) {
        _scene2Controller = scene2Controller;
    }

    public void onAnyButtonClicked(ActionEvent actionEvent) throws IOException {
        Button clickedButton = (Button) actionEvent.getSource();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate doorDate;
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        if (Integer.parseInt(clickedButton.getText()) > 9) {
            doorDate = LocalDate.parse(clickedButton.getText() + "/12/2023", formatter);
        } else {
            doorDate = LocalDate.parse("0" + clickedButton.getText() + "/12/2023", formatter);
        }
        if (LocalDate.now().isBefore(doorDate) && !hackerMode) {
            showAlert(stage);
        } else {
            clickedButton.setTextFill(Color.rgb(0, 255, 0));
            clickedButton.setStyle("-fx-background-color: transparent; -fx-border-color: rgb(0, 255, 0);; -fx-border-width: 4px;");
            try {
                FileWriter fw = new FileWriter("doorsOpened.txt", true);
                fw.write(clickedButton.getText() + "\n");
                fw.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(AdventCalendarApplication.class.getResource("scene2-view.fxml"));
                Parent root2 = fxmlLoader.load();
                Scene2Controller scene2Controller = fxmlLoader.getController();
                setScene2Controller(scene2Controller);
                Stage stage2 = new Stage();
                stage2.initOwner(stage);
                stage2.initModality(Modality.APPLICATION_MODAL);
                stage2.setScene(new Scene(root2, 600, 300));
                if (_scene2Controller != null) {
                    _scene2Controller.Set(clickedButton);
                } else {
                    System.out.println("Scene2Controller is not set.");
                }
                if (LocalDate.now().isAfter(doorDate)) {
                    stage2.setTitle("Tür " + clickedButton.getText());
                } else {
                    stage2.setTitle("Tür " + clickedButton.getText() + " (PS: Das Christkind sieht trotzdem alles...)");
                }
                stage2.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void hackerModeSwitch() {
        if (!hackerMode) {
            imgLockLocked.setOpacity(0);
            imgLockUnlocked.setOpacity(1);
            hackerMode = true;
        } else {
            hackerMode = false;
            imgLockLocked.setOpacity(1);
            imgLockUnlocked.setOpacity(0);
        }
    }

    public void setButtonColor() {
        String openedDoorNumber;
        try {
            Scanner myReader = new Scanner(new File("doorsOpened.txt"));
            while (myReader.hasNextLine()) {
                openedDoorNumber = myReader.nextLine();
                for (int i = 0; i < 24; i++) {
                    if (Objects.equals(buttonArray[i].getText(), openedDoorNumber)) {
                        buttonArray[i].setTextFill(Color.rgb(0, 255, 0));
                        buttonArray[i].setStyle("-fx-background-color: transparent; -fx-border-color: rgb(0, 255, 0);; -fx-border-width: 4px;");
                    }
                }
            }
            myReader.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void reset() {
        imgResetClicked.setOpacity(0);
        for (int i = 0; i < 24; i++) {
            buttonArray[i].setTextFill(Color.rgb(255, 255, 255));
            buttonArray[i].setStyle("-fx-background-color: transparent; -fx-border-color: rgb(255, 255, 255);; -fx-border-width: 4px;");
        }
        try {
            PrintWriter writer = new PrintWriter("doorsOpened.txt");
            writer.print("");
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(imgResetClicked.getOpacity());
        buttonPressed = false;
    }

    public void updateCountdown() {
        Duration remainingTime = getRemainingCountdownTime();

        long days = remainingTime.toDays();
        long hours = remainingTime.toHours() % 24;
        long minutes = remainingTime.toMinutes() % 60;
        long seconds = remainingTime.toSeconds() % 60;

        String remainingTimeString;
        if(days != 1){
            remainingTimeString = days + " Tage " + hours + "h " + minutes + ":" + seconds;
        } else {
            remainingTimeString = days + " Tag " + hours + "h " + minutes + ":" + seconds;
        }

        lbCountdown.setText(remainingTimeString);
    }

    public Duration getRemainingCountdownTime() {
        LocalDate currentDate = LocalDate.now();
        LocalDate targetDate = LocalDate.of(currentDate.getYear(), 12, 24);
        LocalTime midnight = LocalTime.of(0, 0, 0);

        LocalDateTime currentDateTime = LocalDateTime.now();
        LocalDateTime targetDateTime = LocalDateTime.of(targetDate, midnight);

        Duration remainingTime = Duration.between(currentDateTime, targetDateTime);
        return remainingTime;
    }

    public void playMusic() {
        Media media = new Media(getClass().getResource("/music.mp3").toExternalForm());
        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        mediaPlayer.play();
    }

    public void changeVolume() {
        mediaPlayer.setVolume((sliderVolume.getValue() / 100));
    }

    public void onMousePressed() {
        if (buttonPressed) {
            imgResetClicked.setOpacity(1);
        }
        buttonPressed = true;
    }

    public void showAlert(Stage stage) {
        alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.initModality(Modality.NONE);
        alert.setAlertType(Alert.AlertType.WARNING);
        alert.setTitle("");
        alert.setHeaderText(null);
        alert.setContentText("Diese Tür darf noch nicht geöffnet werden. Das Christkind sieht alles!");
        alert.showAndWait();
    }
}