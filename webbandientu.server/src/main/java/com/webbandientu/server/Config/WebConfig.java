package com.webbandientu.server.Config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Cấu hình CORS cho toàn bộ API
	
	@Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins("http://localhost:5173") // ✅ URL dev (Vue)
            // Nếu deploy thật, thêm domain thật, ví dụ:
            // .allowedOrigins("https://webbandientu.vn")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
            .allowedHeaders("*")
            .allowCredentials(true)
            .exposedHeaders("Authorization", "Content-Type");
    }


    // Cấu hình tài nguyên tĩnh (nếu bạn dùng frontend tích hợp vào Spring Boot)
//    @Override
//    public void addResourceHandlers(ResourceHandlerRegistry registry) {
//        // Dùng cho ảnh hoặc media được lưu trong thư mục ngoài
//        registry.addResourceHandler("/uploads/spimg/**")
//            .addResourceLocations("file:C:/Users/My Lenovo/git/WebBanDienTu/webbandientu.client/public/uploads/spimg/");
//    }
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ánh xạ /uploads/** đến thư mục static/uploads/spimg/ trong resources
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("classpath:/static/uploads/img/");
    }
    
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
    // Cấu hình mặc định chuyển về index.html (SPA support cho React/Vue Router)
//    @Override
//    public void addViewControllers(ViewControllerRegistry registry) {
//        registry.addViewController("/{spring:\\w+}")
//            .setViewName("forward:/index.html");
//        registry.addViewController("/**/{spring:\\w+}")
//            .setViewName("forward:/index.html");
//        registry.addViewController("/{spring:\\w+}/**{spring:?!(\\.js|\\.css)$}")
//            .setViewName("forward:/index.html");
//    }

    // Nếu bạn muốn thêm Interceptor (vd: kiểm tra token, log request)
    // @Override
    // public void addInterceptors(InterceptorRegistry registry) {
    //     registry.addInterceptor(new YourCustomInterceptor());
    // }
}
