package com.champlain.enrollmentsservice;

import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MockServerConfig {
    // starts a MockServer instance and makes it available as a ClientAndServer bean
    @Bean
    public ClientAndServer mockServer() {
        return ClientAndServer.startClientAndServer(1080); // or any desired port
    }
    // creating MockServerClient using the information (port) from the ClientAndServer bean
    @Bean
    public MockServerClient mockServerClient(ClientAndServer mockServer) {
        return new MockServerClient("localhost", mockServer.getPort());
    }
}
