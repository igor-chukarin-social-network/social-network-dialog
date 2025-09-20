package ru.skillbox.socialnetwork.dialog.requests;

import java.util.UUID;

public class MessageRequest {
    String type;
    UUID recipientId;
    MessageDataRequest data;
}
