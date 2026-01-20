package com.mfh.graphql.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mfh.graphql.model.CreateTimeJournalResponse;
import com.mfh.graphql.model.CurrentUserOrganisationsResponse;
import com.mfh.graphql.model.TimeJournalRequest;
import com.mfh.graphql.model.TimeJournalsResponse;
import com.mfh.graphql.model.TodaysCalendarEventsResponse;

@Service
public class WellDayGraphqlClient {

  private final WebClient webClient;

  public WellDayGraphqlClient(WebClient.Builder builder) {
    this.webClient = builder
        .baseUrl("https://wellday.app/graphql") // note: trailing slash optional
        .build();
  }

  // New method for creating a journal
  public Mono<CreateTimeJournalResponse> createTimeJournal(String sessionId, TimeJournalRequest req) {

    String mutation = """
            mutation createTimeJournal($input: CreateTimeJournalInput!) {
              createTimeJournal(input: $input) {
                id
                __typename
              }
            }
        """;

    // Build the timeJournalInput map safely with nullable fields
    Map<String, Object> timeJournalInput = new HashMap<>();
    timeJournalInput.put("billingType", "billed");   // default
    timeJournalInput.put("category", "member");      // default
    timeJournalInput.put("workType", "jira");        // default
    timeJournalInput.put("organisationId", req.organisationId());
    timeJournalInput.put("productId", req.productId());
    timeJournalInput.put("projectId", null);         // default null
    timeJournalInput.put("link", req.link());
    timeJournalInput.put("startTime", req.startTime());
    timeJournalInput.put("endTime", req.endTime());
    timeJournalInput.put("description", req.description());
    timeJournalInput.put("taskId", null);
    timeJournalInput.put("meetingId", req.meetingId());
    timeJournalInput.put("meetingSummary", req.meetingSummary());
    timeJournalInput.put("jiraTaskId", req.jiraTaskId());
    timeJournalInput.put("jiraTaskSummary", req.jiraTaskSummary());
    timeJournalInput.put("date", req.date());

    // Wrap inside variables and input for GraphQL
    Map<String, Object> inputMap = new HashMap<>();
    inputMap.put("timeJournalInput", timeJournalInput);

    Map<String, Object> variables = new HashMap<>();
    variables.put("input", inputMap);

    Map<String, Object> payload = new HashMap<>();
    payload.put("query", mutation);
    payload.put("variables", variables);

    // Call WebClient
    return webClient.post()
        .uri("https://wellday.app/graphql/") // Full URL
        .header("Cookie", "_session_id=" + sessionId) // session
        .header("Content-Type", "application/json")
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(CreateTimeJournalResponse.class);
  }


  public Mono<TodaysCalendarEventsResponse> getTodaysCalendarEvents(
      String sessionId,
      String date
  ) {

    String query = """
            query todaysCalendarEvents($date: ISO8601Date) {
              todaysCalendarEvents(date: $date) {
                id
                summary
                startTime
                endTime
                attendeeResponse
                link
                __typename
              }
            }
        """;

    Map<String, Object> variables = new HashMap<>();
    variables.put("date", date);

    Map<String, Object> payload = new HashMap<>();
    payload.put("operationName", "todaysCalendarEvents");
    payload.put("query", query);
    payload.put("variables", variables);

    return webClient.post()
        .uri("https://wellday.app/graphql/")
        .header("Cookie", "_session_id=" + sessionId)
        .header("Content-Type", "application/json")
        .header("Accept", "application/json")
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(TodaysCalendarEventsResponse.class);
  }


  public Mono<TimeJournalsResponse> allTimeJournals(String sessionId, String date, Integer page, Integer perPage) {

    // GraphQL query as a String
    String query = """
            query allTimeJournals($page: Int, $perPage: Int, $date: ISO8601Date!) {
              allTimeJournals(page: $page, perPage: $perPage, date: $date) {
                totalCollection
                timeJournals {
                  id
                  date
                  category
                  workType
                  entryType
                  link
                  startTime
                  endTime
                  description
                  duration
                  isSubmitted
                  updatedAt
                  billingType
                  organisation { id name }
                  product { id name }
                  project { id name }
                  user { fullName }
                  task { id title taskId }
                  meetingId
                  meetingSummary
                  jiraTaskId
                  jiraTaskSummary
                }
              }
            }
        """;

    // GraphQL variables
    Map<String, Object> variables = Map.of(
        "date", date,
        "page", page != null ? page : 1,
        "perPage", perPage != null ? perPage : 50
    );

    // Full payload
    Map<String, Object> payload = Map.of(
        "query", query,
        "variables", variables
    );

    return webClient.post()
        .uri("/") // just the base /graphql
        .header("Content-Type", "application/json")
        .header("Cookie", "_session_id=" + sessionId) // ✅ important
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(TimeJournalsResponse.class) // map JSON to POJO
        .doOnError(err -> System.out.println("Error: " + err.getMessage()));
  }

  public Mono<CurrentUserOrganisationsResponse> getCurrentUserOrganisations(
      String sessionId
  ) {

    String query = """
            query currentUserOrganisations($category: String!) {
              currentUserOrganisations(category: $category) {
                id
                name
                products {
                  id
                  name
                  applicableBillingType
                  projects {
                    id
                    name
                    __typename
                  }
                  __typename
                }
                __typename
              }
            }
        """;

    // 👇 FIXED VARIABLE
    Map<String, Object> variables = new HashMap<>();
    variables.put("category", "member");

    Map<String, Object> payload = new HashMap<>();
    payload.put("operationName", "currentUserOrganisations");
    payload.put("query", query);
    payload.put("variables", variables);

    return webClient.post()
        .uri("https://wellday.app/graphql/")
        .header("Cookie", "_session_id=" + sessionId)
        .header("Content-Type", "application/json")
        .header("Accept", "application/json")
        .bodyValue(payload)
        .retrieve()
        .bodyToMono(CurrentUserOrganisationsResponse.class);
  }
}
