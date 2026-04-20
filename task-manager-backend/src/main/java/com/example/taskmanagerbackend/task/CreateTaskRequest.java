package com.example.taskmanagerbackend.task;

public record CreateTaskRequest(String title, String assignee, String priority) {}
