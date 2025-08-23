package com.webbandientu.server.Service.Impl;

import com.webbandientu.server.Entity.TaiKhoanEntity;
import com.webbandientu.server.Repository.TaiKhoanRepository;
import com.webbandientu.server.Service.OTPService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.text.NumberFormat;
import java.util.Locale;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;
import java.util.Optional;

@Service
public class OTPServiceImpl implements OTPService {

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private String generateOTP() {
        SecureRandom random = new SecureRandom();
        return String.format("%06d", random.nextInt(1_000_000));
    }
    
    

    private void sendEmail(String to, String subject, String otp, LocalDateTime expiryTime, String customMessage) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String formattedExpiry = expiryTime.toLocalTime().toString();

            String content = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #eee; padding: 20px; border-radius: 10px;">
                    <h2 style="color: #2d8cf0;">🔐 Yêu cầu đặt lại mật khẩu</h2>
                    <p>Chào bạn,</p>
                    <p>%s <strong>Tech Store</strong>.</p>
                    <p style="font-size: 18px;">Mã OTP của bạn là:</p>
                    <div style="font-size: 24px; font-weight: bold; background: #f1f1f1; padding: 10px 15px; display: inline-block; border-radius: 6px; color: #333;">%s</div>
                    <p style="margin-top: 10px; color: #555;">Mã có hiệu lực trong 5 phút (đến <strong>%s</strong>).</p>
                    <hr style="margin: 20px 0;">
                    <p style="font-size: 13px; color: #888;">Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email này.</p>
                    <p style="font-size: 13px; color: #aaa;">Trân trọng,<br>Đội ngũ Tech Store</p>
                </div>
            """.formatted(customMessage, otp, formattedExpiry);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true); // true = HTML
            mailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email OTP: " + e.getMessage());
        }
    }
    
 // import bổ sung
    

    // ...

    /** Gửi email voucher referral (50.000đ / hạn 1 tháng / 1 lần dùng) */
    @Override
    public void sendReferralVoucherEmail(String to,
                                         String voucherCode,
                                         long discountAmount,
                                         LocalDateTime expiryTime,
                                         String referrerDisplayName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String currency = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"))
                                          .format(discountAmount);
            String formattedExpiry = expiryTime.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"));

            String content = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto; border: 1px solid #eee; padding: 20px; border-radius: 10px;">
                    <h2 style="color: #2d8cf0;">🎁 Bạn nhận được voucher từ chương trình giới thiệu</h2>
                    <p>Xin chào,</p>
                    <p>Bạn vừa nhận được voucher trị giá <strong>%s</strong> từ chương trình giới thiệu bởi <strong>%s</strong>.</p>

                    <p style="font-size: 18px; margin-bottom: 8px;">Mã voucher:</p>
                    <div style="font-size: 24px; font-weight: bold; background: #f1f1f1; padding: 10px 15px; display: inline-block; border-radius: 6px; color: #333; letter-spacing: 2px;">
                        %s
                    </div>

                    <ul style="color: #555; margin-top: 12px; line-height: 1.6;">
                        <li>Giá trị: <strong>%s</strong></li>
                        <li>Hạn sử dụng: <strong>%s</strong></li>
                        <li>Số lần dùng: <strong>1</strong></li>
                    </ul>

                    <hr style="margin: 20px 0;">
                    <p style="font-size: 13px; color: #888;">Nếu bạn không mong đợi email này, vui lòng bỏ qua.</p>
                    <p style="font-size: 13px; color: #aaa;">Trân trọng,<br>Đội ngũ Tech Store</p>
                </div>
            """.formatted(currency, (referrerDisplayName == null ? "" : referrerDisplayName),
                          voucherCode, currency, formattedExpiry);

            helper.setTo(to);
            helper.setSubject("🎁 Voucher " + currency + " từ chương trình giới thiệu - Tech Store");
            helper.setText(content, true); // true = HTML

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Không thể gửi email voucher: " + e.getMessage());
        }
    }


    @Override
    public boolean sendOTP(String email, String customMessage) {
        Optional<TaiKhoanEntity> userOpt = taiKhoanRepository.findByEmailAndDaXoaFalse(email);
        if (userOpt.isPresent()) {
            TaiKhoanEntity user = userOpt.get();
            String otp = generateOTP();
            LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

            user.setOtpCode(otp);
            user.setOtpExpiration(expiry);
            user.setOtpVerified(false);
            taiKhoanRepository.save(user);

            sendEmail(email, "🔐 Mã OTP Xác Thực - Tech Store", otp, expiry, customMessage);
            return true;
        }
        return false;
    }


    @Override
    public boolean verifyOTP(String email, String otp) {
        return taiKhoanRepository.findByEmailAndDaXoaFalse(email)
            .filter(u -> u.getOtpCode() != null && u.getOtpCode().equals(otp))
            .filter(u -> u.getOtpExpiration() != null && u.getOtpExpiration().isAfter(LocalDateTime.now()))
            .isPresent();
    }

    @Override
    public boolean resetPassword(String email, String otp, String newPassword) {
        Optional<TaiKhoanEntity> userOpt = taiKhoanRepository.findByEmailAndDaXoaFalse(email);
        if (userOpt.isPresent()) {
            TaiKhoanEntity user = userOpt.get();
            if (user.getOtpCode() != null &&
                user.getOtpCode().equals(otp) &&
                user.getOtpExpiration() != null &&
                user.getOtpExpiration().isAfter(LocalDateTime.now())) {

                user.setMatKhau(passwordEncoder.encode(newPassword));
                user.setOtpCode(null);
                user.setOtpExpiration(null);
                user.setOtpVerified(true);
                taiKhoanRepository.save(user);
                return true;
            }
        }
        return false;
    }

    @Scheduled(fixedRate = 300000) // 5 phút
    public void cleanExpiredOTPs() {
        List<TaiKhoanEntity> expiredUsers = taiKhoanRepository.findAll()
            .stream()
            .filter(u -> u.getOtpExpiration() != null && u.getOtpExpiration().isBefore(LocalDateTime.now()))
            .toList();

        for (TaiKhoanEntity user : expiredUsers) {
            user.setOtpCode(null);
            user.setOtpExpiration(null);
            user.setOtpVerified(false);
            taiKhoanRepository.save(user);
        }
    }
}
