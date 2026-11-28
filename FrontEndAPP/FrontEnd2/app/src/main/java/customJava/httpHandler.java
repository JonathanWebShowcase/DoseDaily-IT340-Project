package customJava;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.Handshake;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import com.franmontiel.persistentcookiejar.PersistentCookieJar;
import com.franmontiel.persistentcookiejar.cache.SetCookieCache;
import com.franmontiel.persistentcookiejar.persistence.SharedPrefsCookiePersistor;


/*
====================================================================================================

                                    EXAMPLE USE


        httpHandler apiCall = new httpHandler(this);

        //make the call
        apiCall.makeServerCall("checkSession.php", "GET",null, new httpHandler.ApiResponseHandler() {
                    @Override
                    public void onSuccess(JSONObject response) {
                        System.out.println("=============SUCCESS - MainActivity OnCreate CheckSession=================");
                        System.out.println("SUCCESS RESPONSE: " + response);
                        //move user to their corresponding stuff by feeding in the proper server response
                        loggedUserMove(response);
                    }
                    @Override
                    public void onError(int errorCode, String error) {
                        System.out.println("=============ERROR - MainActivity OnCreate CheckSession=================");
                        System.out.println("API ERROR CODE: " + errorCode);
                        System.out.println("API ERROR: " + error);

                        if (errorCode == 401){
                            //keep user here as they arnt authenticated
                        }
                    }

                }
        );


===================================================================================================
 */


public class httpHandler {
/*
====================================================================================================
                                    HEADER
                       - sets up information needed for the functionality of this script
====================================================================================================
 */

//1) Set up the address we use for the request
        private static final String BASE_URL = "http://192.168.80.20:8080/";

//2) This tells the server that the body of the HTTP request will hold  JSON
        private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

//3) This is the engine of OkHTTP,
        // it will handle every HTTP request and response we send
        // we only ever want one because it will use up too many recourses and battery if we force more out of it
        private static volatile OkHttpClient httpEngine;

//4) A handler to send data back to the UI thread
        // Android Apps need to manage their threads carefully. an HTTP request is handled on a background thread
        // to not freeze the UI thread. So we need to specify a way to send the HTTP data back to the UI thread
        // Handlers are the bridge between threads so we can send data between them
        private static final Handler mainHandler = new Handler(Looper.getMainLooper());

//5) Define a reusable variable that we can use to clear the PersistentCookieJar when the user logs out
        private static PersistentCookieJar cookieJar;

//6) we need a chunk of code to ensure that we are only ever making ONE OkHttpClient, this will be done with a constructor
        public httpHandler(Context context){
            //checks if the OkHttpClient has already been created
            if (httpEngine == null){

                //synchronized ensures that only one OkHttpClient can be created if two places try to make it at the same time
                synchronized (httpHandler.class){
                    //this double check ensures saftey, once request A creates the instance request B will leave here
                    if(httpEngine == null){
                        //Creates the cookies storage object based on the library we imported from github
                        cookieJar = new PersistentCookieJar(
                            //this handles the cookies in RAM while the app is running
                            new SetCookieCache(),
                            //this will store the cookies onto sharesPreferences which is similar to LocalStorage
                            new SharedPrefsCookiePersistor(context.getApplicationContext())
                        );

                        //build out the OkHttp engine with the cookieJar we want to have persistant storage
                        httpEngine = new OkHttpClient.Builder()
                            .cookieJar(cookieJar)
                            .build();
                    }
                }
            }
        }

//7) Define the interface we will be using to handle success or error
         /*
            an interface in java defines a bundles of methods that makes a contract
            the contract is fulfilled when you run the method that needs it

            We use this on the activity we actually create an API Handler
        */
        public interface ApiResponseHandler{
            //method that gives us a skeleton for what happens when theres a success
            void onSuccess(JSONObject response);

