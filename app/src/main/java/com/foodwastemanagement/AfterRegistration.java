package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AfterRegistration extends AppCompatActivity {

    EditText name, emailAddress, password, phoneNumber, city, address, cuisine, description;
    Button profileButton;
    ProgressBar progBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_after_registration);

        //Setting the parameters to each editText in the xml for this file via its android:id
        name = findViewById(R.id.editText);
        emailAddress = findViewById(R.id.editText2);
        password = findViewById(R.id.editText3);
        phoneNumber = findViewById(R.id.editText4);
        city = findViewById(R.id.editText5);
        address = findViewById(R.id.editText6);
        cuisine = findViewById(R.id.editText7);
        description = findViewById(R.id.editText8);
        progBar = findViewById(R.id.progressBar);
        profileButton = findViewById(R.id.profButton);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // when the register button is clicked, fetch the data that the user entered into each editText
                String n = name.getText().toString();
                String email = emailAddress.getText().toString();
                String pWord = password.getText().toString();
                String ponNum = phoneNumber.getText().toString();
                String c = city.getText().toString();
                String addr = address.getText().toString();
                String cuis = cuisine.getText().toString();
                String desc = description.getText().toString();

                if(n.isEmpty())
                {
                    emailAddress.setError("Please enter your restaurant name");
                    emailAddress.requestFocus();
                }
                else if(email.isEmpty())
                {
                    emailAddress.setError("Please enter your email address");
                    emailAddress.requestFocus();
                }
                else if(pWord.isEmpty())
                {
                    emailAddress.setError("Please enter a password");
                    emailAddress.requestFocus();
                }
                else if(ponNum.isEmpty())
                {
                    emailAddress.setError("Please enter the restaurants phone number");
                    emailAddress.requestFocus();
                }
                else if(ponNum.length() != 10)
                {
                    phoneNumber.setError("Mobile Number should be 10 digits");
                    phoneNumber.requestFocus();
                }
                else if(c.isEmpty())
                {
                    emailAddress.setError("Please enter the restaurant's location");
                    emailAddress.requestFocus();
                }
                else if(addr.isEmpty())
                {
                    emailAddress.setError("Please enter a pickup location for the food");
                    emailAddress.requestFocus();
                }
                else if(cuis.isEmpty())
                {
                    emailAddress.setError("Please enter your restaurants cuisine/food offerings");
                    emailAddress.requestFocus();
                }
                else if(desc.isEmpty())
                {
                    emailAddress.setError("Please enter a description of your restaurant");
                    emailAddress.requestFocus();
                }
                // If the user has typed something into each parameter, create a new user in the function below
                else if(!(n.isEmpty() && email.isEmpty() && pWord.isEmpty() && ponNum.isEmpty() && c.isEmpty() && addr.isEmpty() && cuis.isEmpty() && desc.isEmpty()))
                {
                    //progBar.setVisibility(View.VISIBLE);
                    makeProfAndLogIn(n, email, pWord, ponNum, c, addr, cuis, desc);
                }
                else
                {
                    Toast.makeText(AfterRegistration.this, "Error Occurred", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void makeProfAndLogIn(String n, String email, String pWord, String ponNum, String c, String addr, String cuis, String desc)
    {
        // Used for authenticating the restaurants profile
        FirebaseAuth mFirebaseAuth = FirebaseAuth.getInstance();
        mFirebaseAuth.createUserWithEmailAndPassword(email, pWord).addOnCompleteListener(AfterRegistration.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task)
            {
                if(!task.isSuccessful())
                {
                    Toast.makeText(AfterRegistration.this, "Registration unsuccessful, try again 1", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    Toast.makeText(AfterRegistration.this, "Registration successful", Toast.LENGTH_SHORT).show();
                    FirebaseUser firebaseUser = mFirebaseAuth.getCurrentUser();

                    //Save the data of the restaurant into the the firebase database
                    EnterDataIntoDatabase writeData = new EnterDataIntoDatabase(n, email, ponNum, c, addr, cuis, desc);

                    // Enter the restaurants data into the firebase database
                    DatabaseReference userReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Restaurants");

                    userReference.child(firebaseUser.getUid()).setValue(writeData).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task)
                        {
                            if(!task.isSuccessful())
                            {
                                Toast.makeText(AfterRegistration.this, "Registration unsuccessful, try again 2", Toast.LENGTH_SHORT).show();
                            }
                            else
                            {
                                // Upon successful registration and profile creation, open the profile page
                                Intent intent = new Intent(AfterRegistration.this, ProfileActivity.class);
                                //This is used to prevent the user from returning back to the Registration page when pressing back button after registering
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            }
                        }
                    });
                }
                //progBar.setVisibility(View.GONE);
            }
        });

    }
}