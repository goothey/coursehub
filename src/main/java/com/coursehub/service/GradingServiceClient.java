package com.coursehub.service;

import com.coursehub.dto.CourseGradeSummary;
import com.coursehub.dto.GradeSubmission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

// Talks to the Grading Service on port 8081 using RestTemplate.
// Short timeouts mean CourseHub fails quickly when the service is offline.
@Component
public class GradingServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public GradingServiceClient(@Value("${grading.service.url}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restTemplate = new RestTemplate(factory);
        this.baseUrl = baseUrl;
    }

    public List<CourseGradeSummary> fetchSummary() {
        CourseGradeSummary[] body = restTemplate.getForObject(
                baseUrl + "/api/grades/summary", CourseGradeSummary[].class);
        return body == null ? List.of() : Arrays.asList(body);
    }

    public void createGrade(GradeSubmission submission) {
        restTemplate.postForEntity(baseUrl + "/api/grades", submission, String.class);
    }
}
