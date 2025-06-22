package com.s23010538.cropcartapp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;



public class Goverment extends AppCompatActivity {
    private GovDatabaseHelper db;
    private LinearLayout alertsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goverment);

        db = new GovDatabaseHelper(this);
        alertsContainer = findViewById(R.id.alertsContainer);

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddDialog();
            }
        });

        refreshAlerts();
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Government Alert");
        builder.setIcon(R.drawable.ic_alert);

        final EditText input = new EditText(this);
        input.setHint("Enter your message");
        builder.setView(input);

        builder.setPositiveButton("Add", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String message = input.getText().toString().trim();
                if (!message.isEmpty()) {
                    long id = db.addAlert(message);
                    if (id > 0) {
                        Toast.makeText(Goverment.this, "Alert added", Toast.LENGTH_SHORT).show();
                        refreshAlerts();
                    }
                } else {
                    Toast.makeText(Goverment.this, "Please enter a message", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditDialog(final Alert alert) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Alert");
        builder.setIcon(R.drawable.ic_edit);

        final EditText input = new EditText(this);
        input.setText(alert.getMessage());
        builder.setView(input);

        builder.setPositiveButton("Update", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String message = input.getText().toString().trim();
                if (!message.isEmpty()) {
                    alert.setMessage(message);
                    db.updateAlert(alert);
                    refreshAlerts();
                } else {
                    Toast.makeText(Goverment.this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showDeleteConfirmation(final long id) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Alert")
                .setMessage("Are you sure you want to delete this alert?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteAlert(id);
                        refreshAlerts();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void refreshAlerts() {
        alertsContainer.removeAllViews();
        List<Alert> alerts = db.getAllAlerts();

        if (alerts.size() > 0) {
            for (final Alert alert : alerts) {
                View alertView = LayoutInflater.from(this).inflate(R.layout.alert_item, null);

                TextView tvMessage = alertView.findViewById(R.id.tvMessage);
                TextView tvTimestamp = alertView.findViewById(R.id.tvTimestamp);
                Button btnEdit = alertView.findViewById(R.id.btnEdit);
                Button btnDelete = alertView.findViewById(R.id.btnDelete);

                tvMessage.setText(alert.getMessage());
                tvTimestamp.setText(alert.getTimestamp());

                btnEdit.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showEditDialog(alert);
                    }
                });

                btnDelete.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showDeleteConfirmation(alert.getId());
                    }
                });

                alertsContainer.addView(alertView);
            }
        } else {
            TextView noAlerts = new TextView(this);
            noAlerts.setText("No alerts found. Add a new alert!");
            noAlerts.setTextSize(18);
            noAlerts.setPadding(20, 40, 20, 20);
            alertsContainer.addView(noAlerts);
        }
    }
}