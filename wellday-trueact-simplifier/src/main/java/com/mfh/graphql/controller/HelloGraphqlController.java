package com.mfh.graphql.controller;

import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class HelloGraphqlController {

    @QueryMapping
    public String hello(@Argument String name, DataFetchingEnvironment env) {
        // Session ID passed via header (e.g. X-Session-Id)
        String sessionId = env.getGraphQlContext().get("SESSION_ID");
        return "Hello " + (name != null ? name : "World") + " | sessionId=" + sessionId;
    }
}
