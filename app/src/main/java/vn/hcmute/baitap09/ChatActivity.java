package vn.hcmute.baitap09;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rv;
    private EditText edt;
    private ImageButton btnSend;
    private TextView txtRole;
    private Button btnSwitch;

    private final List<Message> messages = new ArrayList<>();
    private ChatAdapter adapter;

    private final FirestoreChatRepository repo = new FirestoreChatRepository();
    private ListenerRegistration registration;

    private String chatId = "ORDER_001";

    // 2 role giả lập trên 1 máy
    private String myId = "U001";
    private String myRole = "customer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        rv = findViewById(R.id.rvChat);
        edt = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);
        txtRole = findViewById(R.id.txtRole);
        btnSwitch = findViewById(R.id.btnSwitch);

        updateRoleText();

        adapter = new ChatAdapter(messages);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnSend.setOnClickListener(v -> {
            String text = edt.getText().toString().trim();
            if (text.isEmpty()) return;
            edt.setText("");
            repo.sendMessage(chatId, myId, myRole, text);
        });

        btnSwitch.setOnClickListener(v -> {
            if (myRole.equals("customer")) {
                myRole = "manager";
                myId = "M001";
            } else {
                myRole = "customer";
                myId = "U001";
            }
            updateRoleText();
        });

        registration = repo.listenMessages(chatId, (snap, e) -> {
            if (e != null || snap == null) return;

            messages.clear();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                Message m = doc.toObject(Message.class);
                if (m != null) messages.add(m);
            }
            adapter.notifyDataSetChanged();
            if (!messages.isEmpty()) rv.scrollToPosition(messages.size() - 1);
        });
    }

    private void updateRoleText() {
        txtRole.setText("Role: " + myRole + " | ID: " + myId + " | Room: " + chatId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registration != null) registration.remove();
    }
}
