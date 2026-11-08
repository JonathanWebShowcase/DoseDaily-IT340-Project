package customJava;

import java.util.ArrayList;

/*
This is the class that will represent the 7 days of the week in 7 different arrays of objects

weeklySchedule patientSchedule = new weeklySchedule;
patientSchedule.monday.add ( new medicationModel(data goes here));

 */
public class weeklySchedule {
    //initiate ArrayLists which holds an array of objects
    public ArrayList<medicationPopulator> monday = new ArrayList<>();
    public ArrayList<medicationPopulator> tuesday = new ArrayList<>();
    public ArrayList<medicationPopulator> wednesday = new ArrayList<>();
    public ArrayList<medicationPopulator> thursday = new ArrayList<>();
    public ArrayList<medicationPopulator> friday = new ArrayList<>();
    public ArrayList<medicationPopulator> saturday = new ArrayList<>();
    public ArrayList<medicationPopulator> sunday = new ArrayList<>();
}
