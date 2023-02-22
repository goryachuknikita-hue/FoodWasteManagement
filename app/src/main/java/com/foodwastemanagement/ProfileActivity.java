package com.foodwastemanagement;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.firebase.ui.database.FirebaseListAdapter;
import com.firebase.ui.database.FirebaseListOptions;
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
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.util.List;
import java.util.UUID;

public class ProfileActivity extends AppCompatActivity {

    TextView name, email, phone, city, cuisine, pickup, description;
    String dataName, dataEmail, dataPhone, dataCity, dataCuisine, dataPickup, dataDescription, imageUrl;
    ImageView profileImage;
    private Uri prodUri;
    private StorageReference refForProfileImage;
    FirebaseAuth auth, getAuth;
    private ListView listViewOrders, listViewProducts;
    FirebaseListAdapter adapter;
    Button donate;
    private final int REQ_CODE = 1000;
    String prodId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        refForProfileImage = FirebaseStorage.getInstance("gs://food-waste-management-a2f11.appspot.com/").getReference().child("Profile Images");

        name = findViewById(R.id.textview1);
        email = findViewById(R.id.textview2);
        phone = findViewById(R.id.textview3);
        city = findViewById(R.id.textview4);
        cuisine = findViewById(R.id.textview5);
        pickup = findViewById(R.id.textview6);
        description = findViewById(R.id.textview7);
        donate = findViewById(R.id.donateButton);
        profileImage = (ImageView) findViewById(R.id.imageView1);

        listViewOrders = (ListView) findViewById(R.id.orderListView);
        listViewProducts = (ListView) findViewById(R.id.productsListView);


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

                        Picasso.get().load(getData.getProfileImage()).into(profileImage);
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
                                       fetchProducts(prodId);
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
                                                       listViewOrders.setAdapter(adapter);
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

    private void fetchProducts(String prodId)
    {
        DatabaseReference productsReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Products");
        FirebaseListOptions<ProductDatabase> options = new FirebaseListOptions.Builder<ProductDatabase>()
                .setLayout(R.layout.product_info_uploaded)
                .setQuery(productsReference, ProductDatabase.class)
                .build();
        adapter = new FirebaseListAdapter(options) {
            @Override
            protected void populateView(@NonNull View v, @NonNull Object model, int position)
            {
                TextView pName = v.findViewById(R.id.pName);
                TextView amount = v.findViewById(R.id.amount);
                Button remove = v.findViewById(R.id.remove);

                ProductDatabase product = (ProductDatabase) model;
                pName.setText("Product name: " + product.getTitle().toString());
                amount.setText("The amount of portions: " + product.getAmount().toString());

                remove.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v)
                    {
                        deleteOrderFromDatabase(prodId);
                    }
                });

            }
        };
        listViewProducts.setAdapter(adapter);
        adapter.startListening();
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
                Toast.makeText(ProfileActivity.this, "Image Successfully Uploaded", Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(ProfileActivity.this, "Got product image url", Toast.LENGTH_SHORT).show();
                        DatabaseReference restaurantData;
                        restaurantData = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference("Registered Restaurants");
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
                Toast.makeText(ProfileActivity.this, "Failed to upload", Toast.LENGTH_SHORT).show();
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