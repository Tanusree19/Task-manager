package com.example.taskmanagerbackend.task;

import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.FieldValue;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.annotation.PostConstruct;

@Service
@ConditionalOnBean(Firestore.class)
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private static final String COLLECTION = "tasks";

    private final Firestore firestore;
    private final Set<SseEmitter> emitters = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public TaskService(Firestore firestore) {
        this.firestore = firestore;
    }

    @PostConstruct
    public void init() {
        firestore.collection(COLLECTION).addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                log.error("Listen failed", e);
                return;
            }
            if (snapshot != null) {
                log.info("Firestore snapshot updated, broadcasting to {} emitters", emitters.size());
                broadcastTasks();
            }
        });
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        this.emitters.add(emitter);
        emitter.onCompletion(() -> this.emitters.remove(emitter));
        emitter.onTimeout(() -> this.emitters.remove(emitter));
        emitter.onError((ex) -> this.emitters.remove(emitter));
        
        // Send initial data
        try {
            emitter.send(SseEmitter.event().name("tasks").data(listTasks()));
        } catch (Exception ex) {
            this.emitters.remove(emitter);
        }
        
        return emitter;
    }

    private void broadcastTasks() {
        List<TaskDto> tasks = listTasks();
        List<SseEmitter> deadEmitters = new ArrayList<>();
        this.emitters.forEach(emitter -> {
            try {
                emitter.send(SseEmitter.event().name("tasks").data(tasks));
            } catch (Exception e) {
                deadEmitters.add(emitter);
            }
        });
        this.emitters.removeAll(deadEmitters);
    }

    public List<TaskDto> listTasks() {
        try {
            QuerySnapshot snapshot = firestore.collection(COLLECTION).get().get();
            List<TaskDto> out = new ArrayList<>();
            for (QueryDocumentSnapshot doc : snapshot.getDocuments()) {
                out.add(toDto(doc));
            }
            out.sort((a, b) -> Long.compare(b.createdAtMillis(), a.createdAtMillis()));
            return out;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("Firestore list failed", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, cause.getMessage(), e);
        }
    }

    public TaskDto createTask(CreateTaskRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title is required");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("title", request.title().trim());
        data.put("assignee", request.assignee() == null || request.assignee().isBlank()
                ? "Unassigned"
                : request.assignee().trim());
        data.put("priority", request.priority() == null || request.priority().isBlank()
                ? "medium"
                : request.priority().trim().toLowerCase());
        data.put("status", "todo");
        data.put("createdAt", FieldValue.serverTimestamp());
        try {
            DocumentReference ref = firestore.collection(COLLECTION).add(data).get();
            DocumentSnapshot doc = ref.get().get();
            return toDto(doc);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("Firestore create failed", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, cause.getMessage(), e);
        }
    }

    public TaskDto patchTask(String id, PatchTaskRequest request) {
        Map<String, Object> updates = new HashMap<>();
        if (request.title() != null && !request.title().isBlank()) {
            updates.put("title", request.title().trim());
        }
        if (request.status() != null && !request.status().isBlank()) {
            updates.put("status", request.status().trim().toLowerCase());
        }
        if (updates.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nothing to update");
        }
        try {
            DocumentReference ref = firestore.collection(COLLECTION).document(id);
            ref.update(updates).get();
            DocumentSnapshot doc = ref.get().get();
            if (!doc.exists()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
            return toDto(doc);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("Firestore patch failed", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, cause.getMessage(), e);
        }
    }

    public void deleteTask(String id) {
        try {
            firestore.collection(COLLECTION).document(id).delete().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.error("Firestore delete failed", e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, cause.getMessage(), e);
        }
    }

    private static TaskDto toDto(DocumentSnapshot doc) {
        String title = doc.getString("title");
        String assignee = doc.getString("assignee");
        String priority = doc.getString("priority");
        String status = doc.getString("status");
        long createdAtMillis = 0L;
        
        Object createdAtObj = doc.get("createdAt");
        if (createdAtObj instanceof com.google.cloud.Timestamp ts) {
            createdAtMillis = ts.toDate().getTime();
        } else if (createdAtObj instanceof Number num) {
            createdAtMillis = num.longValue();
        }
        
        return new TaskDto(
                doc.getId(),
                title != null ? title : "",
                assignee != null ? assignee : "",
                priority != null ? priority : "medium",
                status != null ? status : "todo",
                createdAtMillis);
    }
}
