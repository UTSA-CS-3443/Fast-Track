package edu.utsa.cs3443.fasttrack_projectdemo_javafx.model;

import edu.utsa.cs3443.fasttrack_projectdemo_javafx.util.InputValidator;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * the primary manager for vehicle, reminder, and part objects. Handles all of the operations involving reading and saving them to files.
 */
public class Manager{
    ArrayList<Vehicle> VehiclesList = new ArrayList<>();
    ArrayList<Reminder> RemindersList = new ArrayList<>();
    ArrayList<Part> PartsList = new ArrayList<>();

    Random rand = new Random();

    public Manager(){
        try{
            loadVehicles();
            loadReminders();
            loadParts();
        }catch(IOException e){

        }
    }
    /**
     * loads vehicles from csv file
     * @throws IOException
     */
    public ArrayList<Vehicle> getVehiclesList(){
        return VehiclesList;
    }
    public void loadVehicles() throws IOException {
        try{
            BufferedReader br = new BufferedReader(new FileReader("data/vehicles.csv"));
            String line = "";
            while ((line = br.readLine()) != null) {
                String[] csv = line.split(",");
                Vehicle e = new Vehicle(csv[0], csv[1], csv[2], Integer.parseInt(csv[3]), Double.parseDouble(csv[4]), Double.parseDouble(csv[5]), Integer.parseInt(csv[6]));
                VehiclesList.add(e);
            }
            br.close();
        }catch(IOException e){
            System.out.println("Error occured loading vehicles from file: " + e.getMessage());
        }
    }
    /**
     * loads reminders from csv file.
     */
    public void loadReminders() {
        Scanner scanner = new Scanner(System.in);
        String line = "";
        try{
            BufferedReader br = new BufferedReader(new FileReader("data/reminders.csv"));
            while ((line = br.readLine()) != null) {
                String[] csv = line.split(",");
                Reminder e = new Reminder(csv[0], csv[1], csv[2], Integer.parseInt(csv[3]), Integer.parseInt(csv[4]));
                RemindersList.add(e);
            }
            br.close();
        } catch (IOException e){
            System.out.println("Error loading reminders: " + e.getMessage());
        }
    }
    /**
     * loads parts from csv file.
     */
    public void loadParts(){
        Scanner scanner = new Scanner(System.in);
        String line = "";
        try {
            BufferedReader br = new BufferedReader(new FileReader("data/parts.csv"));
            while ((line = br.readLine()) != null) {
                String[] csv = line.split(",");
                Part e = new Part(csv[0], Integer.parseInt(csv[1]), Integer.parseInt(csv[2]));
                PartsList.add(e);
            }
            br.close();
        } catch (IOException e){
            System.out.println("Error occured loading parts from file: " + e.getMessage());
        }
    }
    /**
     * accepts a vehicle's ID, searches the manager object's arrayList, and returns the matching vehicleobject
     * @param inputVehicleID integer ID that is checked against the IDs of objects in the VehiclesList arraylist
     * @return the found vehicle
     */
    public Vehicle getVehicleByID(int inputVehicleID){
        for (Vehicle a : VehiclesList){
            if (inputVehicleID == a.getID()){
                return a;
            }
        }
        System.out.println("*** ERROR: unable to find vehicle via ID ***");
        return null;
    }

    /**
     * same function as the above method, but for reminders
     * @param inputReminderID
     * @return
     */
    public Reminder getReminderByID(int inputReminderID){
        for (Reminder a : RemindersList){
            if (inputReminderID == a.getReminderID()){
                return a;
            }
        }
        return null;
    }

    /**
     * searches for a Part object using an ID passed as a parameter
     * @param inputPartID the ID of the desired part
     * @return the Part object obtained from the PartsList ArrayList
     */
    public Part getPartByID(int inputPartID){
        for (Part a : PartsList){
            if (inputPartID == a.getPartID()){
                return a;
            }
        }
        return null;
    }