            //method that gives us a skeleton for what happens when theres a error
            void onError(int responseCode, String error);

        }

//8) create a method that will allow us to clear the PersistantCookieJar contents from within this class
        public void clearCookies(){
            //check if its not empty
            if(cookieJar != null){
                //built in method in the class
                cookieJar.clear();
            }
        }

/*
====================================================================================================
                                    Processing
               - using the information above we are now able to make a proper HTTP request
====================================================================================================
 */

//1) Method for handling the actual request that we can use throught the app
        public void makeServerCall(String endpoint, String requestType, JSONObject dataToSend, ApiResponseHandler handler ) {
            //Build out the full string
            String URL = BASE_URL + endpoint;

            //build out the body of the HTTP request
            RequestBody body = null;

//2) Check if the requestType is POST which means we need to turn the JSON object into a JSON string
            if ("POST".equals(requestType)) {

                //initialize the variable
                String jsonString = "";

                //if we actually give the method data to send turn it into a string
                if (dataToSend != null) {
                    jsonString = dataToSend.toString();
                }

                //Turn the JSON string into an HTTP request body.
                body = RequestBody.create(JSON, jsonString);
            }

//3) Build out the HTTP request with the full URL we assembled
            //This is the object that will let us assemble the HTTP request using the pieces we give the script
            Request.Builder requestBuilder = new Request.Builder().url(URL);

//4) Based on what request is made decide which type of request it being made by OkHttp
            //These are automatically made by OkHTTP using .post or .get so we need to be specific

            if ("POST".equals(requestType)) {
                //POST sends the JSON body.
                requestBuilder.post(body);

            } else if ("GET".equals(requestType)) {
                //GET retrieves information.
                requestBuilder.get();
            } else {
                //Reject unsupported methods using our handler defined above
                handler.onError(-1, "Unsupported HTTP Method");
                return;
            }

            //finalize the request that is going to be made and attatch it to the variable
            Request request = requestBuilder.build();

//5) send the request asynchronously to avoid interfering with the other threads
            //.enqueue() is built in OkHttp method for sending request on background thread
            httpEngine.newCall(request).enqueue(new Callback() {
                /*
                       These two are already built into the OkHttp library so we will use them to call our own interfaces
                 */
//6) On client side error send the code -1 as well as the message from here onto our interface
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    // Send the error back to the main thread.
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            //We need to specify -1 to show that the request never made it to the server
                            handler.onError(-1, e.getMessage());
                        }
                    });
                }
//7) On Success we will get all the information needed to send into the onSuccess of our interface handler
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    //response will hold back all the HTTP information we will need so we need to look through it and grab whats important

//8) Free Up Network resources and initialize variables to hold the data we will need moving forward
                    try (Response responseToClose = response) {
                        //Set up an empty string to hold the response information we will be using
                        String responseText = "";

                        //Set up int that will hold the HTTP code we will feed into the interface we build
                        int code = response.code();

                        //check if the body of the request isnt null and then turn it into a string
                        if (response.body() != null) {
                            responseText = response.body().string();
                        }

                        //Set up empty JSON object to feed string into
                        JSONObject jsonResponse;

//9) Check if the response from the server is valid JSON if not throw an error
                        try {
                            //if the response string is empty make an empty JSON object to avoid errors
                            if (responseText.isEmpty()) {
                                jsonResponse = new JSONObject();
                            }
                            //else create the JSON object using the data we got from the server
                            else {
                                jsonResponse = new JSONObject(responseText);
                            }
                        } catch (Exception jsonException) {
                            //allows us to send out error back into the UI loop if the data returned is not JSON
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    handler.onError(code, "Invalid JSON response FROM SERVER");
                                }

                            });
                            //leave this code once an error is found
                            return;
                        }

//10) check if the response is within a valid HTTP code range
                        //this is the same as checking for 200 - 300 response code and returns a boolean of wether its good or not
                        if (response.isSuccessful() == false) {
                            //write out the error
                            final String errorMessage = "HTTP error: " + response.code();

                            //call the onError handler and feed it the information it needs
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    handler.onError(code, errorMessage);
                                }
                            });
                            return;
                        }

//11) On a successfull code return send the data back to the UI thread
                        //give the finalresponse variable the JSON we created above
                        final JSONObject finalResponse =
                                jsonResponse;

                        //feed data into the handler
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                handler.onSuccess(finalResponse);
                            }
                        });
                    } // try
                } // onResponse
            }); // enqueue
        } // makeServerCall
} // httpHandler
