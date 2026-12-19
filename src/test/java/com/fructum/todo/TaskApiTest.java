package com.fructum.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import tools.jackson.databind.ObjectMapper;

@Import(PostgresTestConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskApiTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Value("http://localhost:${local.server.port}/api/v1/tasks")
    private URI tasks;

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String body) throws Exception {
        return send(HttpRequest.newBuilder(tasks)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build());
    }

    @Test
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.BEFORE_METHOD)
    void createsTasksAndListsThemInInsertionOrder() throws Exception {
        var get = HttpRequest.newBuilder(tasks).GET().build();
        var initial = send(get);
        assertEquals(200, initial.statusCode());
        assertTrue(initial.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        assertEquals("[]", initial.body());

        var first = post("""
                {"title":"  Learn Spring  "}
                """);
        assertEquals(201, first.statusCode());
        assertEquals(json.readTree("""
                {"id":1,"title":"Learn Spring","completed":false}
                """), json.readTree(first.body()));

        var second = post("""
                {"title":"Build APIs"}
                """);
        assertEquals(201, second.statusCode());
        assertEquals(2, json.readTree(second.body()).get("id").asLong());

        var listed = send(get);
        assertEquals(200, listed.statusCode());
        assertEquals(json.readTree("[" + first.body() + "," + second.body() + "]"), json.readTree(listed.body()));
    }

    @Test
    void rejectsMissingOrBlankTitles() throws Exception {
        assertEquals(400, post("{}").statusCode());
        assertEquals(400, post("{\"title\":\"   \"}").statusCode());
    }
}
