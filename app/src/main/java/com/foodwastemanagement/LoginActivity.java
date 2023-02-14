package com.foodwastemanagement;


import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;


import java.text.BreakIterator;

public class LoginActivity extends AppCompatActivity {

    private EditText email, password;
    private ProgressBar progBar;
    private FirebaseAuth loginProfile;
    Button loginButton;
    Spinner spinner;

    protected void onCreate2(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        password=(EditText)findViewById(R.id.editText2);
        email=(EditText)findViewById(R.id.editText);
        loginButton=(Button)findViewById(R.id.profButton);
        spinner=(Spinner)findViewById(R.id.spinner);
        ArrayAdapter <CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.usertype, androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String item= spinner.getSelectedItem().toString();
                BreakIterator editText2 = null;
                if(this.getText().toString().equals("admin") && editText2.getText().toString().equals("admin") && item.equals("admin")){
                    Intent intent = new Intent(LoginActivity.this, admin.class);
                    startActivity(intent);
                }else if(this.getText().toString().equals("admin") && editText2.getText().toString().equals("admin") && item.equals("user")) {
                    Intent intent = new Intent(LoginActivity.this, admin.class);
                    startActivity(intent);
                }else{
                    Toast.makeText(getApplicationContext(), "Error", Toast.LENGTH_LONG).show();
                }
            }

            private Object getText() {
            return null;
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.editText);
        password = findViewById(R.id.editText2);
        progBar = findViewById(R.id.progressBar);
        loginButton = findViewById(R.id.profButton);

        loginProfile = FirebaseAuth.getInstance();

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String em = email.getText().toString();
                String pwd = password.getText().toString();

                if(em.isEmpty())
                {
                    email.setError("Please enter your account's email address");
                    email.requestFocus();
                }
                else if (!Patterns.EMAIL_ADDRESS.matcher(em).matches())
                {
                    Toast.makeText(LoginActivity.this, "Re-enter a correct address please", Toast.LENGTH_SHORT).show();
                    email.setError("Email is required");
                    email.requestFocus();
                }
                else if(pwd.isEmpty())
                {
                    password.setError("Please enter your account's password");
                    password.requestFocus();
                }
                else if(!(em.isEmpty() && pwd.isEmpty()))
                {
                    progBar.setVisibility(View.VISIBLE);
                    logIn(em, pwd);
                }
            }
        });

    }

    private void logIn(String em, String pwd)
    {
        loginProfile.signInWithEmailAndPassword(em, pwd).addOnCompleteListener(LoginActivity.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful())
                {
                    Toast.makeText(LoginActivity.this, "You have successfully logged in", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(LoginActivity.this, ProfileActivity.class);
                    startActivity(intent);
                }
                else
                {
                    Toast.makeText(LoginActivity.this, "Email or Password may be incorrect or account doesn't exsist. Try again.", Toast.LENGTH_SHORT).show();
                }
                progBar.setVisibility(View.GONE);
            }
        });
    }
}