package com.mfh.graphql.model;

public record TimeJournal(
        Long id,
        String date,
        String category,
        String workType,
        String entryType,
        String link,
        String startTime,
        String endTime,
        String description,
        String duration,
        Boolean isSubmitted,
        String updatedAt,
        String billingType,
        Organisation organisation,
        Product product,
        Project project,
        User user,
        Task task,
        String meetingId,
        String meetingSummary,
        String jiraTaskId,
        String jiraTaskSummary
) {}
