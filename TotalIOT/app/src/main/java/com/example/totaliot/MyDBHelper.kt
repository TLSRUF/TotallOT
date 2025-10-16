package com.example.totaliot

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MyDBHelper(context: Context): SQLiteOpenHelper(context, "IOTDB", null, 1) {

    private val POSTURERECORDS = """
        CREATE TABLE PostureRecords(
            fieldID INTEGER NOT NULL,
            practice INTEGER NOT NULL,
            posture INTEGER NOT NULL,
            decibel INTEGER NOT NULL,
            notSmile INTEGER NOT NULL,
            date DATETIME NOT NULL,
            bpm INTEGER);
    """.trimIndent()


    private val FEEDBACK = """
        CREATE TABLE Feedback(
            fieldID INTEGER NOT NULL,
            practice INTEGER NOT NULL,
            question TEXT NOT NULL,
            answer TEXT NOT NULL,
            rating TEXT NOT NULL,
            comments TEXT NOT NULL);
    """.trimIndent()



    override fun onCreate(p0: SQLiteDatabase?) {
        if (p0 != null) {
            if (!isTableExists(p0, "PostureRecords")) {
                p0.execSQL(POSTURERECORDS)
            }
            if (!isTableExists(p0, "Feedback")) {
                p0.execSQL(FEEDBACK)
            }
        }



    }

    override fun onUpgrade(p0: SQLiteDatabase?, p1: Int, p2: Int) {
        p0?.execSQL("DROP TABLE IF EXISTS PostureRecords")
        p0?.execSQL("DROP TABLE IF EXISTS Feedback")
        onCreate(p0)
    }

    private fun isTableExists(db: SQLiteDatabase, tableName: String): Boolean {
        val cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(tableName))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

}