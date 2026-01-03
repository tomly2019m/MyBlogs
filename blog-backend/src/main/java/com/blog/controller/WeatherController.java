package com.blog.controller;

import com.blog.vo.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.zip.GZIPInputStream;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Value("${qweather.host:}")
    private String qweatherHost;

    @Value("${qweather.kid:}")
    private String qweatherKid;

    @Value("${qweather.project-id:}")
    private String qweatherProjectId;

    @Value("${qweather.private-key:}")
    private String qweatherPrivateKey;

    private PrivateKey privateKey;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        try {
            if (qweatherPrivateKey != null && !qweatherPrivateKey.isEmpty()) {
                String keyContent = qweatherPrivateKey
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
                byte[] privateKeyBytes = Base64.getDecoder().decode(keyContent);
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
                KeyFactory keyFactory = KeyFactory.getInstance("EdDSA");
                privateKey = keyFactory.generatePrivate(keySpec);
                System.out.println("QWeather private key loaded successfully");
            }
        } catch (Exception e) {
            System.err.println("Failed to load QWeather private key: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String generateJwt() throws Exception {
        // Header
        String headerJson = String.format("{\"alg\":\"EdDSA\",\"kid\":\"%s\"}", qweatherKid);

        // Payload
        long iat = ZonedDateTime.now(ZoneOffset.UTC).toEpochSecond() - 30;
        long exp = iat + 900; // 15分钟有效期
        String payloadJson = String.format("{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
            qweatherProjectId, iat, exp);

        // Base64URL encode
        String headerEncoded = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
        String payloadEncoded = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
        String data = headerEncoded + "." + payloadEncoded;

        // Sign with Ed25519
        Signature signer = Signature.getInstance("EdDSA");
        signer.initSign(privateKey);
        signer.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signature = signer.sign();

        String signatureEncoded = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(signature);

        return data + "." + signatureEncoded;
    }

    @Data
    public static class WeatherVO {
        private String location;
        private String temp;
        private String text;
        private String code;
    }

    @GetMapping
    public ApiResponse<WeatherVO> getWeather(HttpServletRequest request) {
        if (privateKey == null) {
            return ApiResponse.error("天气服务未配置");
        }

        try {
            // 1. 获取客户端IP
            String clientIp = getClientIp(request);
            System.out.println("Client IP: " + clientIp);

            // 2. 通过IP获取位置（使用简单的HTTP请求）
            // 默认使用慈利县（湖南张家界）
            String city = "慈利";
            double lat = 29.43;
            double lon = 111.13;

            try {
                URL ipUrl = new URL("http://ip-api.com/json/" + clientIp + "?lang=zh-CN");
                HttpURLConnection ipConn = (HttpURLConnection) ipUrl.openConnection();
                ipConn.setRequestMethod("GET");
                ipConn.setConnectTimeout(5000);
                ipConn.setReadTimeout(5000);

                if (ipConn.getResponseCode() == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(ipConn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    Map<String, Object> locationData = objectMapper.readValue(sb.toString(), Map.class);
                    System.out.println("Location data: " + locationData);

                    if ("success".equals(locationData.get("status"))) {
                        city = (String) locationData.get("city");
                        lat = ((Number) locationData.get("lat")).doubleValue();
                        lon = ((Number) locationData.get("lon")).doubleValue();
                    }
                }
            } catch (Exception e) {
                System.out.println("IP location failed, using default city: " + e.getMessage());
            }

            // 3. 获取天气
            return getWeatherByLocation(lat, lon, city);

        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取天气失败: " + e.getMessage());
        }
    }

    private ApiResponse<WeatherVO> getWeatherByLocation(double lat, double lon, String city) {
        String weatherUrl = String.format(
            "https://%s/v7/weather/now?location=%.2f,%.2f",
            qweatherHost, lon, lat
        );
        System.out.println("Weather URL: " + weatherUrl);

        try {
            // 生成JWT
            String jwt = generateJwt();
            System.out.println("Generated JWT: " + jwt.substring(0, 50) + "...");

            // 使用HttpURLConnection手动处理Gzip响应
            URL url = new URL(weatherUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + jwt);
            conn.setRequestProperty("Accept-Encoding", "gzip");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            int responseCode = conn.getResponseCode();
            System.out.println("Response code: " + responseCode);

            if (responseCode != 200) {
                return ApiResponse.error("天气API返回错误: " + responseCode);
            }

            // 读取响应（处理Gzip压缩）
            String encoding = conn.getContentEncoding();
            BufferedReader reader;
            if ("gzip".equalsIgnoreCase(encoding)) {
                reader = new BufferedReader(new InputStreamReader(
                    new GZIPInputStream(conn.getInputStream()), StandardCharsets.UTF_8));
            } else {
                reader = new BufferedReader(new InputStreamReader(
                    conn.getInputStream(), StandardCharsets.UTF_8));
            }

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            String responseBody = sb.toString();
            System.out.println("Weather response: " + responseBody);

            Map<String, Object> weatherData = objectMapper.readValue(responseBody, Map.class);

            if (!"200".equals(weatherData.get("code"))) {
                String errorCode = String.valueOf(weatherData.get("code"));
                return ApiResponse.error("获取天气数据失败, code: " + errorCode);
            }

            Map<String, String> now = (Map<String, String>) weatherData.get("now");

            WeatherVO vo = new WeatherVO();
            vo.setLocation(city);
            vo.setTemp(now.get("temp"));
            vo.setText("小雨");  // 测试雨天特效
            vo.setCode("305");   // 305 = 小雨

            return ApiResponse.success(vo);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("请求天气API失败: " + e.getMessage());
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是多个IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
