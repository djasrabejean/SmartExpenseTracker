package com.example.smartexpensetracker;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ExpenseAdapter.OnExpenseActionListener {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private List<Expense> expenseList;
    private TextView tvTotalSpent, tvBudgetStatus;
    private ProgressBar progressBudget;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private static final double MONTHLY_BUDGET = 20000.0; // Default budget in KES

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbar);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        tvBudgetStatus = findViewById(R.id.tvBudgetStatus);
        progressBudget = findViewById(R.id.progressBudget);
        recyclerView = findViewById(R.id.recyclerExpenses);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddExpense);

        expenseList = new ArrayList<>();
        adapter = new ExpenseAdapter(this, expenseList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddEditExpenseActivity.class)));

        listenToExpenses();
    }

    private void listenToExpenses() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "default_user";

        db.collection("users").document(userId).collection("expenses")
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading expenses: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (snapshots != null) {
                        expenseList.clear();
                        double total = 0.0;
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Expense expense = doc.toObject(Expense.class);
                            if (expense != null) {
                                expense.setId(doc.getId());
                                expenseList.add(expense);
                                total += expense.getAmount();
                            }
                        }
                        adapter.updateData(expenseList);
                        updateSummaryCard(total);
                    }
                });
    }

    private void updateSummaryCard(double total) {
        tvTotalSpent.setText(String.format(Locale.getDefault(), "KES %.2f", total));
        int percent = (int) Math.min((total / MONTHLY_BUDGET) * 100, 100);
        progressBudget.setProgress(percent);
        tvBudgetStatus.setText(String.format(Locale.getDefault(), "Budget: KES %.0f / KES %.0f (%d%%)", total, MONTHLY_BUDGET, percent));

        // Change bar color to red warning if spending exceeds 80%
        if (percent >= 80) {
            progressBudget.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#F87171")));
        } else {
            progressBudget.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#34D399")));
        }
    }

    @Override
    public void onEditExpense(Expense expense) {
        Intent intent = new Intent(this, AddEditExpenseActivity.class);
        intent.putExtra("EXPENSE_ID", expense.getId());
        intent.putExtra("EXPENSE_TITLE", expense.getTitle());
        intent.putExtra("EXPENSE_AMOUNT", expense.getAmount());
        intent.putExtra("EXPENSE_CATEGORY", expense.getCategory());
        intent.putExtra("EXPENSE_DATE", expense.getDate());
        startActivity(intent);
    }

    @Override
    public void onDeleteExpense(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete \"" + expense.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "default_user";
                    db.collection("users").document(userId).collection("expenses").document(expense.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Options Menu (Menu Type #2)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Search title or category...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    adapter.filter(query);
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    adapter.filter(newText);
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_summary) {
            startActivity(new Intent(this, SummaryActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            auth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
