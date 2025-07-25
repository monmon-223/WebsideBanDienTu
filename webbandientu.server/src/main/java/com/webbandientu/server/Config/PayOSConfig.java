package com.webbandientu.server.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import vn.payos.PayOS;

@Configuration
public class PayOSConfig {

    private final String clientId = "350d7686-941a-4401-93eb-81f2d58bfeae";
    private final String apiKey = "b2d65694-bd36-4eb6-b704-8dab2519d338";
    private final String checksumKey = "8a5b4d9cb28b90e6809635b0903f65f85f1037b0306c3951da5464640f070248";

    @Bean
    public PayOS payOS() {
        return new PayOS(clientId, apiKey, checksumKey);
    }

    // ✅ Thêm getter để lấy checksumKey khi cần
    public String getChecksumKey() {
        return checksumKey;
    }
}
