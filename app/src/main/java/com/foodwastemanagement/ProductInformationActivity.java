package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.ktx.Firebase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import org.w3c.dom.Text;

public class ProductInformationActivity extends AppCompatActivity {

    ImageView prodImage;
    TextView prodName, prodDesc, prodPortions,prodPickUp, prodTime;
    Button orderButton;
    String pid = "";
    String name = "", title = "", phone = "";
    private FirebaseStorage mStorage;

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

        DatabaseReference productReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Products");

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

                    name = productData.getTitle();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        orderButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addOrderToDatabase(pid, name);
                //deleteProductData(pid, String.valueOf(prodImage));
            }
        });
    }

    private void addOrderToDatabase(String pid, String name)
    {
        DatabaseReference ordersReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Orders");
        //Log.d(TAG, "productId: " + pid);
        //Log.d(TAG, "prodName: " + name);
        FirebaseAuth mFirebaseAuth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = mFirebaseAuth.getCurrentUser();
        Log.d(TAG, "user: " + firebaseUser.getUid());

        DatabaseReference userReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Organisations");
        userReference.child(firebaseUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists())
                {
                    EnterOrganisationData organisationData = snapshot.getValue(EnterOrganisationData.class);
                    title = organisationData.getTitle();
                    phone = organisationData.getPhone();
                    OrderDataIntoDatabase writeData = new OrderDataIntoDatabase(pid, name, title, phone);
                    ordersReference.child(firebaseUser.getUid()).setValue(writeData).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if(task.isSuccessful())
                            {
                                Toast.makeText(ProductInformationActivity.this, "Order uploaded successfully", Toast.LENGTH_SHORT).show();
                            }
                            else
                            {
                                Toast.makeText(ProductInformationActivity.this, "Could not upload data successfully", Toast.LENGTH_SHORT).show();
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


   /* private void deleteProductData(String pid, String prodImage)
    {
        mStorage = FirebaseStorage.getInstance("gs://food-waste-management-a2f11.appspot.com/");
        DatabaseReference productsChildRef;
        productsChildRef = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Products");
        productsChildRef.child(pid).removeValue();
        StorageReference imageRef = mStorage.getReferenceFromUrl(prodImage);
        imageRef.delete();
    }*/
}