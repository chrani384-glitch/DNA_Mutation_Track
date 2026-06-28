package com.dnamutation.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.dnamutation.MainApp;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ApiService {

    private final ObjectMapper jackson = new ObjectMapper();

    public boolean isBackendAlive() {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet req = new HttpGet(MainApp.BACKEND_URL + "/api/health");
            return client.execute(req, r -> r.getCode() == 200);
        } catch (IOException e) {
            return false;
        }
    }

    public JsonNode analyze(String seq1, String seq2) throws IOException {
        ObjectNode body = jackson.createObjectNode();
        body.put("sequence1", seq1);
        body.put("sequence2", seq2);

        String json = jackson.writeValueAsString(body);

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost req = new HttpPost(MainApp.BACKEND_URL + "/api/analyze");
            req.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));
            String response = client.execute(req, r -> {
                int code = r.getCode();
                String resp = new String(
                    r.getEntity().getContent().readAllBytes(),
                    StandardCharsets.UTF_8
                );
                if (code != 200) throw new IOException("Error " + code + ": " + resp);
                return resp;
            });
            JsonNode root = jackson.readTree(response);
            if (!root.get("success").asBoolean()) {
                throw new IOException(root.get("error").asText());
            }
            return root.get("result");
        }
    }
}