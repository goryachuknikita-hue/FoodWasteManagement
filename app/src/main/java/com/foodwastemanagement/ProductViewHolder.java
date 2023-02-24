package com.foodwastemanagement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.squareup.picasso.Picasso;

public class ProductViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener
{
    public TextView name, city, restName, prodName, portions, category;
    public ImageView imageView;
    public ProductClickListener listener;
    public Button deleteProduct;

    public ProductViewHolder(@NonNull View itemView) {
        super(itemView);

        imageView = (ImageView) itemView.findViewById(R.id.product_image);
        name = (TextView) itemView.findViewById(R.id.product_name);
        city = (TextView) itemView.findViewById(R.id.product_city);
        restName = (TextView) itemView.findViewById(R.id.rest_name);
        //category = (TextView) itemView.findViewById(R.id.foodCategory);

        prodName = (TextView) itemView.findViewById(R.id.pName);
        portions = (TextView) itemView.findViewById(R.id.amount);
        deleteProduct = (Button) itemView.findViewById(R.id.remove);


    }

    public void setItemClickListener(ProductClickListener listener)
    {
        this.listener = listener;
    }


    public void onClick(View view)
    {
        listener.onClick(view, getAdapterPosition(),false);
    }

}
