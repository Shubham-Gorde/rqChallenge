package com.reliaquest.api.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class HttpClient {
    private final WebClient webClient;

    public HttpClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public <R> R get(String uri, ParameterizedTypeReference
            <R> responseType) {
        return webClient
                .get()
                .uri(uri)
                .retrieve()
                .bodyToMono(responseType)
                .block();
    }

    public <S, T, R> R post(String uri, ParameterizedTypeReference<S> requestClass, T requestBody, ParameterizedTypeReference<R> responseClass) {
        return webClient
                .post()
                .uri(uri)
                .body(Mono.just(requestBody), requestClass)
                .retrieve()
                .bodyToMono(responseClass)
                .block();
    }

    public <S, T> T delete(String uri, S requestBody, ParameterizedTypeReference<S> requestBodyClass, ParameterizedTypeReference<T> responseClass) {
        return webClient
                .method(HttpMethod.DELETE)
                .uri(uri)
                .body(Mono.just(requestBody), requestBodyClass)
                .retrieve()
                .bodyToMono(responseClass)
                .block();
    }

}
