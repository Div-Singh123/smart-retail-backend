package com.infy.project.smart_retail.utility;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class ErrorMessageSource {
    private final Environment env;

    public ErrorMessageSource(Environment env) {
        this.env = env;
    }

    public String get(String key) {
        String message = env.getProperty(key);
        if (message == null)
            throw new IllegalStateException("Missing error message for key: " + key);
        return message;
    }
}
