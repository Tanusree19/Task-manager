package com.example.taskmanagerbackend.web;

import com.google.cloud.firestore.Firestore;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ApiStatusController {

    private final Firestore firestore;

    public ApiStatusController(@Autowired(required = false) Firestore firestore) {
        this.firestore = firestore;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/firebase")
    public Map<String, Object> firebase() {
        boolean ready = firestore != null;
        return Map.of(
                "firestoreConfigured", ready,
                "hint",
                ready
                        ? "Backend can read/write Firestore."
                        : "Set env FIREBASE_CREDENTIALS_PATH to your service account JSON path.");
    }
}
