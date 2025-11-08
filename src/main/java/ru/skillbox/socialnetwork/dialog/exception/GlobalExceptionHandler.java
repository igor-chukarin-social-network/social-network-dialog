package ru.skillbox.socialnetwork.dialog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.skillbox.socialnetwork.dialog.responses.ErrorRs;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(DialogNotFoundException.class)
    public ResponseEntity<ErrorRs> handleDialogNotFoundException(DialogNotFoundException ex) {
        ErrorRs errorRs = new ErrorRs(
                "Dialog Not Found",
                ex.getMessage(),
                (int) (System.currentTimeMillis() / 1000)
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorRs);
    }


    @ExceptionHandler(DialogAccessDeniedException.class)
    public ResponseEntity<ErrorRs> handleDialogAccessDenied(DialogAccessDeniedException ex) {
        ErrorRs errorRs = new ErrorRs(
                "Access Denied",
                ex.getMessage(),
                (int) (System.currentTimeMillis() / 1000)
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorRs);
    }


    @ExceptionHandler(UserNotAuthenticatedException.class)
    public ResponseEntity<ErrorRs> handleUserNotAuthenticated(UserNotAuthenticatedException ex) {
        ErrorRs errorRs = new ErrorRs(
                "User Not Authenticated",
                ex.getMessage(),
                (int) (System.currentTimeMillis() / 1000)
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorRs);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRs> handleAll(Exception ex) {
        ErrorRs errorRs = new ErrorRs(
                "Unexpected Server Error",
                (int) (System.currentTimeMillis() / 1000)
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorRs);
    }
}
