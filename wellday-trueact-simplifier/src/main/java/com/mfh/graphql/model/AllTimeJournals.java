package com.mfh.graphql.model;

import java.util.List;

public record AllTimeJournals(Integer totalCollection, List<TimeJournal> timeJournals) {}
