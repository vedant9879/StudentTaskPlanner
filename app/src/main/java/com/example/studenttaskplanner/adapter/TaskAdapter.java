package com.example.studenttaskplanner.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studenttaskplanner.R;
import com.example.studenttaskplanner.model.Task;
import com.example.studenttaskplanner.util.DateUtils;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable RecyclerView adapter displaying task cards with priority accents,
 * due date status badges, subject tags, completion toggle, edit & delete actions.
 */
public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskViewHolder> {

    public interface OnTaskInteractionListener {
        void onToggleComplete(Task task);
        void onEditTask(Task task);
        void onDeleteTask(Task task);
    }

    private final OnTaskInteractionListener listener;

    public TaskAdapter(OnTaskInteractionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.equals(newItem);
        }
    };

    public void submitTasks(List<Task> tasks) {
        if (tasks == null) {
            submitList(new ArrayList<>());
            return;
        }
        List<Task> copies = new ArrayList<>(tasks.size());
        for (Task t : tasks) {
            copies.add(t.copy());
        }
        submitList(copies);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final View viewPriorityBar;
        private final MaterialCheckBox checkboxComplete;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final LinearLayout layoutDueDateBadge;
        private final ImageView ivDueDateIcon;
        private final TextView tvDueDateBadge;
        private final TextView tvSubjectBadge;
        private final TextView tvPriorityBadge;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            viewPriorityBar = itemView.findViewById(R.id.viewPriorityBar);
            checkboxComplete = itemView.findViewById(R.id.checkboxComplete);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvDescription = itemView.findViewById(R.id.tvTaskDescription);
            layoutDueDateBadge = itemView.findViewById(R.id.layoutDueDateBadge);
            ivDueDateIcon = itemView.findViewById(R.id.ivDueDateIcon);
            tvDueDateBadge = itemView.findViewById(R.id.tvDueDateBadge);
            tvSubjectBadge = itemView.findViewById(R.id.tvSubjectBadge);
            tvPriorityBadge = itemView.findViewById(R.id.tvPriorityBadge);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
        }

        void bind(Task task, OnTaskInteractionListener listener) {
            Context ctx = itemView.getContext();

            // Title + strikethrough styling for completed tasks
            tvTitle.setText(task.getTitle());
            if (task.isCompleted()) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
                itemView.setAlpha(0.82f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvTitle.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
                itemView.setAlpha(1.0f);
            }

            // Description
            String desc = task.getDescription();
            if (desc.isEmpty()) {
                tvDescription.setVisibility(View.GONE);
            } else {
                tvDescription.setVisibility(View.VISIBLE);
                tvDescription.setText(desc);
            }

            // Priority colors & bar
            int priorityColor;
            int priorityBg;
            String priorityLabel;
            if (Task.PRIORITY_HIGH.equals(task.getPriority())) {
                priorityColor = ContextCompat.getColor(ctx, R.color.priority_high);
                priorityBg = ContextCompat.getColor(ctx, R.color.priority_high_bg);
                priorityLabel = ctx.getString(R.string.priority_high);
            } else if (Task.PRIORITY_LOW.equals(task.getPriority())) {
                priorityColor = ContextCompat.getColor(ctx, R.color.priority_low);
                priorityBg = ContextCompat.getColor(ctx, R.color.priority_low_bg);
                priorityLabel = ctx.getString(R.string.priority_low);
            } else {
                priorityColor = ContextCompat.getColor(ctx, R.color.priority_medium);
                priorityBg = ContextCompat.getColor(ctx, R.color.priority_medium_bg);
                priorityLabel = ctx.getString(R.string.priority_medium);
            }
            viewPriorityBar.setBackgroundColor(task.isCompleted()
                    ? ContextCompat.getColor(ctx, R.color.secondary) : priorityColor);
            tvPriorityBadge.setText(priorityLabel);
            tvPriorityBadge.setTextColor(priorityColor);
            applyRoundedBackground(tvPriorityBadge, priorityBg, ctx);

            // Subject badge
            tvSubjectBadge.setText(task.getSubject());
            tvSubjectBadge.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
            applyRoundedBackground(tvSubjectBadge, ContextCompat.getColor(ctx, R.color.surface_variant), ctx);

            // Due date badge styling
            String dueLabel = DateUtils.getRelativeDueLabel(task.getDueDate(), task.isCompleted());
            tvDueDateBadge.setText(dueLabel);
            int statusColor;
            int statusBg;
            if (task.isCompleted()) {
                statusColor = ContextCompat.getColor(ctx, R.color.status_done);
                statusBg = ContextCompat.getColor(ctx, R.color.status_done_bg);
            } else if (DateUtils.isOverdue(task.getDueDate(), false)) {
                statusColor = ContextCompat.getColor(ctx, R.color.status_overdue);
                statusBg = ContextCompat.getColor(ctx, R.color.status_overdue_bg);
            } else if (DateUtils.isDueToday(task.getDueDate())) {
                statusColor = ContextCompat.getColor(ctx, R.color.status_today);
                statusBg = ContextCompat.getColor(ctx, R.color.status_today_bg);
            } else {
                statusColor = ContextCompat.getColor(ctx, R.color.status_upcoming);
                statusBg = ContextCompat.getColor(ctx, R.color.status_upcoming_bg);
            }
            tvDueDateBadge.setTextColor(statusColor);
            ivDueDateIcon.setImageTintList(ColorStateList.valueOf(statusColor));
            applyRoundedBackground(layoutDueDateBadge, statusBg, ctx);

            // Checkbox (clear listener before setting state to avoid spurious callbacks)
            checkboxComplete.setOnCheckedChangeListener(null);
            checkboxComplete.setChecked(task.isCompleted());
            checkboxComplete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleComplete(task);
                }
            });

            // Click actions
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditTask(task);
                }
            });
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditTask(task);
                }
            });
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteTask(task);
                }
            });
        }

        private void applyRoundedBackground(View view, int color, Context ctx) {
            float radiusPx = 8f * ctx.getResources().getDisplayMetrics().density;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(color);
            bg.setCornerRadius(radiusPx);
            view.setBackground(bg);
        }
    }
}
