package com.example.studentdb

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SQLiteManager(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
        CREATE TABLE $TABLE_NAME (
            $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_NAME TEXT,
            $COLUMN_COURSE TEXT,
            $COLUMN_IMAGE TEXT,         -- ✅ store URI as text
            $COLUMN_POSITION INTEGER
        )
    """.trimIndent()
        db?.execSQL(createTableQuery)
    }


    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // ✅ Insert student with position
    fun addStudent(name: String, course: String, image: String, position: Int): Student {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_COURSE, course)
            put(COLUMN_IMAGE, image)
            put(COLUMN_POSITION, position)
        }
        val id = db.insert(TABLE_NAME, null, values)
        db.close()
        return Student(id, image, name, course)
    }

    // ✅ Retrieve all students ordered by position (ASC)
    fun getAllStudents(): ArrayList<Student> {
        val studentList = ArrayList<Student>()
        readableDatabase.use { db ->
            db.rawQuery("SELECT * FROM $TABLE_NAME ORDER BY $COLUMN_POSITION ASC", null).use { cursor ->
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID))
                    val image = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE))
                    val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                    val course = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE))
                    studentList.add(Student(id, image, name, course))
                }
            }
        }
        return studentList
    }


    // ✅ Update all student positions (after drag & drop)
    fun updateStudentPositions(studentList: List<Student>) {
        val db = writableDatabase
        for ((index, student) in studentList.withIndex()) {
            val values = ContentValues()
            values.put(COLUMN_POSITION, index)
            db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(student.id.toString()))
        }
        db.close()
    }

    // ✅ Delete student
    fun deleteStudent(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    fun updateStudent(id: Long, name: String, course: String, imageUri: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_COURSE, course)
            put(COLUMN_IMAGE, imageUri)
        }
        db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }



    companion object {
        private const val DATABASE_NAME = "student_database.db"
        private const val DATABASE_VERSION = 2
        const val TABLE_NAME = "students"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_COURSE = "course"
        const val COLUMN_IMAGE = "image"
        const val COLUMN_POSITION = "position"
    }
}
