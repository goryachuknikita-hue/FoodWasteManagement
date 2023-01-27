package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class RegisterActivity extends AppCompatActivity {
    EditText name, emailAddress, password, place;
    Button register;
    FirebaseAuth mFirebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialising firebase and getting all the parameters of the login page by their id
        mFirebaseAuth = FirebaseAuth.getInstance();
        name = findViewById(R.id.editTextTextPersonName5);
        emailAddress = findViewById(R.id.editTextTextEmailAddress2);
        password = findViewById(R.id.editTextTextPassword2);
        place = findViewById(R.id.editTextTextPersonName6);
        register = findViewById(R.id.button2);
        register.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {   // The action of clicking on the register button
                String n = name.getText().toString();
                String email = emailAddress.getText().toString();
                String pwd = password.getText().toString();
                String loc = place.getText().toString();
                if(n.isEmpty())
                {
                    name.setError("Please enter the name of your business");
                    name.requestFocus();
                }
                else if(email.isEmpty())
                {
                    emailAddress.setError("Please enter your email address");
                    emailAddress.requestFocus();
                }
                else if(pwd.isEmpty())
                {
                   password.setError("Please enter a password of your choice");
                   password.requestFocus();
                }
                else if(loc.isEmpty())
                {
                    place.setError("Enter the city/town where your business is located");
                    place.requestFocus();
                }
                // If the user has typed something into each parameter, create a new user
                else if(!(n.isEmpty() && email.isEmpty() && pwd.isEmpty() && loc.isEmpty()))
                {
                    mFirebaseAuth.createUserWithEmailAndPassword(email, pwd).addOnCompleteListener(
                            RegisterActivity.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if(!task.isSuccessful())
                                    {
                                        Toast.makeText(RegisterActivity.this, "Registration unsuccessful, try again", Toast.LENGTH_SHORT).show();
                                    }
                                    // The code to move from the registration page to the next if successful
                                    else
                                    {
                                        startActivity(new Intent(RegisterActivity.this,AfterRegistration.class));
                                    }
                                }
                            });
                }
                else
                {
                    Toast.makeText(RegisterActivity.this, "Error Occurred", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}