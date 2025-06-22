package com.s23010538.cropcartapp;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class Price extends AppCompatActivity {
    private EditText etVegetableName, etVegetablePrice;
    private Button btnAdd, btnUpdate;
    private LinearLayout llVegetableList;
    private PriceDatabaseHelper dbHelper;
    private int selectedVegetableId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_price);

        dbHelper = new PriceDatabaseHelper(this);

        etVegetableName = findViewById(R.id.etVegetableName);
        etVegetablePrice = findViewById(R.id.etVegetablePrice);
        btnAdd = findViewById(R.id.btnAdd);
        btnUpdate = findViewById(R.id.btnUpdate);
        llVegetableList = findViewById(R.id.llVegetableList);

        btnAdd.setOnClickListener(v -> addVegetable());
        btnUpdate.setOnClickListener(v -> updateVegetable());

        refreshVegetableList();
    }

    private void addVegetable() {
        String name = etVegetableName.getText().toString().trim();
        String priceStr = etVegetablePrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.addVegetable(name, price)) {
            Toast.makeText(this, "Vegetable added successfully", Toast.LENGTH_SHORT).show();
            clearFields();
            refreshVegetableList();
        } else {
            Toast.makeText(this, "Failed to add vegetable", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateVegetable() {
        if (selectedVegetableId == -1) {
            Toast.makeText(this, "No vegetable selected", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etVegetableName.getText().toString().trim();
        String priceStr = etVegetablePrice.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid price", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.updateVegetable(selectedVegetableId, name, price)) {
            Toast.makeText(this, "Vegetable updated successfully", Toast.LENGTH_SHORT).show();
            clearFields();
            refreshVegetableList();
            btnUpdate.setEnabled(false);
            btnAdd.setEnabled(true);
            selectedVegetableId = -1;
        } else {
            Toast.makeText(this, "Failed to update vegetable", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshVegetableList() {
        llVegetableList.removeAllViews();
        List<Vegetable> vegetables = dbHelper.getAllVegetables();

        if (vegetables.isEmpty()) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("No vegetables added today");
            tvEmpty.setTextSize(16);
            tvEmpty.setPadding(0, 16, 0, 16);
            llVegetableList.addView(tvEmpty);
            return;
        }

        for (Vegetable vegetable : vegetables) {
            View vegetableItem = getLayoutInflater().inflate(R.layout.vegetable, null);

            TextView tvName = vegetableItem.findViewById(R.id.tvName);
            TextView tvPrice = vegetableItem.findViewById(R.id.tvPrice);
            Button btnEdit = vegetableItem.findViewById(R.id.btnEdit);
            Button btnDelete = vegetableItem.findViewById(R.id.btnDelete);

            tvName.setText(vegetable.getName());
            tvPrice.setText(String.format("RS%.2f", vegetable.getPrice()));

            btnEdit.setOnClickListener(v -> {
                selectedVegetableId = vegetable.getId();
                etVegetableName.setText(vegetable.getName());
                etVegetablePrice.setText(String.valueOf(vegetable.getPrice()));
                btnUpdate.setEnabled(true);
                btnAdd.setEnabled(false);
            });

            btnDelete.setOnClickListener(v -> {
                if (dbHelper.deleteVegetable(vegetable.getId())) {
                    Toast.makeText(this, "Vegetable deleted", Toast.LENGTH_SHORT).show();
                    refreshVegetableList();
                    if (selectedVegetableId == vegetable.getId()) {
                        clearFields();
                        btnUpdate.setEnabled(false);
                        btnAdd.setEnabled(true);
                        selectedVegetableId = -1;
                    }
                } else {
                    Toast.makeText(this, "Failed to delete vegetable", Toast.LENGTH_SHORT).show();
                }
            });

            llVegetableList.addView(vegetableItem);
        }
    }

    private void clearFields() {
        etVegetableName.setText("");
        etVegetablePrice.setText("");

        TextView priceTest = findViewById(R.id.priceTest);
        priceTest.setOnClickListener(v -> {
            startActivity(new Intent(Price.this, MainActivity.class));
        });
    }
}
