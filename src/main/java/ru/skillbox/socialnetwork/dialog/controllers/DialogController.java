package ru.skillbox.socialnetwork.dialog.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.dialog.responses.*;
import ru.skillbox.socialnetwork.dialog.services.DialogService;
import ru.skillbox.socialnetwork.dialog.services.MessageService;

import java.util.List;
import java.util.UUID;

@RestController
public class DialogController {

    private final DialogService dialogService;
    private final MessageService messageService;

    public DialogController(DialogService dialogService, MessageService messageService) {
        this.dialogService = dialogService;
        this.messageService = messageService;
    }

    @PutMapping("/api/v1/dialogs/{dialogId}")
    public ResponseEntity<UpdateDialogRs> updateDialog(@PathVariable UUID dialogId) {
        return ResponseEntity.ok(dialogService.markDialogRead(dialogId));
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
    public ResponseEntity<UnreadCountRs> getUnread() {
        return ResponseEntity.ok(dialogService.getUnreadCount());
    }

    @GetMapping("/api/v1/dialogs/recipientId/{recipientId}")
    public ResponseEntity<GetDialogRs> getDialogByRecipientId(@PathVariable UUID recipientId) {
        return ResponseEntity.ok(dialogService.getDialogByRecipientId(recipientId));
    }

    @GetMapping("/api/v1/dialogs/messages")
    public ResponseEntity<GetMessagesRs> getMessages(
            @RequestParam UUID recipientId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) List<String> sort
    ) {
        return ResponseEntity.ok(messageService.getMessages(recipientId, page, size, sort));
    }
}