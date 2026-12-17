package com.example.smartexpensetracker;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Locale;

public class SummaryActivity extends AppCompatActivity {

    private TextView tvFood, tvTransport, tvBills, tvShopping, tvEntertainment, tvOther;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvFood = findViewById(R.id.tvSummaryFood);
        tvTransport = findViewById(R.id.tvSummaryTransport);
        tvBills = findViewById(R.id.tvSummaryBills);
        tvShopping = findViewById(R.id.tvSummaryShopping);
        tvEntertainment = findViewById(R.id.tvSummaryEntertainment);
        tvOther = findViewById(R.id.tvSummaryOther);

        MaterialButton btnBack = findViewById(R.id.btnBackDashboard);
        btnBack.setOnClickListener(v -> finish());

        loadCategoryTotals();
    }

    private void loadCategoryTotals() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "default_user";

        db.collection("users").document(userId).collection("expenses")
                .get()
                .addOnSuccessListener(snapshots -> {
                    double food = 0, transport = 0, bills = 0, shopping = 0, entertainment = 0, other = 0;

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Expense expense = doc.toObject(Expense.class);
                        if (expense != null) {
                            switch (expense.getCategory()) {
                                case "Food & Dining":
                                    food += expense.getAmount();
                                    break;
                                case "Transport":
                                    transport += expense.getAmount();
                                    break;
                                case "Bills & Utilities":
                                    bills += expense.getAmount();
                                    break;
                                case "Shopping":
                                    shopping += expense.getAmount();
                                    break;
                                case "Entertainment":
                                    entertainment += expense.getAmount();
                                    break;
                                default:
                                    other += expense.getAmount();
                                    break;
                            }
                        }
                    }

                    tvFood.setText(String.format(Locale.getDefault(), "Food & Dining: KES %.2f", food));
                    tvTransport.setText(String.format(Locale.getDefault(), "Transport: KES %.2f", transport));
                    tvBills.setText(String.format(Locale.getDefault(), "Bills & Utilities: KES %.2f", bills));
                    tvShopping.setText(String.format(Locale.getDefault(), "Shopping: KES %.2f", shopping));
                    tvEntertainment.setText(String.format(Locale.getDefault(), "Entertainment: KES %.2f", entertainment));
                    tvOther.setText(String.format(Locale.getDefault(), "Other: KES %.2f", other));
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load summary", Toast.LENGTH_SHORT).show());
    }
}
