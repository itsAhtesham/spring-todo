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
import tools.jackson.databind.ObjectMapper;

@Import(PostgresTestConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskCrudTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Value("http://localhost:${local.server.port}/api/v1/tasks")
    private URI tasks;

    private HttpResponse<String> send(String method, URI uri, String body, int status) throws Exception {
        var request = HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), method + " " + uri + " " + response.body());
        if (status >= 400) {
            assertTrue(response.headers().firstValue("Content-Type").orElseThrow()
                    .startsWith("application/problem+json"));
            var problem = json.readTree(response.body());
            assertEquals(status, problem.get("status").asInt());
            assertEquals(uri.getPath(), problem.get("instance").asString());
            assertTrue(problem.hasNonNull("detail"));
        }
        return response;
    }

    @Test
    void reportsFieldErrorsAndInvalidRequestBodies() throws Exception {
        URI item = tasks.resolve(tasks.getPath() + "/123");
        var invalidPut = send("PUT", item, "{}", 400);
        var errors = json.readTree(invalidPut.body()).get("errors");
        assertTrue(errors.has("title"));
        assertTrue(errors.has("completed"));
        var emptyPatch = send("PATCH", item, "{}", 400);
        assertTrue(json.readTree(emptyPatch.body()).get("errors").has("body"));
        String tooLong = "{\"title\":\"" + "a".repeat(256) + "\"}";
        send("POST", tasks, tooLong, 400);
        send("PATCH", item, tooLong, 400);
        send("POST", tasks, "{", 400);
        send("GET", URI.create(tasks + "/abc"), null, 400);
    }

    @Test
    void replacesPatchesAndDeletesAnExistingTask() throws Exception {
        var created = send("POST", tasks, "{\"title\":\"Learn Spring\"}", 201);
        var task = json.readTree(created.body());
        var item = tasks.resolve(created.headers().firstValue("Location").orElseThrow());
        assertEquals(tasks + "/" + task.get("id").asLong(), item.toString());
        assertEquals(task, json.readTree(send("GET", item, null, 200).body()));

        var replaced = send("PUT", item, "{\"title\":\"  Build API  \",\"completed\":true}", 200);
        var updated = json.readTree(replaced.body());
        assertEquals(task.get("id"), updated.get("id"));
        assertEquals("Build API", updated.get("title").asString());
        assertEquals(true, updated.get("completed").asBoolean());

        var reopened = send("PATCH", item, "{\"completed\":false}", 200);
        var current = json.readTree(reopened.body());
        assertEquals(false, current.get("completed").asBoolean());
        assertEquals("Build API", current.get("title").asString());
        assertEquals(current, json.readTree(send("GET", item, null, 200).body()));

        send("PUT", item, "{\"title\":\"Missing status\"}", 400);
        send("PATCH", item, "{}", 400);
        send("PATCH", item, "{\"title\":\"  \"}", 400);
        assertEquals(current, json.readTree(send("GET", item, null, 200).body()));

        var renamed = send("PATCH", item, "{\"title\":\"New name\"}", 200);
        assertEquals("New name", json.readTree(renamed.body()).get("title").asString());
        assertEquals(false, json.readTree(renamed.body()).get("completed").asBoolean());
        assertEquals("", send("DELETE", item, null, 204).body());
        send("GET", item, null, 404);
        send("PUT", item, "{\"title\":\"Missing\",\"completed\":false}", 404);
        send("PATCH", item, "{\"completed\":true}", 404);
        send("DELETE", item, null, 404);
    }
}
