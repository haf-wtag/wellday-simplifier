package com.mfh.graphql.model;

import java.util.List;

public record TodaysCalendarEventsResponse(Data data) {
  public record Data(List<TodaysCalendarEvent> todaysCalendarEvents) {
  }

  public record TodaysCalendarEvent(String id, String summary, String startTime, String endTime,
                                    String attendeeResponse, String link, String __typename)
  {
  }
}
