package com.mfh.graphql.model;

public record CreateTimeJournalResponse(
        Data data
) {

    public record Data(
            CreateTimeJournal createTimeJournal
    ) {}

    public record CreateTimeJournal(
            Long id,
            String __typename
    ) {}
}
