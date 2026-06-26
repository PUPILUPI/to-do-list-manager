package ru.belov.todolistmanager.client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class ExternalTasksClient {

    private final RestClient restClient;
    private final ExternalTasksApiTokenProvider tokenProvider;

    public RestClient.RequestHeadersSpec<?> get(String uriTemplate, Object... uriVars) {
        return restClient.get()
                .uri(uriTemplate, uriVars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.getAccessToken());
    }

    public RestClient.RequestHeadersSpec<?> get(Function<UriBuilder, URI> uriBuilder) {
        return restClient.get()
                .uri(uriBuilder)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.getAccessToken());
    }

    public RestClient.RequestBodySpec post(String uriTemplate, Object... uriVars) {
        return restClient.post()
                .uri(uriTemplate, uriVars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.getAccessToken());
    }

    public RestClient.RequestHeadersSpec<?> delete(String uriTemplate, Object... uriVars) {
        return restClient.delete()
                .uri(uriTemplate, uriVars)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProvider.getAccessToken());
    }
}
