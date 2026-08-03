package com.example.MTO.config;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableCaching
public class ApiConfig {

    @Bean
    public RestTemplate restTemplate() {
        // 1. Настройка конфигурации сокета
        SocketConfig socketConfig = SocketConfig.custom()
                .setSoTimeout(Timeout.ofSeconds(10))  // Таймаут на чтение данных
                .build();

        // 2. Настройка конфигурации соединения
        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofSeconds(5))  // Таймаут установки соединения
                .setSocketTimeout(Timeout.ofSeconds(10))  // Таймаут сокета (чтение/запись)
                .build();

        // 3. Создание пула соединений с настройками
        PoolingHttpClientConnectionManager connectionManager =
                PoolingHttpClientConnectionManagerBuilder.create()
                        .setDefaultSocketConfig(socketConfig)
                        .setDefaultConnectionConfig(connectionConfig)
                        .setMaxConnTotal(100)          // Максимальное общее количество соединений
                        .setMaxConnPerRoute(20)        // Максимальное количество соединений на хост
                        .setConnectionTimeToLive(TimeValue.ofSeconds(60))  // Время жизни соединения
                        .build();

        // 4. Настройка конфигурации запросов
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofSeconds(5))  // Таймаут получения соединения из пула
                .setResponseTimeout(Timeout.ofSeconds(10))         // Таймаут получения ответа
                .build();

        // 5. Создание HTTP-клиента
        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections()     // Автоматическое удаление устаревших соединений
                .evictIdleConnections(TimeValue.ofSeconds(30))  // Удаление неактивных соединений
                .build();

        // 6. Создание фабрики запросов Spring
        HttpComponentsClientHttpRequestFactory factory =
                new HttpComponentsClientHttpRequestFactory(httpClient);

        // 7. Создание RestTemplate
        return new RestTemplate(factory);
    }
}