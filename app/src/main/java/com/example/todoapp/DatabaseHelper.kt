package com.example.todoapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "todo.db"
        private const val DATABASE_VERSION = 1

        // User table
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USER_NAME = "username"
        private const val COLUMN_USER_PASSWORD = "password"

        // Todo table
        private const val TABLE_TODO = "todos"
        private const val COLUMN_TODO_ID = "id"
        private const val COLUMN_TODO_USER_ID = "user_id"
        private const val COLUMN_TODO_TITLE = "title"
        private const val COLUMN_TODO_COMPLETED = "completed"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUserTable = ("CREATE TABLE $TABLE_USERS (" +
                "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_USER_NAME TEXT UNIQUE," +
                "$COLUMN_USER_PASSWORD TEXT)")
        db?.execSQL(createUserTable)

        val createTodoTable = ("CREATE TABLE $TABLE_TODO (" +
                "$COLUMN_TODO_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_TODO_USER_ID INTEGER," +
                "$COLUMN_TODO_TITLE TEXT," +
                "$COLUMN_TODO_COMPLETED INTEGER," +
                "FOREIGN KEY($COLUMN_TODO_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID))")
        db?.execSQL(createTodoTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_TODO")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // User operations
    fun addUser(username: String, password: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_NAME, username)
            put(COLUMN_USER_PASSWORD, password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun checkUser(username: String, password: String): Int {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS, arrayOf(COLUMN_USER_ID),
            "$COLUMN_USER_NAME = ? AND $COLUMN_USER_PASSWORD = ?",
            arrayOf(username, password), null, null, null
        )
        val userId = if (cursor.moveToFirst()) cursor.getInt(0) else -1
        cursor.close()
        return userId
    }

    // Todo operations
    fun addTask(userId: Int, title: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TODO_USER_ID, userId)
            put(COLUMN_TODO_TITLE, title)
            put(COLUMN_TODO_COMPLETED, 0)
        }
        return db.insert(TABLE_TODO, null, values)
    }

    fun getTasks(userId: Int): List<Task> {
        val taskList = mutableListOf<Task>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_TODO, null, "$COLUMN_TODO_USER_ID = ?",
            arrayOf(userId.toString()), null, null, null
        )
        if (cursor.moveToFirst()) {
            do {
                val task = Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TODO_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TODO_TITLE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TODO_COMPLETED)) == 1
                )
                taskList.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return taskList
    }

    fun deleteTask(taskId: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_TODO, "$COLUMN_TODO_ID = ?", arrayOf(taskId.toString()))
    }

    fun updateTaskStatus(taskId: Int, isCompleted: Boolean) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TODO_COMPLETED, if (isCompleted) 1 else 0)
        }
        db.update(TABLE_TODO, values, "$COLUMN_TODO_ID = ?", arrayOf(taskId.toString()))
    }
}

data class Task(val id: Int, val title: String, val isCompleted: Boolean)
