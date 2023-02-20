package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class RestaurantProfileViewForOrgActivity extends AppCompatActivity {

    ImageView restImage;
    TextView restName, restEmail, restPhone, restCity, restPickUp, restCuisine, restDesc;
    String userId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_profile_view_for_org);


        userId = getIntent().getStringExtra("uID");
        restImage = (ImageView) findViewById(R.id.imageView1);
        restName = (TextView) findViewById(R.id.textview1);
        restEmail = (TextView) findViewById(R.id.textview2);
        restPhone = (TextView) findViewById(R.id.textview3);
        restCity = (TextView) findViewById(R.id.textview4);
        restPickUp = (TextView) findViewById(R.id.textview5);
        restCuisine = (TextView) findViewById(R.id.textview6);
        restDesc = (TextView) findViewById(R.id.textview7);
        //Log.d(TAG, "userId: " + userId);

        DatabaseReference restaurantReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Registered Restaurants");

        restaurantReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                EnterDataIntoDatabase getData = snapshot.getValue(EnterDataIntoDatabase.class);
                if(getData != null)
                {
                    Picasso.get().load(getData.getProfileImage()).into(restImage);
                    restName.setText(getData.getTitle());
                    restEmail.setText(getData.getEmail());
                    restPhone.setText(getData.getPhone());
                    restCity.setText(getData.getLocation());
                    restPickUp.setText(getData.getPickUp());
                    restCuisine.setText(getData.getFood());
                    restDesc.setText(getData.getDescription());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }
}