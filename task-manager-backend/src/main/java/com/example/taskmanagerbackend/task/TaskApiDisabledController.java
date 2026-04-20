package com.example.taskmanagerbackend.task;

import com.google.cloud.firestore.Firestore;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@ConditionalOnMissingBean(Firestore.class)
public class TaskApiDisabledController {

    private static ResponseEntity<Map<String, String>> disabled() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error",
                        "Firestore is not configured on the backend.",
                        "fix",
                        "Set environment variable FIREBASE_CREDENTIALS_PATH to your Firebase service account JSON file path."));
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> list() {
        return disabled();
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> create() {
        return disabled();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Map<String, String>> patch(@PathVariable String id) {
        return disabled();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable String id) {
        return disabled();
    }
}
