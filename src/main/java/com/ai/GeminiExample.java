package com.ai;

import com.config.EnvConfig;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

/**
 * Example class demonstrating how to use Google AI Gemini with LangChain4j
 */
public class GeminiExample {

    private final ChatLanguageModel chatModel;

    public GeminiExample() {
        // Initialize Gemini chat model with API key from .env
        this.chatModel = GoogleAiGeminiChatModel.builder()
                .apiKey(EnvConfig.getGoogleAiApiKey())
                .modelName(EnvConfig.getGeminiModelName())
                .temperature(EnvConfig.getTemperature())
                .maxOutputTokens(EnvConfig.getMaxTokens())
                .build();
    }

    /**
     * Send a simple message to Gemini and get a response
     */
    public String chat(String message) {
        return chatModel.generate(message);
    }

    /**
     * Example usage
     */
    public static void main(String[] args) {
        GeminiExample gemini = new GeminiExample();

        // Example 1: Simple question
        String response1 = gemini.chat("What is the capital of Brazil?");
        System.out.println("Q: What is the capital of Brazil?");
        System.out.println("A: " + response1);
        System.out.println();

        // Example 2: Code generation
        String response2 = gemini.chat("Write a simple Java function to calculate factorial");
        System.out.println("Q: Write a simple Java function to calculate factorial");
        System.out.println("A: " + response2);
        System.out.println();

        // Example 3: Explanation
        String response3 = gemini.chat("Explain what LangChain4j is in one sentence");
        System.out.println("Q: Explain what LangChain4j is in one sentence");
        System.out.println("A: " + response3);
    }
}
