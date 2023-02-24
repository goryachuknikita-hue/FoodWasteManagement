package com.foodwastemanagement;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

// This activity defines the categories that the restaurant can pick and when clicked on, passes it via
// intent.putExtra into the addProduct activity to save the category of the product in the database

public class CategoryActivity extends AppCompatActivity {

    private TextView veg, fruit, diary, starch, pulses, seafood, meat, vegetarian, vegan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        veg = (TextView) findViewById(R.id.clickVegetables);
        fruit = (TextView) findViewById(R.id.clickFruits);
        diary = (TextView) findViewById(R.id.clickDiary);
        starch = (TextView) findViewById(R.id.clickStarch);
        pulses = (TextView) findViewById(R.id.clickPulses);
        seafood = (TextView) findViewById(R.id.clickSeafood);
        meat = (TextView) findViewById(R.id.clickMeat);
        vegetarian = (TextView) findViewById(R.id.clickVegetarian);
        vegan = (TextView) findViewById(R.id.clickVegan);

        veg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "veg");
                startActivity(intent);
            }
        });

        fruit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "fruit");
                startActivity(intent);
            }
        });

        diary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "diary");
                startActivity(intent);
            }
        });

        starch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "starch");
                startActivity(intent);
            }
        });

        pulses.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "pulses");
                startActivity(intent);
            }
        });

        seafood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "seafood");
                startActivity(intent);
            }
        });

        meat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "meat");
                startActivity(intent);
            }
        });

        vegetarian.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "vegetarian");
                startActivity(intent);
            }
        });

        vegan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                Intent intent = new Intent(CategoryActivity.this, AddProduct.class);
                intent.putExtra("category", "vegan");
                startActivity(intent);
            }
        });

    }
}