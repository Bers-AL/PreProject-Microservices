package ru.example.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.example.config.ApiProperties;
import ru.example.model.User;

import java.util.List;

@Component
public class UserApiClient {

    private final RestTemplate restTemplate;
    private final ApiProperties apiProperties;
    private String sessionCookie;

    public UserApiClient(RestTemplate restTemplate, ApiProperties apiProperties) {
        this.restTemplate = restTemplate;
        this.apiProperties = apiProperties;
    }

    public User[] getAllUsersAndStoreSession() {
        ResponseEntity<User[]> response = restTemplate.getForEntity(apiProperties.getUsersUrl(), User[].class);
        storeSessionCookie(response);
        return response.getBody();
    }

    public String createUser(User user) {
        HttpEntity<User> requestEntity = new HttpEntity<>(user, buildHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                apiProperties.getUsersUrl(),
                HttpMethod.POST,
                requestEntity,
                String.class
        );
        return response.getBody();
    }

    public String updateUser(User user) {
        HttpEntity<User> requestEntity = new HttpEntity<>(user, buildHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                apiProperties.getUsersUrl(),
                HttpMethod.PUT,
                requestEntity,
                String.class
        );
        return response.getBody();
    }

    public String deleteUser(Long id) {
        HttpEntity<Void> requestEntity = new HttpEntity<>(buildHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                apiProperties.getUsersUrl() + "/" + id,
                HttpMethod.DELETE,
                requestEntity,
                String.class
        );
        return response.getBody();
    }

    public String getSessionCookie() {
        return sessionCookie;
    }

    private void storeSessionCookie(ResponseEntity<?> response) {
        List<String> cookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);
        if (cookies == null || cookies.isEmpty()) {
            throw new IllegalStateException("Не удалось получить session id из заголовка Set-Cookie");
        }
        this.sessionCookie = cookies.get(0).split(";", 2)[0];
    }

    private HttpHeaders buildHeaders() {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            throw new IllegalStateException("Session cookie не инициализирована. Сначала вызовите getAllUsersAndStoreSession().");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.COOKIE, sessionCookie);
        return headers;
    }
}