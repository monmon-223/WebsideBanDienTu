package com.webbandientu.server.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.payos.PayOS;
import vn.payos.type.CheckoutResponseData;
import vn.payos.type.ItemData;
import vn.payos.type.PaymentData;

@Service
public class PayOSService {

    @Autowired
    private PayOS payOS;

    public String createPaymentUrl(Long orderCode, Long amount, String description, String returnUrl, String cancelUrl) throws Exception {
        // Item demo, có thể chỉnh
        ItemData item = ItemData.builder()
                .name("Đơn hàng điện tử")
                .quantity(1)
                .price(amount.intValue())
                .build();

        PaymentData paymentData = PaymentData.builder()
                .orderCode(orderCode)
                .amount(amount.intValue())
                .description(description)
                .returnUrl(returnUrl)
                .cancelUrl(cancelUrl)
                .item(item)
                .build();

        CheckoutResponseData response = payOS.createPaymentLink(paymentData);
        return response.getCheckoutUrl();
    }
}
