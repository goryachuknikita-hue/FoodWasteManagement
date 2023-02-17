package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.database.FirebaseListAdapter;
import com.firebase.ui.database.FirebaseListOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    TextView name, email, phone, city, cuisine, pickup, description;
    String dataName, dataEmail, dataPhone, dataCity, dataCuisine, dataPickup, dataDescription;
    ImageView profileImage;
    FirebaseAuth auth;
    private ListView listView;
    FirebaseListAdapter adapter;
    Button donate;
    String prodId = "", prodName = "", orgName = "", orgPhone = "", orderProdId = "";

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

        listView = (ListView) findViewById(R.id.orderListView);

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

                        DatabaseReference productsReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Products");
                        Query checkProdId = productsReference.orderByChild("uID").equalTo(userId);
                        checkProdId.addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot)
                            {
                                if(snapshot.exists())
                                {
                                    for(DataSnapshot ds : snapshot.getChildren())
                                    {
                                       prodId = ds.child("prodId").getValue(String.class);
                                       //Log.d(TAG, "prodId: " + prodId);
                                       DatabaseReference ordersReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Orders");
                                       Query checkProdIdOrder = ordersReference.orderByChild("prodId").equalTo(prodId);
                                       checkProdIdOrder.addListenerForSingleValueEvent(new ValueEventListener() {
                                           @Override
                                           public void onDataChange(@NonNull DataSnapshot snapshot)
                                           {
                                               if(snapshot.exists())
                                               {
                                                   for(DataSnapshot ds: snapshot.getChildren())
                                                   {
                                                       FirebaseListOptions<OrderDataIntoDatabase> options = new FirebaseListOptions.Builder<OrderDataIntoDatabase>()
                                                               .setLayout(R.layout.order_info)
                                                               .setQuery(ordersReference,OrderDataIntoDatabase.class)
                                                               .build();
                                                       adapter = new FirebaseListAdapter(options)
                                                       {

                                                           @Override
                                                           protected void populateView(@NonNull View v, @NonNull Object model, int position) {
                                                               TextView prodname = v.findViewById(R.id.prodname);
                                                               TextView orgname = v.findViewById(R.id.orgname);
                                                               TextView orgphone = v.findViewById(R.id.orgphone);
                                                               Button orderDone = v.findViewById(R.id.orderDone);

                                                               OrderDataIntoDatabase order = (OrderDataIntoDatabase) model;
                                                               prodname.setText("Product name: " + order.getProdName().toString());
                                                               orgname.setText("Ordered by: " + order.getOrgName().toString());
                                                               orgphone.setText("Phone Number: " + order.getOrgPhone().toString());

                                                               orderDone.setOnClickListener(new View.OnClickListener() {
                                                                   @Override
                                                                   public void onClick(View v)
                                                                   {
                                                                       deleteOrderFromDatabase(prodId);
                                                                   }
                                                               });

                                                           }
                                                       };
                                                       listView.setAdapter(adapter);
                                                       adapter.startListening();

                                                       /*orderProdId = ds.child("prodId").getValue(String.class);
                                                       prodName = ds.child("prodName").getValue(String.class);
                                                       orgName = ds.child("orgName").getValue(String.class);
                                                       orgPhone = ds.child("orgPhone").getValue(String.class);
                                                       Log.d(TAG, "orderProdId: " + orderProdId);
                                                       Log.d(TAG, "prodName: " + prodName);
                                                       Log.d(TAG, "orgName: " + orgName);
                                                       Log.d(TAG, "orgPhone: " + orgPhone);*/
                                                   }
                                               }

                                           }

                                           @Override
                                           public void onCancelled(@NonNull DatabaseError error) {
                                               Toast.makeText(ProfileActivity.this, "Order Not Found", Toast.LENGTH_SHORT).show();
                                           }
                                       });
                                    }

                                }
                            }


                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                Toast.makeText(ProfileActivity.this, "Product Not Found", Toast.LENGTH_SHORT).show();
                            }
                        });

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

    private void deleteOrderFromDatabase(String prodId)
    {
        DatabaseReference refForDelete = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Orders");
        Query checkProdIdForDel = refForDelete.orderByChild("prodId").equalTo(prodId);

        checkProdIdForDel.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot ds: snapshot.getChildren())
                {
                    ds.getRef().removeValue();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        DatabaseReference refForDeleteProd = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Products");
        refForDeleteProd.child(prodId).removeValue();
    }
}