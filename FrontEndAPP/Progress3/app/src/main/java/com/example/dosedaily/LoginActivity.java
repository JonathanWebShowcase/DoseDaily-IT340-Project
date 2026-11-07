package com.example.dosedaily;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class LoginActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        et1 = findViewById(R.id.usernameInput);
        et2 = findViewById(R.id.passInput);
    }

    //EXAMPLES TO BE DELETED LATER
    public class Account {
        String username;
        String password;
        String accountType;
        int id;

        public Account(String username, String password, String accountType, int id) {
            this.username = username;
            this.password = password;
            this.accountType = accountType;
            this.id = id;
        }
    }
    Account userOne = new Account("jason", "qwerty", "patient",1);
    Account userTwo = new Account("bongus", "qwerty", "caregiver",2);


    //EXMAPLES TO BE DELETED LATER

    //Grab references to the Edit Text widgets of the login page
    EditText et1;
    EditText et2;

    //login method called to view
    public void loginAttemptPage(View view){
        System.out.println("Called big function");

        //grab the actual string values from the widgets that client inputed
        String usernameInput = et1.getText().toString();
        String passwordInput = et2.getText().toString();

        //EXAMPLE TO BE DELETED LATER
        //check if the user input matches the correct data
        boolean suck = false;
        String type = "hello";

        //check for username
        if(usernameInput.equals(userOne.username) || usernameInput.equals(userTwo.username)){
            //check for account type
            System.out.println("found account");
            if(usernameInput.equals(userOne.username)){
                type = userOne.accountType;
                System.out.println("set account type");
            }
            if(usernameInput.equals(userTwo.username)) {
                type = userTwo.accountType;
            }
            System.out.println("password at this point" + passwordInput );
            System.out.println("userOne" + passwordInput );
            //check password
            if(passwordInput.equals(userOne.password) || passwordInput.equals(userTwo.password)){
                suck = true;
                System.out.println("passwrod found");
            }
        }

        //actually move the user to the right place
        if(suck){
            System.out.println("called moveActivities");
            moveActivities(type);
        }
        //EXAMPLE TO BE DELETED LATER
    }

    public void moveActivities(String type){
        //decide which activity to load
        if(type.equals("patient")){
            //make the intent to move to the patient home activity
            Intent patientLogin = new Intent(
                    LoginActivity.this,
                    HomePatient.class
            );

            startActivity(patientLogin);
        }
        if(type.equals("caregiver")){
            //make the intent to move to the patient home activity
            Intent caregiverLogin = new Intent(
                    LoginActivity.this,
                    HomeCaregiver.class
            );

            startActivity(caregiverLogin);
        }

    }
}