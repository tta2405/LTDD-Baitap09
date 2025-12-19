package vn.hcmute.baitap09;

import com.google.firebase.Timestamp;

public class Message {
    public String senderId;
    public String senderRole;
    public String text;
    public Timestamp createdAt;

    public Message() {}

    public Message(String senderId, String senderRole, String text, Timestamp createdAt) {
        this.senderId = senderId;
        this.senderRole = senderRole;
        this.text = text;
        this.createdAt = createdAt;
    }
}
