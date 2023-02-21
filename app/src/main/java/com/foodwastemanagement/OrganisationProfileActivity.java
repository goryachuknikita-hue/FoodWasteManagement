package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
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
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.util.UUID;

public class OrganisationProfileActivity extends AppCompatActivity {

    TextView name, email, phone, city, description;
    String dataName, dataEmail, dataPhone, dataCity, dataDescription, imageUrl;
    ImageView profileImage;
    private Uri prodUri;
    FirebaseAuth auth, getAuth;
    private StorageReference refForProfileImage;
    Button order;
    private final int REQ_CODE = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_organisation_profile);

        refForProfileImage = FirebaseStorage.getInstance("gs://food-waste-management-a2f11.appspot.com/").getReference().child("Profile Images");

        name = findViewById(R.id.textview1);
        email = findViewById(R.id.textview2);
        phone = findViewById(R.id.textview3);
        city = findViewById(R.id.textview4);
        description = findViewById(R.id.textview5);
        order = findViewById(R.id.donateButton);
        profileImage = (ImageView) findViewById(R.id.imageView2);

        profileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                chooseImageGallery();
            }
        });

        auth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = auth.getCurrentUser();

        if (firebaseUser == null) {
            Toast.makeText(OrganisationProfileActivity.this, "Organisation is not available or doesn't exist", Toast.LENGTH_LONG).show();
        }
        else
        {
            String userId = firebaseUser.getUid();

            // This will go to the reference or list of registered organisations in the database
            DatabaseReference userReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Organisations");
            // The child will be the unique ID's of each organisation and where the data for each organisation is stored so need to extract data from there
            userReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    EnterOrganisationData getData = snapshot.getValue(EnterOrganisationData.class);
                    if(getData != null)
                    {
                        dataName = getData.title;
                        dataEmail = firebaseUser.getEmail();
                        dataPhone = getData.phone;
                        dataCity = getData.location;
                        dataDescription = getData.description;

                        Picasso.get().load(getData.getProfileImage()).into(profileImage);
                        name.setText(dataName);
                        email.setText(dataEmail);
                        phone.setText(dataPhone);
                        city.setText(dataCity);
                        description.setText(dataDescription);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(OrganisationProfileActivity.this, "Organisation may no longer exist", Toast.LENGTH_LONG).show();
                }
            });
        }

        order.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(OrganisationProfileActivity.this, ProductPageActivity.class));
            }
        });
    }

    private void chooseImageGallery()
    {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, REQ_CODE);
    }

    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode==RESULT_OK && requestCode==REQ_CODE && data != null)
        {
            prodUri = data.getData();
            profileImage.setImageURI(prodUri);
            uploadImage();
        }
    }

    private void uploadImage()
    {
        final ProgressDialog progBox = new ProgressDialog(this);
        progBox.setTitle("Setting Profile Image.");
        progBox.show();

        final String randomKey = UUID.randomUUID().toString();
        StorageReference filePath = refForProfileImage.child(randomKey);
        final UploadTask storeProfileImage = filePath.putFile(prodUri);
        storeProfileImage.addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot)
            {
                progBox.dismiss();
                Toast.makeText(OrganisationProfileActivity.this, "Image Successfully Uploaded", Toast.LENGTH_SHORT).show();
                Task<Uri> getLink = storeProfileImage.continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                    @Override
                    public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception
                    {
                        if(!task.isSuccessful())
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
                        imageUrl = task.getResult().toString();
                        Toast.makeText(OrganisationProfileActivity.this, "Got product image url", Toast.LENGTH_SHORT).show();
                        DatabaseReference restaurantData;
                        restaurantData = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Organisations");
                        getAuth = FirebaseAuth.getInstance();
                        FirebaseUser firebaseUser = getAuth.getCurrentUser();
                        restaurantData.child(firebaseUser.getUid()).child("profileImage").setValue(imageUrl);
                    }
                });
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                progBox.dismiss();
                Toast.makeText(OrganisationProfileActivity.this, "Failed to upload", Toast.LENGTH_SHORT).show();
            }
        }).addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onProgress(@NonNull UploadTask.TaskSnapshot snapshot)
            {
                double percentage = (100 * snapshot.getBytesTransferred() / snapshot.getTotalByteCount());
                progBox.setMessage("Done: " + (int) percentage + "%");
            }
        });
    }


}