package com.example.to_dolist.Adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import java.text.SimpleDateFormat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.to_dolist.AddNewTask;
import com.example.to_dolist.MainActivity;
import com.example.to_dolist.Model.ToDoModel;
import com.example.to_dolist.R;
import com.example.to_dolist.Utils.DataBaseHelper;

import java.util.ArrayList;
import java.util.List;

public class ToDoAdapter extends RecyclerView.Adapter<ToDoAdapter.MyViewHolder> {
    private List<ToDoModel> mList = new ArrayList<>();
    private MainActivity activity;
    private DataBaseHelper myDB;
    public ToDoAdapter(MainActivity activity) {
        this.activity = activity;
    }
    // Add this inside your ToDoAdapter class
    private static class TodoDiffCallback extends DiffUtil.Callback {
        private final List<ToDoModel> oldList;
        private final List<ToDoModel> newList;

        public TodoDiffCallback(List<ToDoModel> oldList, List<ToDoModel> newList) {
            this.oldList = oldList;
            this.newList = newList;
        }

        @Override
        public int getOldListSize() {
            return oldList.size();
        }

        @Override
        public int getNewListSize() {
            return newList.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            // Compare unique identifiers
            return oldList.get(oldItemPosition).getId() == newList.get(newItemPosition).getId();
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            // Compare all fields that affect visual representation
            ToDoModel oldItem = oldList.get(oldItemPosition);
            ToDoModel newItem = newList.get(newItemPosition);

            return oldItem.getTask().equals(newItem.getTask()) &&
                    oldItem.getStatus() == newItem.getStatus();
        }

        @Nullable
        @Override
        public Object getChangePayload(int oldItemPosition, int newItemPosition) {
            // You can return specific changes here for partial updates
            return super.getChangePayload(oldItemPosition, newItemPosition);
        }
    }

    public ToDoAdapter(DataBaseHelper myDB, MainActivity activity) {
        this.activity = activity;
        this.myDB = myDB;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.task_layout, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        final ToDoModel item = mList.get(position);

        // Reset the CheckBox state before binding
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(toBoolean(item.getStatus()));
        
        // Set task text
        holder.taskText.setText(item.getTask());
        
        // Set category
        if (item.getCategoryName() != null && !item.getCategoryName().isEmpty()) {
            holder.categoryText.setText(item.getCategoryName());
            holder.categoryText.setVisibility(View.VISIBLE);
        } else {
            holder.categoryText.setVisibility(View.GONE);
        }
        
        // Set due date
        if (item.getDueDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
            holder.dueDateText.setText(sdf.format(item.getDueDate()));
            holder.dueDateText.setVisibility(View.VISIBLE);
        } else {
            holder.dueDateText.setVisibility(View.GONE);
        }

        // Set new listener with proper position handling
        holder.checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (buttonView.isPressed()) {
                    int actualPosition = holder.getAdapterPosition();
                    if (actualPosition != RecyclerView.NO_POSITION) {
                        ToDoModel currentItem = mList.get(actualPosition);
                        currentItem.setStatus(isChecked ? 1 : 0);
                        myDB.updateStatus(currentItem.getId(), currentItem.getStatus());
                    }
                }
            }
        });
    }

    public boolean toBoolean(int num) {
        return num != 0;
    }

    public Context getContext() {
        return activity;
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }


    public void setTasks(List<ToDoModel> newList) {
        // Create a deep copy of the list to avoid reference issues
        this.mList = new ArrayList<>();
        for (ToDoModel item : newList) {
            ToDoModel newItem = new ToDoModel();
            newItem.setId(item.getId());
            newItem.setTask(item.getTask());
            newItem.setStatus(item.getStatus());
            this.mList.add(newItem);
        }
        notifyDataSetChanged();
    }

    public void updateTask(int position, ToDoModel updatedTask) {
        if (position >= 0 && position < mList.size()) {
            mList.set(position, updatedTask);
            notifyItemChanged(position);
        }
    }

    public void deleteTask(int position) {
        if (position >= 0 && position < mList.size()) {
            ToDoModel item = mList.get(position);
            myDB.deleteTask(item.getId());
            mList.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void editItem(int position) {
        if (position >= 0 && position < mList.size()) {
            ToDoModel item = mList.get(position);
            Bundle bundle = new Bundle();
            bundle.putInt("ID", item.getId());
            bundle.putString("task", item.getTask());

            AddNewTask task = new AddNewTask();
            task.setArguments(bundle);
            task.show(activity.getSupportFragmentManager(), task.getTag());
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView taskText;
        TextView categoryText;
        TextView dueDateText;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox);
            taskText = itemView.findViewById(R.id.taskText);
            categoryText = itemView.findViewById(R.id.categoryText);
            dueDateText = itemView.findViewById(R.id.dueDateText);

            // Handle item click for editing
            itemView.setOnClickListener(v -> {
                if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                    // You might want to trigger edit here or keep it in onBindViewHolder
                }
            });
        }
    }
}