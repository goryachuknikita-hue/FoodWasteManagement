package com.foodwastemanagement;

import static androidx.constraintlayout.helper.widget.MotionEffect.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.ktx.Firebase;
import com.squareup.picasso.Picasso;

public class  ProductPageActivity extends AppCompatActivity {

    DatabaseReference productReference;
    private RecyclerView recyclerView;
    private FirebaseAuth firebaseAuth;
    private Button searchButtonCategory, searchButtonLocation, searchButtonProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_page);

        searchButtonCategory = findViewById(R.id.searchButton);
        searchButtonLocation = findViewById(R.id.searchButtonLoc);
        searchButtonProduct = findViewById(R.id.searchButtonName);
        recyclerView = findViewById(R.id.recyclerProducts);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onStart() {
        super.onStart();

        firebaseAuth = FirebaseAuth.getInstance();
        productReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Products");
        productReference.child(firebaseAuth.getUid());

        // This is the whole recycler View for the products page with the productdatabase class being the model to set data into each view in the recyclerView
        // and the ProductviewHolder is the holder that defines the holder that will house all the data fetched by the adapter
        FirebaseRecyclerOptions<ProductDatabase> options = new FirebaseRecyclerOptions.Builder<ProductDatabase>().setQuery(productReference, ProductDatabase.class).build();

        FirebaseRecyclerAdapter<ProductDatabase, ProductViewHolder> adapter =
                new FirebaseRecyclerAdapter<ProductDatabase, ProductViewHolder>(options)
                {
                    @Override
                    protected void onBindViewHolder(@NonNull ProductViewHolder holder, int position, @NonNull ProductDatabase model)
                    {
                        Picasso.get().load(model.getImage()).into(holder.imageView);
                        holder.name.setText(model.getTitle());
                        holder.city.setText("Location: " + model.getPickUp());
                        holder.restName.setText("From: " + model.getRestaurantName());
                        //holder.status.setText("Status: " + model.getStatus());

                        // If the organisation clicks on the holder, show that products individual page
                        holder.itemView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(ProductPageActivity.this, ProductInformationActivity.class);
                                intent.putExtra("prodId", model.getProdId());
                                startActivity(intent);
                            }
                        });

                        // If the organisation clicks on the restaurant name in the holder, show the restaurants profile page

                        holder.restName.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(ProductPageActivity.this, RestaurantProfileViewForOrgActivity.class);
                                intent.putExtra("uID", model.getuID());
                                startActivity(intent);
                            }
                        });

                        searchButtonCategory.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(ProductPageActivity.this, SearchActivity.class);
                                startActivity(intent);
                            }
                        });

                        searchButtonLocation.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(ProductPageActivity.this, SearchActivityLocation.class);
                                startActivity(intent);
                            }
                        });

                        searchButtonProduct.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(ProductPageActivity.this, SearchActivityProduct.class);
                                startActivity(intent);
                            }
                        });

                    }

                    @NonNull
                    @Override
                    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
                    {
                        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.individual_product_view, parent, false);
                        ProductViewHolder holder = new ProductViewHolder(view);
                        return holder;
                    }
                };
        recyclerView.setAdapter(adapter);
        adapter.startListening();

    }
}
