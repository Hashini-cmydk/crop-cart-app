package com.s23010538.hashini;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import android.database.Cursor;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;



public class MainActivity extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private CheckBox rememberCheckBox;
    private DatabaseHelper databaseHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        rememberCheckBox = findViewById(R.id.rememberCheckBox);

        databaseHelper = new DatabaseHelper(this);


        checkRememberedCredentials();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



    }

    private void checkRememberedCredentials() {
        Cursor cursor = databaseHelper.getRememberedUser();
        if (cursor != null && cursor.moveToFirst()) {
            String email = cursor.getString(0);
            String password = cursor.getString(1);

            emailEditText.setText(email);
            passwordEditText.setText(password);
            rememberCheckBox.setChecked(true);

            cursor.close();
        }
    }
    public void onLoginClick(View view) {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        boolean remember = rememberCheckBox.isChecked();


        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        if (remember) {
            boolean isInserted = databaseHelper.addUser(email, password, true);
            if (!isInserted) {
                Toast.makeText(this, "Failed to save credentials", Toast.LENGTH_SHORT).show();
            }
        } else {
            databaseHelper.addUser("", "", false);
        }
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
        openMapActivity(view);
    }




    public void openMapActivity(View view){
        startActivity(new Intent(this,MapActivity.class));

    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }
}