package vn.hcmute.baitap09;

import com.google.firebase.firestore.*;
import java.util.HashMap;
import java.util.Map;

public class FirestoreChatRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public ListenerRegistration listenMessages(String chatId, EventListener<QuerySnapshot> listener) {
        return db.collection("chats")
                .document(chatId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener(listener);
    }

    public void sendMessage(String chatId, String senderId, String role, String text) {
        Map<String, Object> msg = new HashMap<>();
        msg.put("senderId", senderId);
        msg.put("senderRole", role);
        msg.put("text", text);
        msg.put("createdAt", FieldValue.serverTimestamp());

        db.collection("chats").document(chatId)
                .collection("messages")
                .add(msg);

        Map<String, Object> chatUpdate = new HashMap<>();
        chatUpdate.put("lastMessage", text);
        chatUpdate.put("updatedAt", FieldValue.serverTimestamp());
        chatUpdate.put("customerId", "U001"); // demo
        chatUpdate.put("managerId", "M001");  // demo

        db.collection("chats").document(chatId)
                .set(chatUpdate, SetOptions.merge());
    }
}
