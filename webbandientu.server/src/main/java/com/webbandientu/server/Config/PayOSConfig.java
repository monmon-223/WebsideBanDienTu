package com.webbandientu.server.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.payos.PayOS;

@Configuration
public class PayOSConfig {

    @Bean
    public PayOS payOS() {
        String clientId = "70c9ed54-dd3d-4e57-9af6-bd7914480a0c";
        String apiKey = "609366e2-0ccb-410a-b12e-2a4ef8044f29";
        String checksumKey = "a2547fcf29102f9739ded0a70c483e301787fe17f33483439b3aa67d5dc6b88b";
        return new PayOS(clientId, apiKey, checksumKey);
    }
}
