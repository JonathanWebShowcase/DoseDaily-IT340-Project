package customJava;

/*
This is the class that will hold user information
 */
public class userModel {
    //initiate variables
    String patientName;
    String sessionToken;

    //Constructor for an object of this class
    public userModel(String patientName, String sessionToken){
        this.patientName = patientName;
        this.sessionToken = sessionToken;
    }
}
