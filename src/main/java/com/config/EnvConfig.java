package com.config;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Configuration class to load environment variables from .env file
 */
public class EnvConfig {
    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    /**
     * Get Google AI API Key
     */
    public static String getGoogleAiApiKey() {
        return dotenv.get("GOOGLE_AI_API_KEY");
    }

    /**
     * Get Gemini model name (default: gemini-1.5-flash)
     */
    public static String getGeminiModelName() {
        return dotenv.get("GEMINI_MODEL_NAME", "gemini-1.5-flash");
    }

    /**
     * Get temperature setting (default: 0.7)
     */
    public static double getTemperature() {
        String temp = dotenv.get("GEMINI_TEMPERATURE", "0.7");
        return Double.parseDouble(temp);
    }

    /**
     * Get max tokens (default: 1000)
     */
    public static int getMaxTokens() {
        String tokens = dotenv.get("GEMINI_MAX_TOKENS", "1000");
        return Integer.parseInt(tokens);
    }

    /**
     * Get any environment variable
     */
    public static String get(String key) {
        return dotenv.get(key);
    }

    // LLM Provider Configuration
    public static String getLlmProvider() {
        return dotenv.get("LLM_PROVIDER", "gemini"); // Default to gemini
    }

    public static String getOpenAiApiKey() {
        return dotenv.get("OPENAI_API_KEY");
    }

    public static String getOpenAiModelName() {
        return dotenv.get("OPENAI_MODEL_NAME", "gpt-3.5-turbo");
    }

    /**
     * Get environment variable with default value
     */
    public static String get(String key, String defaultValue) {
        return dotenv.get(key, defaultValue);
    }

    // PostgreSQL Configuration
    public static String getPostgresUrl() {
        return dotenv.get("POSTGRES_URL", "jdbc:postgresql://localhost:5432/searchai");
    }

    public static String getPostgresUser() {
        return dotenv.get("POSTGRES_USER", "searchai");
    }

    public static String getPostgresPassword() {
        return dotenv.get("POSTGRES_PASSWORD", "searchai123");
    }

    public static String getPostgresHost() {
        return dotenv.get("POSTGRES_HOST", "localhost");
    }

    public static int getPostgresPort() {
        String port = dotenv.get("POSTGRES_PORT", "5432");
        return Integer.parseInt(port);
    }

    public static String getPostgresDb() {
        return dotenv.get("POSTGRES_DB", "searchai");
    }
}
