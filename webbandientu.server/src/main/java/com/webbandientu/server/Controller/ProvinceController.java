package com.webbandientu.server.Controller;




import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

;

@RestController
@RequestMapping("/api/public/dia-chi")
public class ProvinceController {

    @GetMapping
    public ResponseEntity<?> getProvinces() {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://provinces.open-api.vn/api/?depth=1";
        String response = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}")
    public ResponseEntity<?> getProvinceDetails(@PathVariable String code) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://provinces.open-api.vn/api/p/" + code + "?depth=2";
        String response = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/district/{code}")
    public ResponseEntity<?> getDistrictDetails(@PathVariable String code) {
        RestTemplate restTemplate = new RestTemplate();
        String url = "https://provinces.open-api.vn/api/d/" + code + "?depth=2";
        String response = restTemplate.getForObject(url, String.class);
        return ResponseEntity.ok(response);
    }
}
