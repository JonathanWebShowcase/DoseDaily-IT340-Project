package customJava;

//This is the class that models how individual medication data will look once you get it from the database.
//the JSON will be used to generate this structure for the patients medication

public class medicationModel {
    //Define the variables
    String medName;
    String medDoseNum;
    String medTiming;
    int medAdherance;

    //Build the constructor method that will be used to create instances of this class
    public medicationModel(String medName, String medDoseNum, String medTiming, int medAdherance){
        //using all the parameters from the constructor feed them into creating an object
        this.medName = medName;
        this.medDoseNum = medDoseNum;
        this.medTiming = medTiming;
        this.medAdherance = medAdherance;
    }
}
