package com.example.test;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class TestApplication implements CommandLineRunner {
    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    public void run(String... args) {
        RestTemplate restTemplate = new RestTemplate();

        String registrationUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> registrationBody = new HashMap<>();
        registrationBody.put("name", "John Doe");         // Replace with your name
        registrationBody.put("regNo", "REG12347");        // Replace with your regNo
        registrationBody.put("email", "john@example.com");// Replace with your email

        ResponseEntity<Map> response = restTemplate.postForEntity(
                registrationUrl, registrationBody, Map.class);

        Map<String, Object> responseBody = response.getBody();
        String webhookUrl = (String) responseBody.get("webhook");
        String accessToken = (String) responseBody.get("accessToken");

        String sqlQuery = "SELECT P.AMOUNT AS SALARY, " +
                "CONCAT(E.FIRST_NAME, ' ', E.LAST_NAME) AS NAME, " +
                "TIMESTAMPDIFF(YEAR, E.DOB, CURDATE()) AS AGE, " +
                "D.DEPARTMENT_NAME FROM PAYMENTS P " +
                "JOIN EMPLOYEE E ON P.EMP_ID = E.EMP_ID " +
                "JOIN DEPARTMENT D ON E.DEPARTMENT = D.DEPARTMENT_ID " +
                "WHERE DAY(P.PAYMENT_TIME) != 1 " +
                "ORDER BY P.AMOUNT DESC LIMIT 1";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        Map<String, String> finalQueryBody = new HashMap<>();
        finalQueryBody.put("finalQuery", sqlQuery);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(finalQueryBody, headers);
        restTemplate.postForEntity(webhookUrl, request, String.class);

        System.out.println("SQL query submitted successfully.");
		
    }
}


