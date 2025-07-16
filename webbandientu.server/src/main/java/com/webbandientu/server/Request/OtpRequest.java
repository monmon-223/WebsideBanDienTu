package com.webbandientu.server.Request;

import lombok.Data;

public class OtpRequest {

    @Data
    public static class SendOtpRequest {
        private String email;
        private String customMessage;
    }

    @Data
    public static class VerifyOtpRequest {
        private String email;
        private String otp;
    }

    @Data
    public static class ResetPasswordRequest {
        private String email;
        private String otp;
        private String newPassword;
    }
}
