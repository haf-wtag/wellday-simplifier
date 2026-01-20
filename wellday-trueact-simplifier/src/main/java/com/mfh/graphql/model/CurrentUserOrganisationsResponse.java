package com.mfh.graphql.model;

import java.util.List;

public record CurrentUserOrganisationsResponse(
        Data data
) {

    public record Data(
            List<Organisation> currentUserOrganisations
    ) {}

    public record Organisation(
            Long id,
            String name,
            List<Product> products,
            String __typename
    ) {}

    public record Product(
            Long id,
            String name,
            String applicableBillingType,
            List<Project> projects,
            String __typename
    ) {}

    public record Project(
            Long id,
            String name,
            String __typename
    ) {}
}
