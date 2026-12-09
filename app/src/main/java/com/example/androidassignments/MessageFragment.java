package com.example.androidassignments;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MessageFragment extends Fragment {

    private ChatWindow chatWindow; // null when running on a phone

    // Empty constructor, required by Android
    public MessageFragment() {
        this.chatWindow = null;
    }

    // Tablet: pass the ChatWindow. Phone: pass null.
    public MessageFragment(ChatWindow chatWindow) {
        this.chatWindow = chatWindow;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_message_details, container, false);

        Bundle args = getArguments();
        final String message = (args != null) ? args.getString("message", "") : "";
        final long id = (args != null) ? args.getLong("id", -1) : -1;

        TextView messageText = view.findViewById(R.id.messageText);
        TextView messageId = view.findViewById(R.id.messageId);
        Button deleteButton = view.findViewById(R.id.deleteButton);

        messageText.setText(message);
        messageId.setText("ID = " + id);

        deleteButton.setOnClickListener(v -> {
            if (chatWindow == null) {
                // Phone: send the id back to ChatWindow and close this activity
                Intent data = new Intent();
                data.putExtra("id", id);
                Activity activity = getActivity();
                if (activity != null) {
                    activity.setResult(Activity.RESULT_OK, data);
                    activity.finish();
                }
            } else {
                // Tablet: delete directly and remove the fragment
                chatWindow.deleteMessage(id);
                chatWindow.getSupportFragmentManager()
                        .beginTransaction()
                        .remove(MessageFragment.this)
                        .commit();
            }
        });

        return view;
    }
}