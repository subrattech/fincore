
package com.coolcoder.transaction_service.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class WalletCommunicationService {

    private static final Logger log =
            LoggerFactory.getLogger(WalletCommunicationService.class);

    private final RestClient restClient;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
    private final RetryRegistry retryRegistry;

    public WalletCommunicationService(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder,
            CircuitBreakerFactory<?, ?> circuitBreakerFactory,
            RetryRegistry retryRegistry) {

        this.restClient = restClientBuilder.build();
        this.circuitBreakerFactory = circuitBreakerFactory;
        this.retryRegistry = retryRegistry;

        // Register Retry event listener
        this.retryRegistry.retry("walletService")
        .getEventPublisher()
        .onRetry(event -> log.warn("Retry attempt #{} due to: {}",
                event.getNumberOfRetryAttempts(),
                event.getLastThrowable().toString()));
    }

    public String getWalletStatus() {

        Retry retry = retryRegistry.retry("walletService");

        return circuitBreakerFactory.create("walletService")
                .run(
                        Retry.decorateSupplier(
                                retry,
                                () -> restClient.get()
                                        .uri("http://wallet-service/api/wallets/status")
                                        .retrieve()
                                        .body(String.class)
                        ),
                        throwable -> {
                            log.error(
                                    "Wallet Service call failed: {}",
                                    throwable.getMessage()
                            );
                            return "Wallet Service is temporarily unavailable";
                        }
                );
    }

    public String getWalletBalance() {

        return restClient.get()
                .uri("http://wallet-service/api/wallets/balance")
                .retrieve()
                .body(String.class);
    }
}
