package edu.utsa.cs3443.fasttrack_projectdemo_javafx;

import edu.utsa.cs3443.fasttrack_projectdemo_javafx.model.Manager;
import edu.utsa.cs3443.fasttrack_projectdemo_javafx.model.Reminder;
import edu.utsa.cs3443.fasttrack_projectdemo_javafx.model.Vehicle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Super important, Kept creating a new static currReminderID instead of importing it. Important to remember.
 */
import static edu.utsa.cs3443.fasttrack_projectdemo_javafx.VehicleDetailsController.currVehicleID;

public class EditVehicleController {
    Stage mainStage;
    @FXML
    private Label FastTrackLabel;
    @FXML
    private TextField insertMake;
    @FXML
    private TextField insertModel;
    @FXML
    private TextField insertColor;
    @FXML
    private TextField insertMileage;
    @FXML
    private TextField insertMPG;
    @FXML
    private TextField insertAMPG;
    @FXML
    private Label submitLabel;
    @FXML
    private void initialize(){
        Manager a = new Manager();
        Vehicle b = a.getVehicleByID(currVehicleID);
        insertMake.setText(b.getMake());
        insertModel.setText(b.getModel());
        insertColor.setText(b.getColor());
        insertMileage.setText(String.valueOf(b.getMileage()));
        insertMPG.setText(String.valueOf(b.getMPG()));
        insertAMPG.setText(String.valueOf(b.getAvgMPG()));
    }

    public void backClick(){
        changeScreen("layouts/vehicle-details.fxml");
    }
    public void changeScreen(String fxmlPath){
        try {
            mainStage = (Stage) FastTrackLabel.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene mainMenuScene = new Scene(fxmlLoader.load());
            mainStage.setScene(mainMenuScene);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void homeClick(){
        changeScreen("layouts/main-screen.fxml");
    }

    /**
     * uses user input from text fields to edit a reminder's information and saves
     * changes to file. Input validation gives an error message if any fields are left blank,
     * if any invalid entries are used for the numeric fields, or if any numeric entires
     * are negative.
     */
    public void submitVehicleEdit(){
        Manager a = new Manager();
        Vehicle b = a.getVehicleByID(currVehicleID);
        String make = insertMake.getText();
        String model = insertModel.getText();
        String color = insertColor.getText();
        String mileage = insertMileage.getText();
        String mpg = insertMPG.getText();
        String avgMPG = insertAMPG.getText();

        try{
            if (make.isEmpty() || model.isEmpty() || color.isEmpty() || mileage.isEmpty() || mpg.isEmpty() || avgMPG.isEmpty()){
                submitLabel.setText("ERROR: invalid input. Fields cannot be blank");
            }
            else if (Integer.parseInt(mileage) < 0 || Double.parseDouble(mpg) < 0 || Double.parseDouble(avgMPG) < 0){
                submitLabel.setText("ERROR: invalid input. Numbers cannot be negative");
            }
            else{
                b.setMake(make);
                b.setModel(model);
                b.setColor(color);
                b.setMileage(Integer.parseInt(mileage));
                b.setMPG(Double.parseDouble(mpg));
                b.setAvgMPG(Double.parseDouble(avgMPG));
                a.saveVehiclesToFile();     // Need to make function public in Manager to work
                submitLabel.setText("Changes saved successfully!");
            }
        }catch (NumberFormatException e){
            submitLabel.setText("ERROR: invalid input. Mileage(integer),MPG(double) and AvgMPG(double) must be valid numbers.");

        }
    }
}