package com.example.huynhducdatb4.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/error")
public class ExceptionController {
    @GetMapping
    public String handleError(@NotNull HttpServletRequest request) {
        return Optional
                .ofNullable(request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE))
                .map(status -> Integer.parseInt(status.toString()))
                .map(status -> Integer.parseInt(status.toString()))
                .map(status -> {
                    if (status == 404 || status == 500 || status == 403) {
                        return "error/" + status;
                    }
                    return "error/404"; // default to 404 view for unknown statuses
                })
                .orElse("error/404");
    }
}
