package com.example.androidassignments;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class ChatWindow extends AppCompatActivity {

    protected static final String ACTIVITY_NAME = "ChatWindow";
    private static final int REQUEST_DETAILS = 10;

    private ListView listView;
    private EditText textInput;
    private Button sendButton;
    private SQLiteDatabase db;
    private Cursor cursor;
    private ChatAdapter messageAdapter;
    private boolean isTablet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(ACTIVITY_NAME, "In onCreate()");
        setContentView(R.layout.activity_chat_window);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listView = findViewById(R.id.chatListView);
        textInput = findViewById(R.id.chatEditText);
        sendButton = findViewById(R.id.sendButton);

        // If the FrameLayout exists, the tablet layout was loaded
        isTablet = findViewById(R.id.messageFrame) != null;

        // Remove a message fragment left over from before the screen was rotated
        Fragment oldFragment = getSupportFragmentManager().findFragmentById(R.id.messageFrame);
        if (oldFragment != null) {
            getSupportFragmentManager().beginTransaction().remove(oldFragment).commitNow();
        }

        ChatDatabaseHelper dbHelper = new ChatDatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        refreshCursor();

        Log.i(ACTIVITY_NAME, "Cursor's column count =" + cursor.getColumnCount());
        for (int i = 0; i < cursor.getColumnCount(); i++) {
            Log.i(ACTIVITY_NAME, "Column " + i + " name = " + cursor.getColumnName(i));
        }

        messageAdapter = new ChatAdapter(this);
        listView.setAdapter(messageAdapter);

        sendButton.setOnClickListener(v -> {
            String message = textInput.getText().toString();
            if (message.trim().isEmpty()) {
                return;
            }

            ContentValues values = new ContentValues();
            values.put(ChatDatabaseHelper.KEY_MESSAGE, message);
            db.insert(ChatDatabaseHelper.TABLE_NAME, null, values);

            refreshCursor();
            messageAdapter.notifyDataSetChanged();
            textInput.setText("");
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String message = messageAdapter.getItem(position);

            Bundle bundle = new Bundle();
            bundle.putString("message", message);
            bundle.putLong("id", id);

            if (isTablet) {
                MessageFragment fragment = new MessageFragment(ChatWindow.this);
                fragment.setArguments(bundle);
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.messageFrame, fragment)
                        .commit();
            } else {
                Intent intent = new Intent(ChatWindow.this, MessageDetails.class);
                intent.putExtras(bundle);
                startActivityForResult(intent, REQUEST_DETAILS);
            }
        });
    }

    // Re-runs the query so the cursor holds the current rows (including ids)
    private void refreshCursor() {
        if (cursor != null) {
            cursor.close();
        }
        cursor = db.rawQuery("SELECT * FROM " + ChatDatabaseHelper.TABLE_NAME, null);
        Log.i(ACTIVITY_NAME, "Loaded " + cursor.getCount() + " messages");
    }

    // Called by the fragment (tablet) or onActivityResult (phone)
    public void deleteMessage(long id) {
        db.delete(ChatDatabaseHelper.TABLE_NAME,
                ChatDatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(id)});
        refreshCursor();
        messageAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_DETAILS && resultCode == RESULT_OK && data != null) {
            long id = data.getLongExtra("id", -1);
            if (id != -1) {
                deleteMessage(id);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cursor != null) {
            cursor.close();
        }
        if (db != null) {
            db.close();
        }
    }

    private class ChatAdapter extends ArrayAdapter<String> {

        public ChatAdapter(Context ctx) {
            super(ctx, 0);
        }

        @Override
        public int getCount() {
            return cursor.getCount();
        }

        @Override
        public String getItem(int position) {
            cursor.moveToPosition(position);
            return cursor.getString(cursor.getColumnIndexOrThrow(ChatDatabaseHelper.KEY_MESSAGE));
        }

        @Override
        public long getItemId(int position) {
            cursor.moveToPosition(position);
            return cursor.getLong(cursor.getColumnIndexOrThrow(ChatDatabaseHelper.KEY_ID));
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LayoutInflater inflater = ChatWindow.this.getLayoutInflater();

            View result;
            if (AppLogic.isIncomingRow(position)) {
                result = inflater.inflate(R.layout.chat_row_incoming, null);
            } else {
                result = inflater.inflate(R.layout.chat_row_outgoing, null);
            }

            TextView message = result.findViewById(R.id.message_text);
            message.setText(getItem(position));
            return result;
        }
    }
}