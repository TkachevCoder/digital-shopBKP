package com.diplom.digital_shop.gateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Configuration
public class LoggingFilter {

    private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

    @Bean
    @Order(-1)
    public GlobalFilter loggingGlobalFilter() {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            log.info("→ {} {}", request.getMethod(), request.getURI());

            return chain.filter(exchange)
                    .then(Mono.fromRunnable(() -> {
                        log.info("← {} {} - {}",
                                request.getMethod(),
                                request.getURI(),
                                exchange.getResponse().getStatusCode());
                    }));
        };
    }
}