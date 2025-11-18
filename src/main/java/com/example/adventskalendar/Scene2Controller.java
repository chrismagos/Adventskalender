package com.example.adventskalendar;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.util.Objects;
import java.io.FileNotFoundException;
import java.util.Scanner;

import java.io.IOException;  // Impor

public class Scene2Controller {
    @FXML
    private Label label1;
    @FXML
    private ImageView imgBackground;

    public void Set(Button clickedBtn) {
        try {
            Scanner myReader = new Scanner(new File("content.txt"));
            String doorNumber, labelText = "", filename;
            boolean doorFound = false;

            while (myReader.hasNextLine() && !doorFound) {
                doorNumber = myReader.nextLine();
                try {
                    if (Objects.equals(clickedBtn.getText(), doorNumber)) {
                        labelText += myReader.nextLine() + "\n-" + myReader.nextLine();
                        label1.setText(labelText);
                        doorFound = true;
                        imgBackground.setImage(new Image(getClass().getResource("/Images/" + myReader.nextLine()).toExternalForm()));
                    }
                } catch (Exception e) { }
            }
            myReader.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
}