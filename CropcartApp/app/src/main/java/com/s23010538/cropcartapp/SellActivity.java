package com.s23010538.cropcartapp;


import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.database.Cursor;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SellActivity extends AppCompatActivity {
    private EditText etItem, etSize, etArea;
    private Button btnAddOrder;
    private RecyclerView rvOrders;
    private OrderAdapter adapter;
    private List<Order> orderList;
    private SellDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sell);

        dbHelper = new SellDatabaseHelper(this);

        etItem = findViewById(R.id.etItem);
        etSize = findViewById(R.id.etSize);
        etArea = findViewById(R.id.etArea);
        btnAddOrder = findViewById(R.id.btnAddOrder);
        rvOrders = findViewById(R.id.rvOrders);

        orderList = new ArrayList<>();
        adapter = new OrderAdapter(orderList, this);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(adapter);

        btnAddOrder.setOnClickListener(v -> addOrder());

        loadOrders();
    }

    private void addOrder() {
        String item = etItem.getText().toString().trim();
        String size = etSize.getText().toString().trim();
        String area = etArea.getText().toString().trim();

        if (item.isEmpty() || size.isEmpty() || area.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.addOrder(item, size, area);
        if (id != -1) {
            orderList.add(0, new Order(id, item, size, area, "pending"));
            adapter.notifyItemInserted(0);
            rvOrders.smoothScrollToPosition(0);
            clearFields();
        } else {
            Toast.makeText(this, "Failed to add order", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadOrders() {
        orderList.clear();
        try (Cursor cursor = dbHelper.getAllOrders()) {
            if (cursor != null && cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(SellDatabaseHelper.COLUMN_ID);
                int itemIndex = cursor.getColumnIndex(SellDatabaseHelper.COLUMN_ITEM);
                int sizeIndex = cursor.getColumnIndex(SellDatabaseHelper.COLUMN_SIZE);
                int areaIndex = cursor.getColumnIndex(SellDatabaseHelper.COLUMN_AREA);
                int statusIndex = cursor.getColumnIndex(SellDatabaseHelper.COLUMN_STATUS);

                do {
                    // Check if columns exist in cursor
                    if (idIndex == -1 || itemIndex == -1 || sizeIndex == -1 ||
                            areaIndex == -1 || statusIndex == -1) {
                        throw new IllegalStateException("Missing columns in cursor");
                    }

                    long id = cursor.getLong(idIndex);
                    String item = cursor.getString(itemIndex);
                    String size = cursor.getString(sizeIndex);
                    String area = cursor.getString(areaIndex);
                    String status = cursor.getString(statusIndex);
                    orderList.add(new Order(id, item, size, area, status));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        adapter.notifyDataSetChanged();
    }

    private void clearFields() {
        etItem.setText("");
        etSize.setText("");
        etArea.setText("");
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }
}