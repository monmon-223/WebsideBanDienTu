package com.webbandientu.server.Service;

import java.time.LocalDateTime;

public interface OTPService {
    boolean sendOTP(String email, String customMessage);
    boolean verifyOTP(String email, String otp);
    boolean resetPassword(String email, String otp, String newPassword);
    void sendReferralVoucherEmail(String to,
            String voucherCode,
            long discountAmount,
            LocalDateTime expiryTime,
            String referrerDisplayName);
}
