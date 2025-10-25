package com.example.to_dolist.Utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.to_dolist.Model.ToDoModel;
import com.example.to_dolist.Model.CategoryModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class DataBaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "TODO_DATABASE";
    private static final String TABLE_NAME = "TODO_TABLE";
    private static final String CATEGORY_TABLE = "CATEGORY_TABLE";
    private static final String COL_1 = "ID";
    private static final String COL_2 = "TASK";
    private static final String COL_3 = "STATUS";
    private static final String COL_4 = "CATEGORY_ID";
    private static final String COL_5 = "DUE_DATE";
    private static final String CAT_COL_1 = "ID";
    private static final String CAT_COL_2 = "NAME";
    private static final String CAT_COL_3 = "COLOR";
    private static final int DATABASE_VERSION = 2;

    public DataBaseHelper( Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        // Create category table
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + CATEGORY_TABLE + 
            "(" + CAT_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " + 
            CAT_COL_2 + " TEXT, " + CAT_COL_3 + " TEXT)");
        
        // Create todo table with new columns
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_NAME + 
            "(" + COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " + 
            COL_2 + " TEXT, " + COL_3 + " INTEGER, " + 
            COL_4 + " INTEGER, " + COL_5 + " TEXT)");
        
        // Insert default categories
        insertDefaultCategories(sqLiteDatabase);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Add new columns to existing table
            sqLiteDatabase.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_4 + " INTEGER DEFAULT 1");
            sqLiteDatabase.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COL_5 + " TEXT");
            
            // Create category table
            sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + CATEGORY_TABLE + 
                "(" + CAT_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " + 
                CAT_COL_2 + " TEXT, " + CAT_COL_3 + " TEXT)");
            
            // Insert default categories
            insertDefaultCategories(sqLiteDatabase);
        }
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        String[] categories = {"General", "Work", "Personal", "Shopping", "Health"};
        String[] colors = {"#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", "#FFEAA7"};
        
        for (int i = 0; i < categories.length; i++) {
            ContentValues values = new ContentValues();
            values.put(CAT_COL_2, categories[i]);
            values.put(CAT_COL_3, colors[i]);
            db.insert(CATEGORY_TABLE, null, values);
        }
    }

    public void insertTask(ToDoModel model){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, model.getTask());
        contentValues.put(COL_3, 0);
        contentValues.put(COL_4, model.getCategoryId() > 0 ? model.getCategoryId() : 1);
        
        if (model.getDueDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            contentValues.put(COL_5, sdf.format(model.getDueDate()));
        }

        db.insert(TABLE_NAME,null,contentValues);
    }

    public void updateTask(int id, String task){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, task);

        db.update(TABLE_NAME, contentValues, "ID=?", new String[]{String.valueOf(id)});
    }

    public void updateTask(ToDoModel model){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, model.getTask());
        contentValues.put(COL_4, model.getCategoryId());
        
        if (model.getDueDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            contentValues.put(COL_5, sdf.format(model.getDueDate()));
        }

        db.update(TABLE_NAME, contentValues, "ID=?", new String[]{String.valueOf(model.getId())});
    }

    public void updateStatus(int id, int status){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_3, status);
        db.update(TABLE_NAME, contentValues, "ID=?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "ID=?", new String[]{String.valueOf(id)});
    }

    public List<ToDoModel> getAllTasks(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        List<ToDoModel> modelList = new ArrayList<>();

        db.beginTransaction();
        try{
            String query = "SELECT t.*, c." + CAT_COL_2 + " as category_name " +
                          "FROM " + TABLE_NAME + " t " +
                          "LEFT JOIN " + CATEGORY_TABLE + " c ON t." + COL_4 + " = c." + CAT_COL_1;
            cursor = db.rawQuery(query, null);
            
            if (cursor != null){
                if(cursor.moveToFirst()){
                    do {
                        ToDoModel toDoModel = new ToDoModel();
                        toDoModel.setId(cursor.getInt(cursor.getColumnIndex(COL_1)));
                        toDoModel.setTask(cursor.getString(cursor.getColumnIndex(COL_2)));
                        toDoModel.setStatus(cursor.getInt(cursor.getColumnIndex(COL_3)));
                        toDoModel.setCategoryId(cursor.getInt(cursor.getColumnIndex(COL_4)));
                        toDoModel.setCategoryName(cursor.getString(cursor.getColumnIndex("category_name")));
                        
                        String dueDateStr = cursor.getString(cursor.getColumnIndex(COL_5));
                        if (dueDateStr != null && !dueDateStr.isEmpty()) {
                            try {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                toDoModel.setDueDate(sdf.parse(dueDateStr));
                            } catch (Exception e) {
                                // Handle parsing error
                            }
                        }
                        
                        modelList.add(toDoModel);

                    }while (cursor.moveToNext());
                }
            }
        }finally {
            db.endTransaction();
            if (cursor != null) cursor.close();
        }
        return modelList;
    }

    public List<CategoryModel> getAllCategories(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        List<CategoryModel> categoryList = new ArrayList<>();

        db.beginTransaction();
        try{
            cursor = db.query(CATEGORY_TABLE, null, null, null, null, null, null);
            if (cursor != null){
                if(cursor.moveToFirst()){
                    do {
                        CategoryModel category = new CategoryModel();
                        category.setId(cursor.getInt(cursor.getColumnIndex(CAT_COL_1)));
                        category.setName(cursor.getString(cursor.getColumnIndex(CAT_COL_2)));
                        category.setColor(cursor.getString(cursor.getColumnIndex(CAT_COL_3)));
                        categoryList.add(category);

                    }while (cursor.moveToNext());
                }
            }
        }finally {
            db.endTransaction();
            if (cursor != null) cursor.close();
        }
        return categoryList;
    }

    public List<ToDoModel> searchTasks(String searchQuery) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        List<ToDoModel> modelList = new ArrayList<>();

        db.beginTransaction();
        try{
            String query = "SELECT t.*, c." + CAT_COL_2 + " as category_name " +
                          "FROM " + TABLE_NAME + " t " +
                          "LEFT JOIN " + CATEGORY_TABLE + " c ON t." + COL_4 + " = c." + CAT_COL_1 +
                          " WHERE t." + COL_2 + " LIKE ? OR c." + CAT_COL_2 + " LIKE ?";
            cursor = db.rawQuery(query, new String[]{"%" + searchQuery + "%", "%" + searchQuery + "%"});
            
            if (cursor != null){
                if(cursor.moveToFirst()){
                    do {
                        ToDoModel toDoModel = new ToDoModel();
                        toDoModel.setId(cursor.getInt(cursor.getColumnIndex(COL_1)));
                        toDoModel.setTask(cursor.getString(cursor.getColumnIndex(COL_2)));
                        toDoModel.setStatus(cursor.getInt(cursor.getColumnIndex(COL_3)));
                        toDoModel.setCategoryId(cursor.getInt(cursor.getColumnIndex(COL_4)));
                        toDoModel.setCategoryName(cursor.getString(cursor.getColumnIndex("category_name")));
                        
                        String dueDateStr = cursor.getString(cursor.getColumnIndex(COL_5));
                        if (dueDateStr != null && !dueDateStr.isEmpty()) {
                            try {
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                toDoModel.setDueDate(sdf.parse(dueDateStr));
                            } catch (Exception e) {
                                // Handle parsing error
                            }
                        }
                        
                        modelList.add(toDoModel);

                    }while (cursor.moveToNext());
                }
            }
        }finally {
            db.endTransaction();
            if (cursor != null) cursor.close();
        }
        return modelList;
    }
}
