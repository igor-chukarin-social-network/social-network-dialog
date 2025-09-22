package ru.skillbox.socialnetwork.dialog.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogsRs;
import ru.skillbox.socialnetwork.dialog.responses.GetMessagesRs;
import ru.skillbox.socialnetwork.dialog.responses.UnreadCountRs;
import ru.skillbox.socialnetwork.dialog.services.DialogService;
import ru.skillbox.socialnetwork.dialog.services.MessageService;

import java.util.List;
import java.util.UUID;

@RestController
public class Controller {

    private final DialogService dialogService;
    private final MessageService messageService;

    public Controller(DialogService dialogService, MessageService messageService) {
        this.dialogService = dialogService;
        this.messageService = messageService;
    }

    @PutMapping("/api/v1/dialogs/{dialogId}")
    public ResponseEntity updateDialog(@PathVariable UUID dialogId) {
        System.out.println("updateDialog");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/dialogs")
    public ResponseEntity<GetDialogsRs> getDialogs(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) List<String> sort
    ) {
        return ResponseEntity.ok(dialogService.getDialogs(page, size, sort));
    }

    @GetMapping("/api/v1/dialogs/unread")
    public ResponseEntity<UnreadCountRs> unread() {
        return ResponseEntity.ok(dialogService.getUnreadCount());
    }

    @GetMapping("/api/v1/dialogs/recipientId/{recipientId}")
    public ResponseEntity getDialogByRecipientId(@PathVariable UUID recipientId) {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/dialogs/messages")
    public ResponseEntity<GetMessagesRs> getMessages(
            @RequestParam UUID recipientId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) List<String> sort
    ) {
        return ResponseEntity.ok(messageService.getMessages());
    }
}