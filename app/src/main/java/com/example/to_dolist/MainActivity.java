package com.example.to_dolist;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.to_dolist.Adapter.ToDoAdapter;
import com.example.to_dolist.Model.CategoryModel;
import com.example.to_dolist.Model.ToDoModel;
import com.example.to_dolist.Utils.DataBaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnDialogCloseListener{

    RecyclerView recyclerView;
    FloatingActionButton addButton;
    EditText searchEditText;
    Spinner categorySpinner;
    ImageButton themeToggle;
    DataBaseHelper myDB;
    private List<ToDoModel> mList;
    private List<ToDoModel> filteredList;
    private List<CategoryModel> categoryList;
    private ToDoAdapter adapter;

    // In MainActivity.java
    public void updateTask(int position, ToDoModel updatedTask) {
        adapter.updateTask(position, updatedTask);
    }
    public void addTask(ToDoModel newTask) {
        mList.add(0, newTask); // Add to top
        adapter.setTasks(mList);
    }
    public void editItem(int position) {
        if (position >= 0 && position < mList.size()) {
            ToDoModel item = mList.get(position);
            Bundle bundle = new Bundle();
            bundle.putInt("ID", item.getId());
            bundle.putString("task", item.getTask());
            bundle.putInt("STATUS", item.getStatus());
            bundle.putInt("POSITION", position); // Add position

            AddNewTask task = new AddNewTask();
            task.setArguments(bundle);
            task.show(getSupportFragmentManager(), task.getTag());
        }
    }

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
        
        recyclerView = findViewById(R.id.recyclerView);
        addButton = findViewById(R.id.addButton);
        searchEditText = findViewById(R.id.searchEditText);
        categorySpinner = findViewById(R.id.categorySpinner);
        themeToggle = findViewById(R.id.themeToggle);
        
        myDB = new DataBaseHelper(MainActivity.this);
        mList = new ArrayList<>();
        filteredList = new ArrayList<>();
        categoryList = new ArrayList<>();
        adapter = new ToDoAdapter(MainActivity.this);

        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Load categories
        loadCategories();
        
        // Load tasks
        loadTasks();
        
        // Setup search
        setupSearch();
        
        // Setup theme toggle
        setupThemeToggle();

        addButton.setOnClickListener(v -> AddNewTask.newInstance().show(getSupportFragmentManager(), AddNewTask.TAG));

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new RecyclerViewTouchHelper(adapter));
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }
    public void onDialogClose(DialogInterface dialogInterface){
        loadTasks();
    }
    
    private void loadCategories() {
        categoryList = myDB.getAllCategories();
        ArrayAdapter<CategoryModel> categoryAdapter = new ArrayAdapter<CategoryModel>(this, android.R.layout.simple_spinner_item, categoryList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setText(categoryList.get(position).getName());
                return view;
            }
            
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setText(categoryList.get(position).getName());
                return view;
            }
        };
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
        
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterTasks();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }
    
    private void loadTasks() {
        mList = myDB.getAllTasks();
        Collections.reverse(mList);
        filterTasks();
    }
    
    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTasks();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupThemeToggle() {
        themeToggle.setOnClickListener(v -> {
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            recreate();
        });
    }
    
    private void filterTasks() {
        String searchQuery = searchEditText.getText().toString().toLowerCase();
        CategoryModel selectedCategory = (CategoryModel) categorySpinner.getSelectedItem();
        
        filteredList.clear();
        
        for (ToDoModel task : mList) {
            boolean matchesSearch = searchQuery.isEmpty() || 
                task.getTask().toLowerCase().contains(searchQuery) ||
                (task.getCategoryName() != null && task.getCategoryName().toLowerCase().contains(searchQuery));
            
            boolean matchesCategory = selectedCategory == null || 
                selectedCategory.getId() == task.getCategoryId();
            
            if (matchesSearch && matchesCategory) {
                filteredList.add(task);
            }
        }
        
        adapter.setTasks(filteredList);
        adapter.notifyDataSetChanged();
    }
}
