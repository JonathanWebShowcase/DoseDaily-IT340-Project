package customJava;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

//this is the method that will be the foundation of every conversation I have with the server
//Main responsiblity will be to make the HTTP request and return whatever is given

/* EXAMPLE USE

        //make new variable for API class I made
        apiHandler apiCall = new apiHandler();

        //make the call
        apiCall.makeServerCall("test.php", "GET", null, new apiHandler.ApiResponseHandler() {
                    @Override
                    public void onSuccess(JSONObject response) {
                        //here you put whatever you want for the success, I will be sending the JSON into databuilder class that will
                        generate client size data storage

                        System.out.println("SUCCESS RESPONSE: " + response);
                    }
                    @Override
                    public void onError(String error) {
                        System.out.println("API ERROR: " + error);

                    }
                }
        );

        FOR GET REQUESTS YOU NEED TO SPECIFY NULL
 */
public class apiHandler {
    //Variables for the thing

    //Base URL that points to the server, this will get changed alot depending on which network im using to test the server
    String BASE_URL = "http:/192.168.80.20:8080/";

    //This is the string that will be used to hold the request type as a string POST GET PUT DELETE
    String requestType;

    //we need this to be asynchronous function so we set up a background worker that wont freeze the app while the server responds
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    /*
    an interface in java defines a bundles of methods that makes a contract
    the contract is fulfilled when you run the method that needs it

    We use this on the activity we actually create an API Handler
    */
    //here we need an interface because fof the asynchronousse behavior of API calls
    public interface ApiResponseHandler{
        //method that gives us a skeleton for what happens when theres a success
        void onSuccess(JSONObject response);

        //method that gives us a skeleton for what happens when theres a error
        void onError(int responseCode, String error);

    }

    /*
        This section will deal with handling cookie responses. So java has a built in tool kit for handling
        cookie interactions with the server but we need to make sure it happens here

        Remember cookies are part of the whole HTTP communication process
        user sends something to server
        server creates session and stores the cookie
        user stores the cookie and sends it back with subsequent responses

        COOKIES ARE SEND AUTOMATICALLY WITH EVERY SUBSEQUENT REQUEST TO THE SERVER ONCE CAUGHT

     */

    //This will actually create the cookie manager object that will manage the HTTP cookie information
    //We need this to be static because we dont want every use of the apiHandler to create a brand new cookie manager
    private static CookieManager cookieObject = new CookieManager();
    //then we need to configure the cookie manager object
    static {
        //This tells JAVA which kinds of cookies it should accept. here it says cookies from the server that gave the request
        cookieObject.setCookiePolicy(
                CookiePolicy.ACCEPT_ORIGINAL_SERVER
        );

        //This tells JAVA that this cookieObject object should be the default cookie handler that JAVA uses
        //
        CookieHandler.setDefault(cookieObject);

    }


    //create method that handles the asynchronous executor and calls the method we built that makes the request
    public void makeServerCall(String endpoint, String requestType, JSONObject dataToSend, ApiResponseHandler handler){
        //this takes the necessary daa to feed into doTheRequest

        //this is the build in JAVA thing that tells java to not freeze the app while the server handles a response
        executor.execute(new Runnable() {
            @Override
            public void run() {
                //actually handle the API call with this method
                doTheRequest(endpoint, requestType, dataToSend, handler);
            }
        });

    }

    //Method that actually makes the request and handles the server response and sending
    public void doTheRequest(String endpoint, String requestType, JSONObject dataToSend, ApiResponseHandler handler ){
        /*
        endpoint is the final script you are pointing to
        RequestType is what ype of request Post, Get, Put, Delete
        callBack is a java thing for getting a server response

        This has to be an asynchronous function so we have to make this void so it doesnt freeze the computer while it waits for a reponse
        */




        //put it all inside a try catch to make the compiler happy and also handle any erros we might get while trying to build this out
        try {
        //1 SETTING UP REQUEST

            //begin with telling the script which URL to use with Java object AND the user input
            URL serverURL = new URL(BASE_URL + endpoint);

            //Once we get a URL we need to open up the connection with the URL using built in JAVA classes
            //this will establish the object we need for communicating with the URL object
            HttpURLConnection connection = (HttpURLConnection) serverURL.openConnection();

            //Then we establish the HTTP request type
            //requestType is the variable we gave the request we are putting in but its just a
            connection.setRequestMethod(requestType);


        //2 Setting up the body and header of the request

            //decide what type of request is being made (only POST and PUT needs a body)
            if(requestType.equals("POST") || requestType.equals("PUT")){
                /*
                JSON in Java

                JSONObject data = newJSONObject();

                data.put("userID",15);
                data.put("username","jason");

                you are manually shoving everything inside of there one by one
             */

                //tell java to send data through its output stream (the actual body of the HTTP message being sent)
                connection.setDoOutput(true);
                //set up the headers for the sent HTTP request (tells the server what kind of data is being sent, server has a similar line to expect JSON)
                connection.setRequestProperty("Content-Type", "application/json");

                //set up the actual JSON to the connection, opens a body to put information in
                OutputStream dataInBody = connection.getOutputStream();
                //write the actual information to the body
                dataInBody.write(
                        dataToSend.toString().getBytes(StandardCharsets.UTF_8)
                );
                //close the body
                dataInBody.close();
            }

        //3 NOW WE RECIEVE THE RESPONSE
            //get the code to check the connection
            int responseCode = connection.getResponseCode();
            System.out.println("from APIHANDLER HTTP STATUS: " + responseCode);
            //initialize the variable for the response
            InputStream serverResponse;
            //check response code
            if (responseCode >= 200 && responseCode < 300) {
                //set the variable to the contents of the response
                serverResponse = connection.getInputStream();
            } else {
                //get the error if there was one
                serverResponse = connection.getErrorStream();
            }


            //Java handles the input as byte data so we need to tunr it back into something we can use
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(serverResponse)
            );
            StringBuilder response = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {

                response.append(line);

            }

            reader.close();

            //Get the reponse and turn it into a JSON object we can work with
            JSONObject jsonResponse = new JSONObject(response.toString());

        //4 NOW WE NEED TO CHECK AND PARSE FOR ERRORS
            //here is where we will decide what method in the interface to use
            //These interfaces give us the ability to handle the error on the activity that we call this

            //again we are checking for the response code and seeing if its the acceptable range
            if (responseCode >= 200 && responseCode < 300) {
                //if the code succeded call the on success and feed it JSON
                handler.onSuccess(jsonResponse);
            } else {
                //else error handle
                handler.onError(responseCode, jsonResponse.optString("message"));
            }

            //end the connection
            connection.disconnect();


        } catch (Exception error){
            error.printStackTrace();
            //call the error handler we make above if theres an error beyond the code responses
            //we use -1 to signify the response was something beyond codes like malformed JSON or a JAVA error
            handler.onError(-1, error.toString());
        }

    }

}
