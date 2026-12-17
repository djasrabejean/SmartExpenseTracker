package com.example.smartexpensetracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Calendar;
import java.util.Locale;

public class AddEditExpenseActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etAmount, etDate;
    private Spinner spinnerCategory;
    private MaterialButton btnSave;
    private TextView tvFormTitle;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String expenseId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvFormTitle = findViewById(R.id.tvFormTitle);
        etTitle = findViewById(R.id.etExpenseTitle);
        etAmount = findViewById(R.id.etExpenseAmount);
        etDate = findViewById(R.id.etExpenseDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSaveExpense);

        // Setup Category Spinner
        String[] categories = {"Food & Dining", "Transport", "Bills & Utilities", "Shopping", "Entertainment", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // Setup Date Picker
        Calendar calendar = Calendar.getInstance();
        String today = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH));
        etDate.setText(today);

        etDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                String selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                etDate.setText(selectedDate);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Check if editing an existing expense
        if (getIntent().hasExtra("EXPENSE_ID")) {
            expenseId = getIntent().getStringExtra("EXPENSE_ID");
            tvFormTitle.setText("Edit Expense");
            btnSave.setText("Update Expense");
            etTitle.setText(getIntent().getStringExtra("EXPENSE_TITLE"));
            etAmount.setText(String.valueOf(getIntent().getDoubleExtra("EXPENSE_AMOUNT", 0.0)));
            etDate.setText(getIntent().getStringExtra("EXPENSE_DATE"));

            String existingCategory = getIntent().getStringExtra("EXPENSE_CATEGORY");
            if (existingCategory != null) {
                int pos = adapter.getPosition(existingCategory);
                if (pos >= 0) spinnerCategory.setSelection(pos);
            }
        }

        btnSave.setOnClickListener(v -> saveExpenseToFirestore());
    }

    private void saveExpenseToFirestore() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String amountStr = etAmount.getText() != null ? etAmount.getText().toString().trim() : "";
        String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty() || amountStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = Double.parseDouble(amountStr);
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "default_user";

        DocumentReference docRef;
        if (expenseId == null) {
            // Create new record
            docRef = db.collection("users").document(userId).collection("expenses").document();
            expenseId = docRef.getId();
        } else {
            // Update existing record
            docRef = db.collection("users").document(userId).collection("expenses").document(expenseId);
        }

        Expense expense = new Expense(expenseId, title, amount, category, date);

        docRef.set(expense)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Expense saved!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
