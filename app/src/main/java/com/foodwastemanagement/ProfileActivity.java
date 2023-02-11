package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    TextView name, email, phone, city, cuisine, pickup, description;
    String dataName, dataEmail, dataPhone, dataCity, dataCuisine, dataPickup, dataDescription;
    ImageView profileImage;
    FirebaseAuth auth;

    Button donate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        name = findViewById(R.id.textview1);
        email = findViewById(R.id.textview2);
        phone = findViewById(R.id.textview3);
        city = findViewById(R.id.textview4);
        cuisine = findViewById(R.id.textview5);
        pickup = findViewById(R.id.textview6);
        description = findViewById(R.id.textview7);
        donate = findViewById(R.id.donateButton);

        auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();

        if (firebaseUser == null) {
            Toast.makeText(ProfileActivity.this, "Restaurants is not available or doesn't exist", Toast.LENGTH_LONG).show();
        }
        else
        {
            String userId = firebaseUser.getUid();

            // This will go to the reference or list of registered restaurants in the database
            DatabaseReference userReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Restaurants");
            // The child will be the unique ID's of each restaurant and where the data for each restaurant is stored so need to extract data from there
            userReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    EnterDataIntoDatabase getData = snapshot.getValue(EnterDataIntoDatabase.class);
                    if(getData != null)
                    {
                        dataName = getData.title;
                        dataEmail = firebaseUser.getEmail();
                        dataPhone = getData.phone;
                        dataCity = getData.location;
                        dataPickup = getData.pickUp;
                        dataCuisine= getData.food;
                        dataDescription = getData.description;

                        name.setText(dataName);
                        email.setText(dataEmail);
                        phone.setText(dataPhone);
                        city.setText(dataCity);
                        pickup.setText(dataPickup);
                        cuisine.setText(dataCuisine);
                        description.setText(dataDescription);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ProfileActivity.this, "Restaurant may no longer exist", Toast.LENGTH_LONG).show();
                }
            });
        }

        donate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileActivity.this, CategoryActivity.class));
            }
        });
    }
}