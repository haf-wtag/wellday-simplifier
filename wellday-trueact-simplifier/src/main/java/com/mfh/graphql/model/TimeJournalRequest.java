package com.mfh.graphql.model;

import java.time.OffsetDateTime;

public record TimeJournalRequest(
        Long organisationId,
        Long productId,
        String link,
        String startTime,
        String endTime,
        String description,
        String jiraTaskId,
        String jiraTaskSummary,
        String meetingId,
        String meetingSummary,
        String date
) {}
