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

public class AfterRegistration extends AppCompatActivity {

    EditText name, emailAddress, password, phoneNumber, city, address, cuisine, description;
    Button profileButton;
    ProgressBar progBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_after_registration);

        name = findViewById(R.id.editText);
        emailAddress = findViewById(R.id.editText2);
        password = findViewById(R.id.editText3);
        phoneNumber = findViewById(R.id.editText4);
        city = findViewById(R.id.editText5);
        address = findViewById(R.id.editText6);
        cuisine = findViewById(R.id.editText7);
        description = findViewById(R.id.editText8);
        profileButton = findViewById(R.id.profButton);
        profileButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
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
                else
                {
                    makeProfAndLogIn(n, email, pWord, ponNum, c, addr, cuis, desc);
                }



            }
        });
    }

    private void makeProfAndLogIn(String n, String email, String pWord, String ponNum, String c, String addr, String cuis, String desc)
    {
        FirebaseAuth mFirebaseAuth = FirebaseAuth.getInstance();
        mFirebaseAuth.createUserWithEmailAndPassword(email, pWord).addOnCompleteListener(AfterRegistration.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task)
            {
                if(!task.isSuccessful())
                {
                    Toast.makeText(AfterRegistration.this, "Registration unsuccessful, try again", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    startActivity(new Intent(AfterRegistration.this,ProfileActivity.class));
                }
            }
        });

    }
}