    /**
     * finds all reminders associated with a vehicle, used for the tableView in the vehicleDetails screen
     * @param vehicleID the ID used to identify the vehicle that the reminders belong to
     * @return an ArrayList of all reminders that belong to the specified vehicle
     */
    public ArrayList<Reminder> getVehicleRemindersList (int vehicleID){
        ArrayList<Reminder> list = new ArrayList<>();
        for (Reminder a : RemindersList){
            if (a.getVehicleID() == vehicleID){
                list.add(a);
            }
        }
        return list;
    }

    /**
     * finds all Part objects associated with a specified reminder
     * @param reminderID the ID used to identify the Reminder object, which is the owner of the parts returned by this method
     * @return an ArrayList of all specified Part objects
     */
    public ArrayList<Part> getReminderPartsList (int reminderID){
        ArrayList<Part> list = new ArrayList<>();
        for (Part a : PartsList){
            if (a.getReminderID() == reminderID){
                list.add(a);
            }
        }
        return list;
    }


    /**
     * registers new vehicle and saves object to file
     * @param make
     * @param model
     * @param color
     * @param mileage
     * @param MPG
     * @param avgMPG
     */
    public void addVehicle(String make, String model, String color, int mileage, double MPG, double avgMPG){
        int ID = generateID();
        Vehicle V = new Vehicle(make, model, color, mileage, MPG, avgMPG, ID);
        VehiclesList.add(V);
        saveVehiclesToFile();
    }

    /**
     * registers new reminder and saves object to file
     * @param reminderName
     * @param dueDate
     * @param location
     * @param vehicleID
     */
    public void addReminder(String reminderName, String dueDate, String location, int vehicleID) {
    // remember the vehicleID must be appropriately passed/assigned, but reminderID will be generated
        Reminder R = new Reminder(reminderName, dueDate, location, vehicleID, generateID());
        RemindersList.add(R);
        saveRemindersToFile();
    }

    /**
     * registers a new part and saves to file
     * @param partName passed from AddPartController
     * @param reminderID uses the currReminderID static variable to keep track of which reminder
     *                   this part should be assigned to
     */
    public void addPart(String partName, int reminderID){
        int partID = generateID();
        Part P = new Part(partName, reminderID, partID);
        PartsList.add(P);
        savePartsToFile();
    }
    /**
     * Chris method: removes the vehicle AND all associated reminders AND all associated parts, saves to file.
     * @param vehicleID
     * @return
     */
    public boolean deleteVehicle(int vehicleID){
        boolean vehicleRemoved = false;
        ArrayList<Integer> reminderIDs = new ArrayList<>();

        for (Reminder a : RemindersList){
            if (a.getVehicleID() == vehicleID){
                reminderIDs.add(a.getReminderID());
            }
        }
        for (int i = RemindersList.size() - 1; i >= 0; i--){
            if (RemindersList.get(i).getVehicleID() == vehicleID){
                RemindersList.remove(i);
            }
        }
        for (int i = PartsList.size() - 1; i >= 0; i--){
            if (reminderIDs.contains(PartsList.get(i).getReminderID())){
                PartsList.remove(i);
            }
        }
        for (int i = 0; i < VehiclesList.size(); i++){
            if (VehiclesList.get(i).getID() == vehicleID){
                VehiclesList.remove(i);
                vehicleRemoved = true;
                break;
            }
        }
        if (vehicleRemoved){
            saveVehiclesToFile();
            saveRemindersToFile();
            savePartsToFile();
        }
        return vehicleRemoved;
    }

    /**
     * Chris method: removes the passed reminder AND all associated parts, saves to file.
     * @param tempID
     * @return
     */
    public boolean deleteReminder(int tempID){
        boolean reminderRemoved = false;

        for (int i = 0; i < RemindersList.size(); i++){
            if (RemindersList.get(i).getReminderID() == tempID){
                RemindersList.remove(i);
                reminderRemoved = true;
                break;
            }
        }

        if (reminderRemoved){
            for (int i = PartsList.size() - 1; i >= 0; i--){
                if (PartsList.get(i).getReminderID() == tempID){
                    PartsList.remove(i);
                }
            }
            saveRemindersToFile();
            savePartsToFile();
        }
        return reminderRemoved;
    }
    public void deletePart(int partID) throws IOException {
        int deletingIndex = 0;
        for (int i = 0; i < PartsList.size(); i++){
            if (PartsList.get(i).getPartID() == partID){
                deletingIndex = i;
            }
        }
        PartsList.remove(deletingIndex);
        System.out.println("Part successfully deleted!");
        savePartsToFile();
    }




