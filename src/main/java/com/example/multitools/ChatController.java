package com.example.multitools;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;
    private final CalculatorTools calculatorTools;
    private final DateTimeTools dateTimeTools;
    private final UnitConversionTools unitConversionTools;

    public ChatController(
            ChatClient.Builder chatClientBuilder,
            CalculatorTools calculatorTools,
            DateTimeTools dateTimeTools,
            UnitConversionTools unitConversionTools) {
        this.calculatorTools = calculatorTools;
        this.dateTimeTools = dateTimeTools;
        this.unitConversionTools = unitConversionTools;
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a helpful assistant. Use the provided tools when a request needs "
                        + "a calculation, current date/time, or unit conversion. Never invent a tool result. "
                        + "Explain the result briefly and clearly.")
                .build();
    }

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        try {
            String reply = chatClient.prompt()
                    .user(request.message())
                    .tools(calculatorTools, dateTimeTools, unitConversionTools)
                    .call()
                    .content();

            if (reply == null || reply.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The model returned an empty response.");
            }
            return new ChatResponse(reply);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            logger.error("Chat request failed. Check the API key, model configuration, and server logs.", exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "The chat request failed; check the application log.", exception);
        }
    }
}
