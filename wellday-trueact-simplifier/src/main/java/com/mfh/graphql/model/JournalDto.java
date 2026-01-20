package com.mfh.graphql.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JournalDto {
    private Long id;
    private String startTime;
    private String endTime;
    private String workType;
    private String description;
    
    // getters & setters
}
