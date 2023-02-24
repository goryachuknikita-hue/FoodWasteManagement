package com.foodwastemanagement;


import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.text.BreakIterator;

import javax.xml.validation.Validator;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password;
    private ProgressBar progBar;
    private FirebaseAuth loginProfile;
    Button loginButton;
    DatabaseReference profileRestReference, profileOrgReference;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.editText);
        password = findViewById(R.id.editText2);
        progBar = findViewById(R.id.progressBar);
        loginButton = findViewById(R.id.profButton);

        loginProfile = FirebaseAuth.getInstance();

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String em = email.getText().toString();
                String pwd = password.getText().toString();

                if (em.isEmpty()) {
                    email.setError("Please enter your account's email address");
                    email.requestFocus();
                } else if (!Patterns.EMAIL_ADDRESS.matcher(em).matches()) {
                    Toast.makeText(LoginActivity.this, "Re-enter a correct address please", Toast.LENGTH_SHORT).show();
                    email.setError("Email is required");
                    email.requestFocus();
                } else if (pwd.isEmpty()) {
                    password.setError("Please enter your account's password");
                    password.requestFocus();
                } else if (!(em.isEmpty() && pwd.isEmpty())) {
                    progBar.setVisibility(View.VISIBLE);
                    logIn(em, pwd);
                }
            }
        });

    }

    private void logIn(String em, String pwd) {

        // Here we use signInWithEmailAndPassword, a function provided by firebase authentication to sign in users based on their user Id
        // and email that is stored in firebase authentictaion when restaurant/organisation registers.
        loginProfile.signInWithEmailAndPassword(em, pwd).addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {

                    String uid = task.getResult().getUser().getUid();
                    profileRestReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Registered Restaurants");
                    profileOrgReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Registered Organisations");

                    // Here, we get the instance of both the registered users and restaurant.
                    // The value event listener is set on the database reference for a restaurant with its child node being the user id
                    // The valueEventListener searches for the value of the user id in the child node in the registered restaurants data
                    // If its found, its a restaurant so load up the restaurant side of the app, if not its an organisation
                    DatabaseReference uidRefRest = profileRestReference.child(uid);
                    ValueEventListener eventListener = new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if(snapshot.exists())
                            {
                                Toast.makeText(LoginActivity.this, "You have successfully logged in", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, ProfileActivity.class);
                                startActivity(intent);
                            }
                            else if(!snapshot.exists())
                            {
                                Toast.makeText(LoginActivity.this, "You have successfully logged in", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(LoginActivity.this, OrganisationProfileActivity.class);
                                startActivity(intent);
                            }
                            else
                            {
                                Toast.makeText(LoginActivity.this, "Could Not Find Your Account", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    };
                    uidRefRest.addListenerForSingleValueEvent(eventListener);
                }
                else {
                    Toast.makeText(LoginActivity.this, "Email or Password may be incorrect or account doesn't exsist. Try again.", Toast.LENGTH_SHORT).show();
                }
                progBar.setVisibility(View.GONE);
            }
        });
    }
}