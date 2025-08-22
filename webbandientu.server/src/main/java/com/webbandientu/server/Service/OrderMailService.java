package com.webbandientu.server.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.webbandientu.server.DTO.DonHangResponseDTO;
import com.webbandientu.server.DTO.SanPhamDonHangDTO;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class OrderMailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from:noreply@tech-store.io.vn}")
    private String defaultFrom;

    // Dùng để tạo link “Theo dõi đơn hàng” & “Tiếp tục mua sắm”
    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Async
    public void sendOrderPlacedEmail(String to, DonHangResponseDTO order, boolean isPaid, String paymentUrlIfAny) {
        String subject = isPaid
                ? "Thanh toán thành công (Tech Store) – Đơn hàng #" + order.getMaDonHang()
                : "Đặt hàng thành công (Tech Store) – Đơn hàng #" + order.getMaDonHang();
        String html = buildOrderPlacedHtml(order, to, isPaid, paymentUrlIfAny);
        sendHtml(to, subject, html);
    }

    @Async
    public void sendPaymentStatusEmail(String to, String maDonHang, boolean paid) {
        String title = paid ? "Thanh toán thành công" : "Thanh toán không thành công";
        String statusText = paid ? "đã được thanh toán" : "chưa được thanh toán";
        String subject = paid
                ? "Thanh toán thành công – Đơn hàng #" + maDonHang
                : "Thanh toán không thành công – Đơn hàng #" + maDonHang;

        String html = """
            <div style="font-family:Inter,Arial,sans-serif;max-width:640px;margin:auto">
              <h2 style="margin:0 0 8px 0">%s</h2>
              <p>Đơn hàng <b>#%s</b> của bạn %s.</p>
              <p>Nếu cần hỗ trợ, vui lòng phản hồi email này hoặc liên hệ hotline <b>1900 123 456</b>.</p>
              <hr style="border:none;border-top:1px solid #eee;margin:16px 0"/>
              <p style="font-size:12px;color:#888">TechStore • Đây là email tự động, vui lòng không trả lời.</p>
            </div>
        """.formatted(
                title,
                escape(maDonHang),
                statusText
        );
        sendHtml(to, subject, html);
    }

    private void sendHtml(String to, String subject, String html) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    msg, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());
            helper.setFrom(defaultFrom);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(msg);
        } catch (MessagingException e) {
            // log nhẹ, không chặn luồng đặt hàng
            e.printStackTrace();
        }
    }

    /**
     * HTML email “giống” thiết kế mẫu: gradient header, card trắng, sections, nút CTA.
     * Không dùng Tailwind/JS; tất cả style inline để tương thích email client.
     */
    private String buildOrderPlacedHtml(DonHangResponseDTO o, String toEmail, boolean isPaid, String paymentUrl) {
        String maDon = safe(o.getMaDonHang());
        String createdAt = o.getNgayTao() != null
                ? o.getNgayTao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "";
        String statusBadge = mapStatus(o.getTrangThai(), isPaid, paymentUrl);

        // Ước lượng giao hàng 3-5 ngày
        String etaRange = "";
        if (o.getNgayTao() != null) {
            LocalDate d3 = o.getNgayTao().toLocalDate().plusDays(3);
            LocalDate d5 = o.getNgayTao().toLocalDate().plusDays(5);
            DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            etaRange = df.format(d3) + " - " + df.format(d5);
        }

        String trackingUrl = frontendBaseUrl.replaceAll("/+$", "") + "/khach-hang/don-hang";
        String shopHomeUrl = frontendBaseUrl.replaceAll("/+$", "");
        String supportUrl = frontendBaseUrl.replaceAll("/+$", "") + "/support";

        // Bảng sản phẩm
        String itemsBlock = buildItemsTable(o);

        // Khối thanh toán online (nếu có link và chưa thanh toán)
        String payBlock = "";
        if (paymentUrl != null && !paymentUrl.isBlank() && !isPaid) {
            payBlock = """
              <div style="margin:16px 0;padding:12px;border:1px dashed #2563eb;border-radius:12px;background:#f8fbff">
                <p style="margin:0 0 8px 0">Bạn đã chọn thanh toán online. Bấm nút bên dưới để hoàn tất thanh toán:</p>
                <p style="margin:0">
                  <a href="%s" target="_blank"
                     style="display:inline-block;background:linear-gradient(135deg,#667eea 0%%,#764ba2 100%%);color:#fff;text-decoration:none;
                            padding:12px 18px;border-radius:10px;font-weight:600">
                    Thanh toán ngay
                  </a>
                </p>
              </div>
            """.formatted(escape(paymentUrl));
        }

        String headerTitle = isPaid ? "Thanh toán thành công!" : "Đặt hàng thành công!";

        return """
        		<!DOCTYPE html>
        		<html lang="vi">
        		  <head>
        		    <meta charset="UTF-8">
        		    <title>Đặt hàng thành công</title>
        		    <meta name="x-apple-disable-message-reformatting">
        		    <meta name="format-detection" content="telephone=no, date=no, address=no, email=no">
        		    <style>
        		      /* Mobile tweak (được nhiều client hỗ trợ) */
        		      @media only screen and (max-width: 620px) {
        		        .container { width: 100%% !important; }
        		        .p-24 { padding:16px !important; }
        		        .btn { display:block !important; width:100%% !important; }
        		      }
        		      /* Dark-mode hint (một số client hỗ trợ) */
        		      @media (prefers-color-scheme: dark) {
        		        .bg-body { background:#0b0f15 !important; }
        		        .card { background:#111827 !important; color:#e5e7eb !important; }
        		        .muted { color:#9ca3af !important; }
        		        .hr { border-color:#1f2937 !important; }
        		      }
        		    </style>
        		  </head>
        		  <body class="bg-body" style="margin:0;background:#f3f4f6;">
        		    <center role="article" aria-roledescription="email" lang="vi" style="width:100%%;background:#f3f4f6;">
        		      <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%">
        		        <tr>
        		          <td align="center" style="padding:16px;">
        		            <!-- Container -->
        		            <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="600" class="container" style="width:600px;max-width:600px;background:#ffffff;border-radius:16px;overflow:hidden;box-shadow:0 20px 40px rgba(0,0,0,0.08);">
        		              <!-- Header -->
        		              <tr>
        		                <td align="center" style="background:#10b981;color:#ffffff;padding:28px 20px;">
        		                  <div style="font-size:42px;line-height:1.2;margin-bottom:8px;">✅</div>
        		                  <h1 style="margin:0 0 4px 0;font-size:22px;line-height:1.3;font-weight:700;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;">%s</h1>
        		                  <p style="margin:0;font-size:14px;line-height:1.5;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;color:#f0fdf4;">
        		                    Cảm ơn bạn đã mua sắm tại TechStore
        		                  </p>
        		                </td>
        		              </tr>

        		              <tr>
        		                <td class="p-24" style="padding:24px;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;color:#111827;">
        		                  <!-- Order Info -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="margin-bottom:20px;">
        		                    <tr>
        		                      <td style="background:#eff6ff;border-left:4px solid #60a5fa;padding:16px;border-radius:12px;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%">
        		                          <tr>
        		                            <td valign="top" width="24" style="font-size:18px;">📦</td>
        		                            <td>
        		                              <div style="font-size:16px;font-weight:700;margin-bottom:4px;">Thông tin đơn hàng</div>
        		                              <div style="font-size:14px;color:#374151;">
        		                                Mã đơn hàng:
        		                                <span style="font-family:ui-monospace,Menlo,Consolas,monospace;font-weight:700;color:#2563eb">#%s</span>
        		                              </div>
        		                            </td>
        		                          </tr>
        		                        </table>

        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="margin-top:10px;font-size:13px;color:#374151;">
        		                          <tr>
        		                            <td style="padding:4px 0;">
        		                              <span style="color:#6b7280;">Ngày đặt:</span>
        		                              <span style="font-weight:600;margin-left:6px;">%s</span>
        		                            </td>
        		                            <td style="padding:4px 0;" align="right">
        		                              <span style="color:#6b7280;">Trạng thái:</span>
        		                              <span style="margin-left:6px;display:inline-block;padding:4px 10px;border-radius:999px;background:#dcfce7;color:#166534;font-weight:700;font-size:12px;">%s</span>
        		                            </td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                  </table>

        		                  <!-- Customer Info -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="margin-bottom:20px;">
        		                    <tr>
        		                      <td style="padding-bottom:8px;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0">
        		                          <tr>
        		                            <td width="24" style="font-size:18px;">👤</td>
        		                            <td><div style="font-size:16px;font-weight:700;">Thông tin khách hàng</div></td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                    <tr>
        		                      <td style="background:#f9fafb;border:1px solid #e5e7eb;border-radius:12px;padding:12px;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="font-size:14px;color:#374151;">
        		                          <tr>
        		                            <td valign="top" style="padding:4px 0;">
        		                              Email:
        		                              <span style="font-weight:600;color:#111827;">%s</span>
        		                            </td>
        		                          </tr>
        		                          <tr>
        		                            <td valign="top" style="padding:4px 0;">
        		                              Địa chỉ:
        		                              <span style="font-weight:600;color:#111827;">%s</span>
        		                            </td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                  </table>

        		                  <!-- Order Items -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="margin-bottom:20px;">
        		                    <tr>
        		                      <td style="padding-bottom:8px;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0">
        		                          <tr>
        		                            <td width="24" style="font-size:18px;">🛍️</td>
        		                            <td><div style="font-size:16px;font-weight:700;">Sản phẩm đã đặt</div></td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                    <tr>
        		                      <td>
        		                        %s
        		                        <!-- Gợi ý: itemsBlock là <table> các dòng sản phẩm, tránh dùng flex -->
        		                      </td>
        		                    </tr>
        		                  </table>

        		                  <!-- Delivery Info -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="margin-bottom:20px;">
        		                    <tr>
        		                      <td style="padding-bottom:8px;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0">
        		                          <tr>
        		                            <td width="24" style="font-size:18px;">🚚</td>
        		                            <td><div style="font-size:16px;font-weight:700;">Thông tin giao hàng</div></td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                    <tr>
        		                      <td style="background:#fffbeb;border:1px solid #fef3c7;padding:12px;border-radius:12px;font-size:14px;color:#374151;">
        		                        <div style="margin-bottom:6px;">
        		                          <span style="color:#92400e;font-weight:700;">Dự kiến giao hàng:</span>
        		                          <span style="margin-left:8px;font-weight:700;color:#111827;">%s</span>
        		                        </div>
        		                        <div class="muted" style="color:#6b7280;font-size:13px;">
        		                          Đơn hàng sẽ được giao trong 3–5 ngày làm việc. Bạn sẽ nhận thông báo khi đơn được vận chuyển.
        		                        </div>
        		                      </td>
        		                    </tr>
        		                  </table>

        		                  <!-- Pay Block (optional) -->
        		                  %s

        		                  <!-- Actions -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%">
        		                    <tr>
        		                      <td align="center" style="padding-top:4px;">
        		                        <!-- Bulletproof button (Theo dõi đơn hàng) -->
        		                        <!--[if mso]>
        		                        <v:roundrect xmlns:v="urn:schemas-microsoft-com:vml" xmlns:w="urn:schemas-microsoft-com:office:word"
        		                          href="%s" style="height:48px;v-text-anchor:middle;width:320px;" arcsize="18%%" stroke="f" fillcolor="#6366f1">
        		                          <w:anchorlock/>
        		                          <center style="color:#ffffff;font-family:Segoe UI,Arial,sans-serif;font-size:16px;font-weight:bold;">
        		                            📍 Theo dõi đơn hàng
        		                          </center>
        		                        </v:roundrect>
        		                        <![endif]-->
        		                        <!--[if !mso]><!-- -->
        		                        <a class="btn" href="%s" target="_blank"
        		                           style="display:inline-block;max-width:320px;padding:14px 18px;border-radius:12px;background:#6366f1;color:#ffffff;text-decoration:none;font-weight:700;font-size:16px;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;text-align:center;">
        		                          📍 Theo dõi đơn hàng
        		                        </a>
        		                        <!--<![endif]-->
        		                      </td>
        		                    </tr>
        		                    <tr>
        		                      <td align="center" style="padding:12px 0;">
        		                        <table role="presentation" cellpadding="0" cellspacing="0" border="0">
        		                          <tr>
        		                            <td style="padding:6px;">
        		                              <a href="%s" target="_blank"
        		                                 style="display:inline-block;padding:10px 16px;border:2px solid #e5e7eb;border-radius:12px;color:#374151;text-decoration:none;font-weight:700;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;">
        		                                📞 Liên hệ hỗ trợ
        		                              </a>
        		                            </td>
        		                            <td style="padding:6px;">
        		                              <a href="%s" target="_blank"
        		                                 style="display:inline-block;padding:10px 16px;border:2px solid #e5e7eb;border-radius:12px;color:#374151;text-decoration:none;font-weight:700;font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial;">
        		                                🛍️ Tiếp tục mua sắm
        		                              </a>
        		                            </td>
        		                          </tr>
        		                        </table>
        		                      </td>
        		                    </tr>
        		                  </table>

        		                  <hr class="hr" style="border:none;border-top:1px solid #e5e7eb;margin:20px 0;">
        		                  <!-- Footer -->
        		                  <table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%%" style="color:#6b7280;font-size:13px;">
        		                    <tr>
        		                      <td align="center" style="padding:8px 12px;">
        		                        <div style="font-weight:700;color:#111827;">Cảm ơn bạn đã mua sắm!</div>
        		                        <div class="muted" style="color:#9ca3af;margin-top:6px;">Nếu có bất kỳ thắc mắc nào, vui lòng liên hệ với chúng tôi</div>
        		                        <div style="margin-top:8px;color:#374151;">
        		                          <span>📧 support@tech-store.io.vn</span> &nbsp;|&nbsp;
        		                          <span>📞 1900 123 456</span> &nbsp;|&nbsp;
        		                          <span>🌐 tech-store.io.vn</span>
        		                        </div>
        		                        <div class="muted" style="margin-top:10px;color:#9ca3af;font-size:12px;">
        		                          © %s TechStore. Tất cả quyền được bảo lưu.
        		                        </div>
        		                      </td>
        		                    </tr>
        		                  </table>

        		                </td>
        		              </tr>

        		            </table>
        		            <!-- /Container -->
        		          </td>
        		        </tr>
        		      </table>
        		    </center>
        		  </body>
        		</html>
        		""".formatted(
        		    headerTitle,
        		    maDon,
        		    createdAt,
        		    statusBadge,
        		    escape(toEmail),
        		    escape(o.getDiaChiGiaoHang()),
        		    itemsBlock,
        		    escape(etaRange),
        		    payBlock,
        		    escape(trackingUrl),
        		    escape(trackingUrl), // cho VML + anchor non-MSO
        		    escape(supportUrl),
        		    escape(shopHomeUrl),
        		    String.valueOf(java.time.Year.now())
        		);

    }

    private String buildItemsTable(DonHangResponseDTO o) {
        StringBuilder rows = new StringBuilder();
        long subtotal = 0L;

        if (o.getDanhSachSanPham() != null && !o.getDanhSachSanPham().isEmpty()) {
            for (SanPhamDonHangDTO sp : o.getDanhSachSanPham()) {
                int qty = sp.getSoLuong() == null ? 0 : sp.getSoLuong();
                long price = sp.getGiaBan() == null ? 0L : sp.getGiaBan();
                long line = (long) qty * price;
                subtotal += line;

                rows.append("""
                  <tr>
                    <td style="padding:10px;border-bottom:1px solid #f3f4f6">
                      <div style="font-weight:600;color:#111827">%s</div>
                      <div style="color:#6b7280;font-size:12px">Đơn giá: %s₫</div>
                    </td>
                    <td style="padding:10px;border-bottom:1px solid #f3f4f6;text-align:right;color:#111827">%d</td>
                    <td style="padding:10px;border-bottom:1px solid #f3f4f6;text-align:right;font-weight:600;color:#111827">%s₫</td>
                  </tr>
                """.formatted(
                        escape(sp.getTenSanPham()),
                        formatVnd(price),
                        qty,
                        formatVnd(line)
                ));
            }
        } else {
            rows.append("""
              <tr>
                <td colspan="3" style="padding:12px;text-align:center;color:#6b7280">Chưa có dữ liệu sản phẩm.</td>
              </tr>
            """);
        }

        long shippingFee = 0L; // miễn phí
        long giam = nullToZero(o.getSoTienGiam());
        long tongTruoc = nullToZero(o.getTongTienTruocGiam());
        long tongSau = (o.getTongTienSauGiam() != null ? o.getTongTienSauGiam() : Math.max(0L, tongTruoc - giam));

        return """
          <div style="border:1px solid #e5e7eb;border-radius:12px;overflow:hidden">
            <table role="presentation" cellpadding="0" cellspacing="0" width="100%%" style="border-collapse:collapse">
              <thead>
                <tr>
                  <th align="left"  style="background:#f9fafb;border-bottom:1px solid #e5e7eb;padding:10px;font-size:13px;color:#374151">Sản phẩm</th>
                  <th align="right" style="background:#f9fafb;border-bottom:1px solid #e5e7eb;padding:10px;font-size:13px;color:#374151">SL</th>
                  <th align="right" style="background:#f9fafb;border-bottom:1px solid #e5e7eb;padding:10px;font-size:13px;color:#374151">Thành tiền</th>
                </tr>
              </thead>
              <tbody>
                %s
              </tbody>
            </table>

            <div style="background:#f9fafb;padding:12px">
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;color:#374151;padding:5px">
                <span>Tạm tính:</span>
                <span style="font-weight:600">%s₫</span>
              </div>
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;color:#374151;padding:5px">
                <span>Vận chuyển:</span>
                <span style="font-weight:600;color:#059669">%s</span>
              </div>
              <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;color:#dc2626;padding:5px">
                <span>Giảm giá:</span>
                <span style="font-weight:700">-%s₫</span>
              </div>
              <hr style="border:none;border-top:1px solid #e5e7eb;margin:10px 0"/>
              <div style="display:flex;justify-content:space-between;align-items:center; padding:5px">
                <span style="font-size:16px;font-weight:700;color:#111827">Tổng cộng:</span>
                <span style="font-size:22px;font-weight:800;color:#16a34a">%s₫</span>
              </div>
            </div>
          </div>
        """.formatted(
                rows.toString(),
                formatVnd(tongTruoc == 0 ? subtotal : tongTruoc),
                (shippingFee == 0 ? "Miễn phí" : formatVnd(shippingFee) + "₫"),
                formatVnd(giam),
                formatVnd(tongSau == 0 ? Math.max(0, subtotal - giam) : tongSau)
        );
    }

    /* ---------------- helpers ---------------- */

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
    private static String safe(String s) { return s == null ? "" : s; }
    private static long nullToZero(Long v) { return v == null ? 0L : v; }
    private static String formatVnd(long v) { return String.format("%,d", v).replace(',', '.'); }
    private static String mapStatus(String trangThai, boolean isPaid, String paymentUrl) {
        if (isPaid) return "Đã xác nhận";
        if (paymentUrl != null && !paymentUrl.isBlank()) return "Chờ thanh toán";
        if (trangThai == null) return "Chờ xử lý";
        return switch (trangThai) {
            case "ChoXuLy" -> "Chờ xử lý";
            case "ChoThanhToan" -> "Chờ thanh toán";
            case "DangVanChuyen" -> "Đang vận chuyển";
            case "DaGiao" -> "Đã giao";
            case "DaHuy" -> "Đã hủy";
            default -> "Đang xử lý";
        };
    }
}
