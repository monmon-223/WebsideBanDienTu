package com.webbandientu.server.Config;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // ✅ Cấu hình CORS cho toàn bộ API
	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/**")
	        .allowedOrigins(
	            "http://localhost:5173",
	            "http://localhost:8080",
	            "https://payos.vn",
	            "https://tech-store.io.vn",
	            "https://*.ngrok-free.app",
	            "https://*.amplifyapp.com"
	        )
	        .allowedOriginPatterns("*") // <== THÊM DÒNG NÀY
	        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
	        .allowedHeaders("*")
	        .allowCredentials(true)
	        .exposedHeaders("Authorization", "Content-Type");
	}

    
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
    	registry.addViewController("/{spring:\\w+}")
            	.setViewName("forward:/index.html");
		registry.addViewController("/**/{spring:\\w+}")
		        .setViewName("forward:/index.html");

    }

    // ✅ Cấu hình ánh xạ đường dẫn ảnh static từ resources/static/uploads/**
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cho thư mục uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/");

        // Cho static Vue build (assets, js, css)
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(0);
    }



    // ✅ Bean ModelMapper (nếu bạn có dùng để map DTO <-> Entity)
    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    // (Tùy chọn) Nếu dùng SPA mode cần enable forwarding về index.html
//     @Override
//     public void addViewControllers(ViewControllerRegistry registry) {
//         registry.addViewController("/{spring:\\w+}")
//             .setViewName("forward:/index.html");
//         registry.addViewController("/**/{spring:\\w+}")
//             .setViewName("forward:/index.html");
//         registry.addViewController("/{spring:\\w+}/**{spring:?!(\\.js|\\.css)$}")
//             .setViewName("forward:/index.html");
//     }
}
