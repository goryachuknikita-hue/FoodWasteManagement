package com.foodwastemanagement;

import static androidx.fragment.app.FragmentManager.TAG;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import com.firebase.ui.database.FirebaseListOptions;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

public class SearchActivity extends AppCompatActivity {
    private Button searchBtn;
    private EditText userInput;
    private RecyclerView searchRecycler;
    DatabaseReference productReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        userInput = findViewById(R.id.searchBarInput);
        searchBtn = findViewById(R.id.buttonSearch);
        searchRecycler = findViewById(R.id.recyclerSearch);
        searchRecycler.setLayoutManager(new LinearLayoutManager(SearchActivity.this));

        searchBtn.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("RestrictedApi")
            @Override
            public void onClick(View v)
            {
                   String searchForProducts = userInput.getText().toString();
                   Log.d(TAG, "onClick: " + searchForProducts);
                   searching(searchForProducts);
            }
        });

    }

    private void searching(String searchForProducts)
    {
        productReference = FirebaseDatabase.getInstance("https://food-waste-management-a2f11-default-rtdb.europe-west1.firebasedatabase.app/").getReference().child("Products");

        FirebaseRecyclerOptions<ProductDatabase> options = new FirebaseRecyclerOptions.Builder<ProductDatabase>()
                .setQuery(productReference.orderByChild("category").startAt(searchForProducts).endAt(searchForProducts), ProductDatabase.class)
                .build();

        FirebaseRecyclerAdapter<ProductDatabase, ProductViewHolder> adapter = new FirebaseRecyclerAdapter<ProductDatabase, ProductViewHolder>(options)
        {
            @Override
            protected void onBindViewHolder(@NonNull ProductViewHolder holder, int position, @NonNull ProductDatabase model)
            {
                Picasso.get().load(model.getImage()).into(holder.imageView);
                holder.name.setText(model.getTitle());
                holder.city.setText("Location: " + model.getPickUp());
                holder.restName.setText("From: " + model.getRestaurantName());



                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(SearchActivity.this, ProductInformationActivity.class);
                        intent.putExtra("prodId", model.getProdId());
                        startActivity(intent);
                    }
                });

                holder.restName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(SearchActivity.this, RestaurantProfileViewForOrgActivity.class);
                        intent.putExtra("uID", model.getuID());
                        startActivity(intent);
                    }
                });
            }

            @NonNull
            @Override
            public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.individual_product_view, parent, false);
                ProductViewHolder holder = new ProductViewHolder(view);
                return holder;
            }
        };
        searchRecycler.setAdapter(adapter);
        adapter.startListening();
    }
}