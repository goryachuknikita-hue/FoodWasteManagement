package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class OrganisationProfileViewForRestActivity extends AppCompatActivity {

    String prodName = "";
    TextView name, email, phone, city, description;
    String dataName, dataEmail, dataPhone, dataCity, dataDescription, imageUrl;
    ImageView profileImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organisation_profile_view_for_rest);

        prodName = getIntent().getStringExtra("prodName");
        name = findViewById(R.id.textview1);
        email = findViewById(R.id.textview2);
        phone = findViewById(R.id.textview3);
        city = findViewById(R.id.textview4);
        description = findViewById(R.id.textview5);
        profileImage = (ImageView) findViewById(R.id.imageView2);

        DatabaseReference restaurantReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Registered Organisations");
        Query getOrder = restaurantReference.orderByChild("prodName").equalTo(prodName);
        getOrder.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                EnterOrganisationData getData = snapshot.getValue(EnterOrganisationData.class);
                if(getData != null)
                {
                    Picasso.get().load(getData.getProfileImage()).into(profileImage);
                    name.setText(getData.getTitle());
                    email.setText(getData.getEmail());
                    phone.setText(getData.getPhone());
                    city.setText(getData.getLocation());
                    description.setText(getData.getDescription());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }
}