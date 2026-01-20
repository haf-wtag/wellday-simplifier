package com.mfh.graphql.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.mfh.graphql.model.CurrentUserOrganisationsResponse;
import com.mfh.graphql.model.JournalDto;
import com.mfh.graphql.model.TimeJournalRequest;
import com.mfh.graphql.model.TodaysCalendarEventsResponse;
import com.mfh.graphql.service.WellDayGraphqlClient;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class WellDayController {

    private final WellDayGraphqlClient client;

    public WellDayController(WellDayGraphqlClient client) {
        this.client = client;
    }

  @GetMapping("/journals")
  public Mono<List<JournalDto>> getJournals(@RequestHeader String sessionId,
      @RequestParam String date) {
    return client.allTimeJournals(sessionId, date, 1, 50)
//        .map(resp -> {
//          int total = resp.data().allTimeJournals().totalCollection();
//          String descs = resp.data().allTimeJournals().timeJournals()
//              .stream()
//              .map(j -> j.description() + " | " + j.user().fullName())
//              .reduce("", (a,b) -> a + "\n" + b);
//          return "Total: " + total + "\n" + descs;
//        });

     .map(resp -> {
      // resp.getData().getAllTimeJournals().getTimeJournals() is the list
      return resp.data()
          .allTimeJournals()
          .timeJournals()
          .stream()
          .map(j -> {
            JournalDto dto = new JournalDto();
            dto.setId(j.id());
            dto.setStartTime(j.startTime());
            dto.setEndTime(j.endTime());
            dto.setWorkType(j.workType());
            dto.setDescription(j.description());
            return dto;
          })
          .collect(Collectors.toList());
    });
  }

  @GetMapping("/today")
  public Mono<TodaysCalendarEventsResponse> getTodayEvents(
      @RequestHeader String sessionId,
      @RequestParam("date") String date
  ) {
    return client.getTodaysCalendarEvents(sessionId, date);
  }

  @GetMapping("/orgs")
  public Mono<CurrentUserOrganisationsResponse> getOrganisations(
      @RequestHeader String sessionId
  ) {
    return client.getCurrentUserOrganisations(sessionId);
  }

  @PostMapping("/create-journal")
  public Mono<String> createJournal(
      @RequestHeader String sessionId,
      @RequestBody TimeJournalRequest request
  ) {
    return client.createTimeJournal(sessionId, request)
        .map(r -> "Journal created with ID: " + r.data().createTimeJournal().id());
  }
}
