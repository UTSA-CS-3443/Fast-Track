package edu.utsa.cs3443.fasttrack_projectdemo_javafx;

import edu.utsa.cs3443.fasttrack_projectdemo_javafx.model.Manager;
import edu.utsa.cs3443.fasttrack_projectdemo_javafx.model.Vehicle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

import static edu.utsa.cs3443.fasttrack_projectdemo_javafx.VehicleDetailsController.currVehicleID;

/**
 * Super important, Kept creating a new static currReminderID instead of importing it. Important to remember.
 */

public class AddReminderController {
    Stage mainStage;
    @FXML
    private Label FastTrackLabel;
    @FXML
    private TextField ReminderNameInsert;
    @FXML
    private Label submitLabel;
    @FXML
    private TextField DueDateInsert;
    @FXML
    private TextField LocationInsert;
    @FXML
    private Label ownerLabel;

    public void initialize(){
        Manager a = new Manager();
        Vehicle b = a.getVehicleByID(currVehicleID);
        ownerLabel.setText(b.getColor()+ " " + b.getMake() + " " + b.getModel());
    }
    public void backClick(){
        changeScreen("layouts/vehicle-details.fxml");
    }
    public void homeClick(){
        changeScreen("layouts/main-screen.fxml");
    }
    /**
     * creates a new reminder using user inputs from text fields. Input validation
     * gives an error message if any field is blank. The appropriate method is called
     * in the manager lass, which randomly generates an ID and saves the object to file.
     * Upon successful creation, user is returned to previous screen
     */
    public void createClick(){
        String reminderName = ReminderNameInsert.getText().trim();
        String dueDate = DueDateInsert.getText().trim();
        String location = LocationInsert.getText().trim();

        if (reminderName.isEmpty() || dueDate.isEmpty() || location.isEmpty()){
            submitLabel.setText("ERROR: invalid input. Fields cannot be left blank.");
        }
        else{
            Manager a = new Manager();
            a.addReminder(reminderName, dueDate, location, currVehicleID);
            changeScreen("layouts/vehicle-details.fxml");
        }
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
}
