package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.Map;
import java.util.HashMap;

@Component
public class StartupRunner implements CommandLineRunner {
    @Override
    public void run(String... args) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "Veeresh S M");
            requestBody.put("regNo", "U25UV22T043119");
            requestBody.put("email", "veeresh.sm@campusuvce.in");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(generateUrl, entity, Map.class);

            String webhookUrl = response.getBody().get("webhook").toString();
            String accessToken = response.getBody().get("accessToken").toString();
            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            String finalQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, FLOOR(DATEDIFF(CURRENT_DATE, e.DOB) / 365.25) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) <> 1 ORDER BY p.AMOUNT DESC LIMIT 1;";

            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.set("Authorization", accessToken); 

            Map<String, String> submitRequest = Map.of("finalQuery", finalQuery);
            HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submitRequest, submitHeaders);

            String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
            ResponseEntity<String> submitResponse = restTemplate.postForEntity(submitUrl, submitEntity, String.class);
            System.out.println("Submission response: " + submitResponse.getBody());

            System.exit(0);

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
