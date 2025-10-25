package com.example.to_dolist;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.to_dolist.Model.ToDoModel;
import com.example.to_dolist.Model.CategoryModel;
import com.example.to_dolist.Utils.DataBaseHelper;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class AddNewTask extends BottomSheetDialogFragment {

    public static  final String TAG = "AddNewTask";

    private EditText mEditText;
    private Button mSaveButton;
    private Button mCancelButton;
    private Button mDateButton;
    private Spinner mCategorySpinner;
    private DataBaseHelper myDB;
    private List<CategoryModel> categoryList;
    private ArrayAdapter<CategoryModel> categoryAdapter;
    private Date selectedDate;
    private int selectedCategoryId = 1;

    public static AddNewTask newInstance(){
        return new AddNewTask();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.add_new_task, container, false);
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mEditText = view.findViewById(R.id.editText);
        mSaveButton = view.findViewById(R.id.addButton);
        mCancelButton = view.findViewById(R.id.cancelButton);
        mDateButton = view.findViewById(R.id.dateButton);
        mCategorySpinner = view.findViewById(R.id.categorySpinner);

        myDB = new DataBaseHelper(getActivity());
        
        // Load categories
        loadCategories();

        boolean isUpdate = false;

        Bundle bundle = getArguments();
        if(bundle != null){
            isUpdate = true;
            String task = bundle.getString("task");
            mEditText.setText(task);

            if(task.length() > 0){
                mSaveButton.setEnabled(true);
            }
        }

        mEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                 if (charSequence.toString().equals("")){
                     mSaveButton.setEnabled(false);
                     mSaveButton.setBackgroundColor(Color.GRAY);
                 }else{
                     mSaveButton.setEnabled(true);
                     mSaveButton.setBackgroundColor(getResources().getColor(R.color.green));
                 }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
        boolean finalIsUpdate = isUpdate;
        // In AddNewTask.java
        mSaveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String text = mEditText.getText().toString();
                if (finalIsUpdate && bundle != null) {
                    int position = bundle.getInt("POSITION", -1);
                    MainActivity activity = (MainActivity) getActivity();
                    if (position != -1 && activity != null) {
                        ToDoModel updatedTask = new ToDoModel();
                        updatedTask.setId(bundle.getInt("ID"));
                        updatedTask.setTask(text);
                        updatedTask.setStatus(bundle.getInt("STATUS", 0));

                        activity.updateTask(position, updatedTask);
                    }
                } else {
                    ToDoModel newTask = new ToDoModel();
                    newTask.setTask(text);
                    newTask.setStatus(0);
                    newTask.setId(ToDoModel.generateId());
                    newTask.setCategoryId(selectedCategoryId);
                    newTask.setDueDate(selectedDate);
                    
                    myDB.insertTask(newTask);
                }
                dismiss();
            }
        });
        
        // Setup cancel button
        mCancelButton.setOnClickListener(v -> dismiss());
        
        // Setup date button
        mDateButton.setOnClickListener(v -> showDatePicker());
    }
    
    private void loadCategories() {
        categoryList = myDB.getAllCategories();
        categoryAdapter = new ArrayAdapter<CategoryModel>(getContext(), android.R.layout.simple_spinner_item, categoryList) {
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
        mCategorySpinner.setAdapter(categoryAdapter);
        
        mCategorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategoryId = categoryList.get(position).getId();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }
    
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (selectedDate != null) {
            calendar.setTime(selectedDate);
        }
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar selectedCalendar = Calendar.getInstance();
                selectedCalendar.set(year, month, dayOfMonth);
                selectedDate = selectedCalendar.getTime();
                
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                mDateButton.setText(sdf.format(selectedDate));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        
        // Set minimum date to today
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        Activity activity = getActivity();
        if(activity instanceof OnDialogCloseListener){
            ((OnDialogCloseListener)activity).onDialogClose(dialog);
        }
    }

}
