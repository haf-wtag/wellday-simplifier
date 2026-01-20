package com.mfh.graphql.config;

import org.springframework.core.annotation.Order;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

@Component
@Order(0)
public class SessionGraphQlInterceptor implements WebGraphQlInterceptor {

  @Override
  public Mono<WebGraphQlResponse> intercept(WebGraphQlRequest request, Chain chain) {
    String sessionId = request.getHeaders()
        .getFirst("X-Session-Id");

    if (sessionId != null) {
      request.configureExecutionInput((executionInput, builder) -> {
        builder.graphQLContext(ctx -> ctx.put("SESSION_ID", sessionId));
        return builder.build();
      });
    }

    return chain.next(request);
  }
}
