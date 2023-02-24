package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

public class AddProduct extends AppCompatActivity {

    private String category, imageUrl, productID, restName;
    ImageView productImage;
    private EditText productName, productDesc, productPorstions, pickUp, availableTime;
    private Button addProductButton;
    private final int REQ_CODE = 1000;
    private StorageReference refForProductImage;
    private Uri productImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        // retrieve the category from the previous message into this activity
        category = getIntent().getExtras().get("category").toString();
        refForProductImage = FirebaseStorage.getInstance("gs://food-waste-management-a2f11.appspot.com/").getReference().child("Product Images");

        //Toast.makeText(this, category, Toast.LENGTH_SHORT).show();

        productImage = findViewById(R.id.productimage);
        productName = findViewById(R.id.productname);
        productDesc = findViewById(R.id.productdesc);
        productPorstions = findViewById(R.id.portions);
        pickUp = findViewById(R.id.pickup);
        availableTime = findViewById(R.id.time);
        addProductButton = findViewById(R.id.addproduct);
        productID = Long.toString(System.currentTimeMillis());

        // When the blank image is clicked, open the gallery, select the image and upload it to firebase storage
        // and database
        productImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent gallery = new Intent(Intent.ACTION_PICK);
                gallery.setData(MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(gallery, REQ_CODE);
            }
        });

        addProductButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = productName.getText().toString();
                String desc = productDesc.getText().toString();
                String portions = productPorstions.getText().toString();
                String collect = pickUp.getText().toString();
                String duration = availableTime.getText().toString();


                if(productImage == null)
                {
                    Toast.makeText(AddProduct.this, "Product Image is required", Toast.LENGTH_SHORT).show();
                }
                else if(TextUtils.isEmpty(name))
                {
                    Toast.makeText(AddProduct.this, "Please Enter Your Dishes Name", Toast.LENGTH_SHORT).show();
                }
                else if(TextUtils.isEmpty(desc))
                {
                    Toast.makeText(AddProduct.this, "Please Enter Your Dishes Name", Toast.LENGTH_SHORT).show();
                }
                else if(TextUtils.isEmpty(portions))
                {
                    Toast.makeText(AddProduct.this, "Please Enter The Amount Of Portions You Will Provide", Toast.LENGTH_SHORT).show();
                }
                else if(TextUtils.isEmpty(collect))
                {
                    Toast.makeText(AddProduct.this, "Please Enter The Location From Which A Organisation Can Collect The Ordered Product", Toast.LENGTH_SHORT).show();
                }
                else if(TextUtils.isEmpty(duration))
                {
                    Toast.makeText(AddProduct.this, "Please Enter How Long You Intend To Keep The Food Up For", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    StorageReference filePath = refForProductImage.child(productImageUri.getLastPathSegment());
                    final UploadTask storeProductImage = filePath.putFile(productImageUri);

                    storeProductImage.addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e)
                        {

                            Toast.makeText(AddProduct.this, "Failed to upload image", Toast.LENGTH_SHORT).show();
                        }

                        // This addOnsuccesslistener adds the product to firebase database and retrieves the image url via the
                        // Task<Uri> and passes it to the productDataIntoDatabase function along with ll the other entries that
                        // are to be saved in the products database
                    }).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot)
                        {
                            Toast.makeText(AddProduct.this, "Image Uploaded Successfully!!", Toast.LENGTH_SHORT).show();
                            Task<Uri> getLink = storeProductImage.continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                                @Override
                                public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception
                                {
                                    if (!task.isSuccessful())
                                    {
                                        throw task.getException();
                                    }

                                    imageUrl = filePath.getDownloadUrl().toString();
                                    return filePath.getDownloadUrl();
                                }
                            }).addOnCompleteListener(new OnCompleteListener<Uri>() {
                                @Override
                                public void onComplete(@NonNull Task<Uri> task)
                                {
                                    if(task.isSuccessful())
                                    {
                                        imageUrl = task.getResult().toString();
                                        Toast.makeText(AddProduct.this, "Got product image url", Toast.LENGTH_SHORT).show();
                                        productDataIntoDatabase(category, imageUrl, productID, name, desc, portions, collect, duration);
                                    }
                                }
                            });
                        }
                    });
                }

            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode==RESULT_OK && requestCode==REQ_CODE && data != null)
        {
            productImageUri = data.getData();
            productImage.setImageURI(productImageUri);
        }
    }

    private void productDataIntoDatabase(String category, String imageUrl, String productID, String name, String desc, String portions, String collect, String duration) {
        // Get current userId
        FirebaseAuth toGetUserId = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = toGetUserId.getCurrentUser();
        String userId = firebaseUser.getUid();
        DatabaseReference restaurantRef = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Restaurants");
        // Call the value event listener on the registered restaurants reference in firebase to retrieve the name of the restaurant
        // that is uploading this product to the database
        restaurantRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                // this retrieves the restaurants name from the title key in the data
                restName = snapshot.child(userId).child("title").getValue(String.class);
                //Log.d(TAG, "Restaurant: " + restName);

                // pass all the strings into the product database model and set the value of
                // each key in the model and set the child node to be productID
                ProductDatabase writeData = new ProductDatabase(userId, restName, category, imageUrl, productID, name, desc, portions, collect, duration);
                DatabaseReference productsReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Products");
                productsReference.child(productID).setValue(writeData).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if(!task.isSuccessful())
                        {
                            Toast.makeText(AddProduct.this, "Product addition failed", Toast.LENGTH_SHORT).show();
                        }
                        else
                        {
                            Intent i = new Intent(AddProduct.this, ProfileActivity.class);
                            Toast.makeText(AddProduct.this, "Product added successfully", Toast.LENGTH_SHORT).show();
                        }

                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}