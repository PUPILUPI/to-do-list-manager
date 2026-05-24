package ru.belov.todolistmanager.advice;


import lombok.NonNull;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;

@RestControllerAdvice
public class TaskResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            @NonNull MethodParameter returnType,
            @NonNull MediaType selectedContentType,
            @NonNull Class selectedConverterType,
            ServerHttpRequest request,
            @NonNull ServerHttpResponse response
    ) {

        if (request.getURI().getPath().equals("/api/v1/tasks")) {
            if (body instanceof java.util.List<?> list) {
                response.getHeaders().add("X-Total-Count", String.valueOf(list.size()));
            }
        }

        return body;
    }
}
