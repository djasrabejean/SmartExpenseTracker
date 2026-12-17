package com.example.smartexpensetracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onEditExpense(Expense expense);
        void onDeleteExpense(Expense expense);
    }

    private final Context context;
    private List<Expense> expenseList;
    private final List<Expense> fullList;
    private final OnExpenseActionListener listener;

    public ExpenseAdapter(Context context, List<Expense> expenseList, OnExpenseActionListener listener) {
        this.context = context;
        this.expenseList = expenseList;
        this.fullList = new ArrayList<>(expenseList);
        this.listener = listener;
    }

    public void updateData(List<Expense> newList) {
        this.expenseList = new ArrayList<>(newList);
        this.fullList.clear();
        this.fullList.addAll(newList);
        notifyDataSetChanged();
    }

    // Live Search Filter (Creativity & Innovation requirement)
    public void filter(String query) {
        expenseList.clear();
        if (query == null || query.trim().isEmpty()) {
            expenseList.addAll(fullList);
        } else {
            String lower = query.toLowerCase(Locale.getDefault());
            for (Expense item : fullList) {
                if (item.getTitle().toLowerCase(Locale.getDefault()).contains(lower) ||
                        item.getCategory().toLowerCase(Locale.getDefault()).contains(lower)) {
                    expenseList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.tvTitle.setText(expense.getTitle());
        holder.tvCategoryDate.setText(expense.getCategory() + " • " + expense.getDate());
        holder.tvAmount.setText(String.format(Locale.getDefault(), "KES %.2f", expense.getAmount()));

        // Popup Menu (Menu Type #1)
        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(context, holder.btnMenu);
            popupMenu.getMenu().add(0, 1, 0, "Edit");
            popupMenu.getMenu().add(0, 2, 1, "Delete");

            popupMenu.setOnMenuItemClickListener(menuItem -> {
                if (menuItem.getItemId() == 1) {
                    listener.onEditExpense(expense);
                    return true;
                } else if (menuItem.getItemId() == 2) {
                    listener.onDeleteExpense(expense);
                    return true;
                }
                return false;
            });
            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategoryDate, tvAmount;
        ImageButton btnMenu;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvCategoryDate = itemView.findViewById(R.id.tvItemCategoryDate);
            tvAmount = itemView.findViewById(R.id.tvItemAmount);
            btnMenu = itemView.findViewById(R.id.btnItemMenu);
        }
    }
}
