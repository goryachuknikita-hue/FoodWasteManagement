package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

public class ProductInformationActivity extends AppCompatActivity {

    ImageView prodImage;
    TextView prodName;
    TextView prodDesc;
    TextView prodPortions;
    TextView prodPickUp;
    TextView prodTime;
    String idUser;
    Button orderButton;
    String pid = "";
    String name = "", title = "", phone = "", url;
    private DatabaseReference productReference;
    private StorageReference referenceProdImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_information);

        pid = getIntent().getStringExtra("prodId");
        prodImage = (ImageView) findViewById(R.id.productimageinfo);
        prodName = (TextView) findViewById(R.id.productnameinfo);
        prodDesc = (TextView) findViewById(R.id.productdescinfo);
        prodPortions = (TextView) findViewById(R.id.productportioninfo);
        prodPickUp = (TextView) findViewById(R.id.productpickupinfo);
        prodTime = (TextView) findViewById(R.id.producttimeinfo);
        orderButton = (Button) findViewById(R.id.orderbutton);

        productReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Products");
        referenceProdImage = FirebaseStorage.getInstance("gs://food-waste-management-a2f11.appspot.com/").getReference("Product Images");

        // using the PorductDatabase class, set the text to each textView based on the pid bassed to the child()
        productReference.child(pid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                if(snapshot.exists())
                {
                    ProductDatabase productData = snapshot.getValue(ProductDatabase.class);

                    Picasso.get().load(productData.getImage()).into(prodImage);
                    prodName.setText(productData.getTitle());
                    prodDesc.setText(productData.getDetails());
                    prodPortions.setText(productData.getAmount());
                    prodPickUp.setText(productData.getPickUp());
                    prodTime.setText(productData.getTimeAvailable());
                    idUser = productData.getuID();


                    name = productData.getTitle();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        // When the order button is clicked, call the addOrderToDatabase function which adds the
        //details of the order to the order child in firebase
        orderButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                addOrderToDatabase(pid, name, idUser);
            }
        });
    }

    private void addOrderToDatabase(String pid, String name, String idUser)
    {
        // get the orders firebase reference, user id and a string with both of them combined which will be
        // the child node name of the order for this specific order
        DatabaseReference ordersReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Orders");
        //Log.d(TAG, "productId: " + pid);
        //Log.d(TAG, "prodName: " + name);
        FirebaseAuth mFirebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = mFirebaseAuth.getCurrentUser();
        String userId = firebaseUser.getUid();
        //Log.d(TAG, "user: " + firebaseUser.getUid());
        String id = name + firebaseUser.getUid();
        Log.d(TAG, "Unique Id" + id);

        DatabaseReference userReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Organisations");
        userReference.child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists())
                {
                    EnterOrganisationData organisationData = snapshot.getValue(EnterOrganisationData.class);
                    title = organisationData.getTitle();
                    phone = organisationData.getPhone();
                    OrderDataIntoDatabase writeData = new OrderDataIntoDatabase(pid, userId, idUser, name, title, phone);
                    ordersReference.child(id).setValue(writeData).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if(task.isSuccessful())
                            {
                                Toast.makeText(ProductInformationActivity.this, "Order uploaded successfully", Toast.LENGTH_SHORT).show();
                                removeFoodFromSystem(pid);

                            }
                            else
                            {
                                Toast.makeText(ProductInformationActivity.this, "Could not upload order successfully", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void removeFoodFromSystem(String pid)
    {
        productReference.child(pid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                url = snapshot.child("image").getValue().toString();
                StorageReference imageRef = referenceProdImage.getStorage().getReferenceFromUrl(url);
                imageRef.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused)
                    {
                           productReference.child(pid).removeValue();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }
}