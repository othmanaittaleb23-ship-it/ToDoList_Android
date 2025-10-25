package com.example.to_dolist.Model;

import java.util.Date;

public class ToDoModel {

    private String task;
    private int id, status, categoryId;
    private Date dueDate;
    private String categoryName;

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    public static int generateId() {
        return (int) System.currentTimeMillis();
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ToDoModel toDoModel = (ToDoModel) o;
        return id == toDoModel.id &&
                status == toDoModel.status &&
                task.equals(toDoModel.task);
    }

    @Override
    public int hashCode() {
        return 31 * id + task.hashCode() + status;
    }

}
