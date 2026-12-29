package com.supportsphere.service;

import com.supportsphere.model.SupportCase;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationService {
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public CompletableFuture<String> notifyCustomer(SupportCase supportCase, String message) {
        return CompletableFuture.supplyAsync(() -> {
            pause(300);
            return "Email to " + supportCase.getCustomer().getEmail() + ": " + message;
        }, executor);
    }

    public void shutdown() { executor.shutdown(); }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}