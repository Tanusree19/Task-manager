package com.example.taskmanagerbackend.task;

public record TaskDto(
        String id,
        String title,
        String assignee,
        String priority,
        String status,
        Long createdAtMillis) {}