    /**
     * converts a vehicle object's attributes to a comma separated string in order to write information to a csv file
     * @param a
     * @return
     */
    private static String convertVehicleToLine(Vehicle a){
        String line = "";
        line += a.getMake();
        line += ",";
        line += a.getModel();
        line += ",";
        line += a.getColor();
        line += ",";
        line += a.getMileage();
        line += ",";
        line += a.getMPG();
        line += ",";
        line += a.getAvgMPG();
        line += ",";
        line += a.getID();

        return line;
    }

    /**
     * saves all the vehicle objects in the VehiclesList array to file
     */
    public void saveVehiclesToFile(){
        Path path = Paths.get("data/vehicles.csv");
        try {
            Files.delete(path);
            BufferedWriter writer = new BufferedWriter(new FileWriter("data/vehicles.csv", false));
            for (Vehicle a : VehiclesList) {
                String line = convertVehicleToLine(a);
                writer.write(line);
                writer.newLine();
            }
            writer.close();
        } catch (IOException e){
            System.out.println("Error occured saving vehicle to file: "+ e.getMessage());
        }
    }
    /**
     * turns a part's information into a comma-separated string to save to a csv file
     * @param a
     * @return
     */
    private String convertPartToLine(Part a){
        String line = "";
        line += a.getPartName();
        line += ",";
        line += a.getReminderID();
        line += ",";
        line += a.getPartID();

        return line;
    }

    /**
     * saves all of the parts currently in PartsList to file
     * @throws IOException
     */
    public void savePartsToFile(){
        try{
            BufferedWriter writer = new BufferedWriter(new FileWriter("data/parts.csv"));
            for (Part a : PartsList) {
                String line = convertPartToLine(a);
                writer.write(line);
                writer.newLine();
            }
            writer.close();

        }catch(IOException e){
            System.out.println("Error occured saving parts to file: " + e.getMessage());
        }
    }
    /**
     * turns a reminder object's information into a comma-separated string so that it can be saved to a csv file
     * @param a
     * @return
     */
    private String convertReminderToLine(Reminder a){
        String line = "";
        line += a.getReminderName();
        line += ",";
        line += a.getDueDate();
        line += ",";
        line += a.getLocation();
        line += ",";
        line += a.getVehicleID();
        line += ",";
        line += a.getReminderID();

        return line;
    }
    public ArrayList<Reminder> getRemindersList(){
        return RemindersList;
    }
    /**
     * saves all the object information in the RemindersList arrayList to file
     */
    public void saveRemindersToFile(){
        try{
            BufferedWriter writer = new BufferedWriter(new FileWriter("data/reminders.csv"));
            for (Reminder a : RemindersList) {
                String line = convertReminderToLine(a);
                writer.write(line);
                writer.newLine();
            }
            writer.close();
        }catch(IOException e){
            System.out.println("Error occured saving reminders to file: " + e.getMessage());
        }
    }

    /**
     * generates unique ID numbers for objects by checking if they have been used in any of the 3 object arrays
     * @return a unique id in the range 1-99999
     */
    public int generateID(){
        int ID = 0;
        String formattedID;
        boolean isReused = true;
        while (isReused){
            isReused = false;
            ID = rand.nextInt(99999)+1;
            for (Vehicle a : VehiclesList){
                if (a.getID() == ID){
                    isReused = true;
                }
            }
            for (Reminder b : RemindersList){
                if (b.getReminderID() == ID){
                    isReused = true;
                }
            }
            for (Part c : PartsList){
                if (c.getPartID() == ID){
                    isReused = true;
                }
            }
        }
        formattedID = String.format("%05d", ID);
        return Integer.parseInt(formattedID);
    }

}
