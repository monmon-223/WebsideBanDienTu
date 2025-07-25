package com.webbandientu.server.Config;

import org.springframework.stereotype.Component;

@Component
public class VnPayConfig {
    private final String tmnCode = "C7KRUIJJ";
    private final String hashSecret = "KSF51YZS8S2N48TQAX922ED266GJXJ28";
    private final String vnpUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private final String returnUrl = "https://ryoseller.id.vn/vnpay/callback";

    public String getTmnCode() { return tmnCode; }
    public String getHashSecret() { return hashSecret; }
    public String getVnpUrl() { return vnpUrl; }
    public String getReturnUrl() { return returnUrl; }
}
