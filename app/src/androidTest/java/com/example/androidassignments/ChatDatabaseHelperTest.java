package com.example.androidassignments;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ChatDatabaseHelperTest {

    private ChatDatabaseHelper helper;
    private SQLiteDatabase db;

    @Before
    public void setUp() {
        Context ctx = ApplicationProvider.getApplicationContext();
        helper = new ChatDatabaseHelper(ctx);
        db = helper.getWritableDatabase();
        db.execSQL("DELETE FROM " + ChatDatabaseHelper.TABLE_NAME);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void database_opens() {
        assertNotNull(db);
    }

    @Test
    public void insert_savesMessage() {
        ContentValues values = new ContentValues();
        values.put(ChatDatabaseHelper.KEY_MESSAGE, "test message");
        long rowId = db.insert(ChatDatabaseHelper.TABLE_NAME, null, values);
        assertTrue(rowId != -1);

        Cursor c = db.rawQuery("SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        assertEquals(1, c.getCount());
        c.moveToFirst();
        assertEquals("test message",
                c.getString(c.getColumnIndexOrThrow(ChatDatabaseHelper.KEY_MESSAGE)));
        c.close();
    }

    @Test
    public void cursor_hasTwoColumns() {
        Cursor c = db.rawQuery("SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        assertEquals(2, c.getColumnCount());
        c.close();
    }
}