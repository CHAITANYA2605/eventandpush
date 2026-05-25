package com.trackercom.mainbackend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanyControllerTest {

    @Test
    void regenerateAppIdRouteIsDeclared() throws Exception {
        RequestMapping baseMapping = CompanyController.class.getAnnotation(RequestMapping.class);
        PostMapping postMapping = CompanyController.class
                .getMethod("regenerateAppId", String.class)
                .getAnnotation(PostMapping.class);

        assertTrue(Arrays.asList(baseMapping.value()).contains("/api/v1/companies"));
        assertTrue(Arrays.asList(postMapping.value()).contains("/{companyId}/app-id/regenerate"));
    }

    @Test
    void appIdRouteAliasIsDeclared() throws Exception {
        PostMapping postMapping = CompanyController.class
                .getMethod("rotateAppId", String.class)
                .getAnnotation(PostMapping.class);

        assertTrue(Arrays.asList(postMapping.value()).contains("/{companyId}/app-id"));
    }
}
