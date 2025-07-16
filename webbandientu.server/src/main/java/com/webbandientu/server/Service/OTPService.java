package com.webbandientu.server.Service;

public interface OTPService {
    boolean sendOTP(String email, String customMessage);
    boolean verifyOTP(String email, String otp);
    boolean resetPassword(String email, String otp, String newPassword);
}
