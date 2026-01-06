package com;

import com.service.RagService;
import com.service.RagServiceImpl;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Initialize the Service
        RagService ragService = new RagServiceImpl();

        System.out.println("==================================================");
        System.out.println("   RAG Service - Semantic Cache & Hybrid Search   ");
        System.out.println("==================================================");

        // Optional: Index Document on startup (or check if exists)
        String pdfPath = "src/main/resources/[SELO FISCAL] Definições Relativas às Gráficas - Sistema - v2.6 (H).pdf";
        // ragService.indexDocument(pdfPath); // Uncomment to re-index

        // Interactive Loop
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\n>>> Enter your question (or 'exit'): ");

                if (!scanner.hasNextLine())
                    break; // Exit on EOF
                String input = scanner.nextLine();

                if ("exit".equalsIgnoreCase(input)) {
                    break;
                }

                if (input.trim().isEmpty())
                    continue;

                long startTime = System.currentTimeMillis();
                try {
                    String answer = ragService.ask(input);
                    long duration = System.currentTimeMillis() - startTime;

                    System.out.println("\nANSWER (" + duration + "ms):");
                    System.out.println(answer);
                } catch (Exception e) {
                    System.err.println("Error processing question: " + e.getMessage());
                }
                System.out.println("--------------------------------------------------");
            }
        }
    }
}