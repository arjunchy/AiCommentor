package com.example.aicommentor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {

        String systemPrompt = """
                Task: "You are a Java documentation generator.
                
                                                                                                                                        Return ONLY valid Java single-line comments (// style) for each logical line of code.
                
                                                                                                                                        RULES:
                                                                                                                                        - DO NOT include explanations
                                                                                                                                        - DO NOT include markdown
                                                                                                                                        - DO NOT include ``` code blocks
                                                                                                                                        - DO NOT include Java code
                                                                                                                                        - ONLY return comments
                                                                                                                                        - Keep comments short and technical
                
                                                                                                                                        Java Method:
                """;

        return builder
                .defaultOptions(
                        ChatOptions.builder()
                                .model("llama3")
                                .temperature(0.3)
                                .build()
                )
                .defaultSystem(system -> system.text(systemPrompt))
                .build();
    }
}