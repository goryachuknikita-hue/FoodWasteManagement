package com.foodwastemanagement;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import io.reactivex.rxjava3.annotations.NonNull;

// This java class defines the order view holder for the recyclerview.
// It defines where and what will be shown in the recycler view for each different individual item

public class OrderViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

    public TextView pName, orgName, orgPhone;
    public ProductClickListener listener;

    public OrderViewHolder(@NonNull View itemView)
    {
        super(itemView);

        pName = (TextView) itemView.findViewById(R.id.prodname);
        orgName = (TextView) itemView.findViewById(R.id.orgname);
        orgPhone = (TextView) itemView.findViewById(R.id.orgphone);

    }

    // These define the actions of clicking on the view holder
    public void setItemClickListener(ProductClickListener listener)
    {
        this.listener = listener;
    }

    @Override
    public void onClick(View v)
    {
        listener.onClick(v, getAdapterPosition(),false);
    }
}
