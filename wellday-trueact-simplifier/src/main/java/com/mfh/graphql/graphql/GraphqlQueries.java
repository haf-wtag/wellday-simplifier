package com.mfh.graphql.graphql;

public final class GraphqlQueries {

    private GraphqlQueries() {}

    public static final String HELLO_QUERY = """
        query Hello($name: String) {
            hello(name: $name)
        }
        """;
}
