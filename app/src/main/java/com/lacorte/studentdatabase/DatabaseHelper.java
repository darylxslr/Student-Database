package com.lacorte.studentdatabase;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_database.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_STUDENT = "student";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_COURSE = "course";
    private static final String COLUMN_IMAGE_PATH = "image_path";
    private static final String COLUMN_POSITION = "position";

    private static final String CREATE_TABLE_STUDENT = "CREATE TABLE " + TABLE_STUDENT + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " VARCHAR(25) NOT NULL,"
            + COLUMN_COURSE + " VARCHAR(10) NOT NULL,"
            + COLUMN_IMAGE_PATH + " VARCHAR(50),"
            + COLUMN_POSITION + " INTEGER"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_STUDENT);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
        onCreate(db);
    }

    public long insertStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_COURSE, student.getCourse());
        values.put(COLUMN_IMAGE_PATH, student.getImagePath());
        values.put(COLUMN_POSITION, student.getPosition());

        long id = db.insert(TABLE_STUDENT, null, values);
        db.close();
        return id;
    }

    public List<Student> getAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_STUDENT + " ORDER BY " + COLUMN_POSITION;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Student student = new Student();
                student.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                student.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                student.setCourse(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE)));
                student.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)));
                student.setPosition(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_POSITION)));

                studentList.add(student);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return studentList;
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, student.getName());
        values.put(COLUMN_COURSE, student.getCourse());
        values.put(COLUMN_IMAGE_PATH, student.getImagePath());
        values.put(COLUMN_POSITION, student.getPosition());

        int rowsAffected = db.update(TABLE_STUDENT, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())});
        db.close();
        return rowsAffected;
    }

    public int deleteStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_STUDENT, COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())});
        db.close();
        return rowsAffected;
    }

    public List<Student> searchStudents(String searchQuery) {
        List<Student> studentList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_STUDENT +
                " WHERE " + COLUMN_NAME + " LIKE ? ORDER BY " + COLUMN_POSITION;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{"%" + searchQuery + "%"});

        if (cursor.moveToFirst()) {
            do {
                Student student = new Student();
                student.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                student.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                student.setCourse(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE)));
                student.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)));
                student.setPosition(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_POSITION)));

                studentList.add(student);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return studentList;
    }

    public int getStudentCount() {
        String countQuery = "SELECT * FROM " + TABLE_STUDENT;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
}