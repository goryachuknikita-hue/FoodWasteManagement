package com.foodwastemanagement;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.squareup.picasso.Picasso;

public class ProductAdapter extends FirebaseRecyclerAdapter<ProductModelForDisplaying,ProductAdapter.theViewHolder>
{
    /**
     * Initialize a {@link RecyclerView.Adapter} that listens to a Firebase query. See
     * {@link FirebaseRecyclerOptions} for configuration options.
     *
     * @param options
     */
    public ProductAdapter(@NonNull FirebaseRecyclerOptions<ProductModelForDisplaying> options) {
        super(options);
    }

    @Override
    protected void onBindViewHolder(@NonNull theViewHolder holder, int position, @NonNull ProductModelForDisplaying model)
    {
        Picasso.get().load(model.getImage()).into(holder.image);
        holder.title.setText(model.getTitle());
        holder.details.setText(model.getDetails());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    @NonNull
    @Override
    public theViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        // This initiate the contents of an xml layout, here the layout for displaying one product,
        // builds the view object based on the xml file.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.individual_product_view,parent,false);
        return new theViewHolder(view);
    }

    class theViewHolder extends RecyclerView.ViewHolder
    {
        TextView title, details;
        ImageView image;


        public theViewHolder(@NonNull View itemView) {
            super(itemView);

            image = (ImageView) itemView.findViewById(R.id.product_image);
            title = (TextView) itemView.findViewById(R.id.product_name);
            details = (TextView) itemView.findViewById(R.id.product_desc);

        }
    };
}
