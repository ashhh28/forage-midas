package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Transaction;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class IncentiveClient {

    private static final String URL = "http://localhost:8080/incentive";
    private final RestTemplate restTemplate = new RestTemplate();

    public int getIncentive(Transaction transaction) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Transaction> request = new HttpEntity<>(transaction, headers);

        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(URL, request, Map.class);

            if (response.getBody() != null && response.getBody().get("amount") != null) {
                return (int) response.getBody().get("amount");
            }

        } catch (Exception e) {
            System.out.println("Incentive API error: " + e.getMessage());
        }

        return 0;
    }
}
