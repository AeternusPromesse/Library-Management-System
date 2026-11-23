package com.library.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.library.ui.InputData;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Properties;

/**
 * 天气查询类：使用和风天气 API 查询城市编号与当前天气。
 * 身份验证使用 JWT（EdDSA/Ed25519）方式，不使用 API Key。
 * 凭证配置在 data/qweather.properties：
 *   projectId —— 项目ID（JWT payload 的 sub）
 *   keyId     —— 凭证ID（JWT header 的 kid）
 *   privateKey—— Ed25519 私钥（PKCS#8 PEM，可整段粘贴）
 *   apiHost   —— API Host，默认 devapi.qweather.com（可改为控制台分配的专属域名）
 */
public class Weather {

    private static final String DEFAULT_HOST = "devapi.qweather.com";

    private String projectId;
    private String keyId;
    private String apiHost = DEFAULT_HOST;
    private PrivateKey privateKey;
    private final HttpClient http = HttpClient.newHttpClient();

    public Weather() {
        loadConfig();
    }

    /** 读取并解析和风天气 JWT 凭证配置 */
    private void loadConfig() {
        Path file = Paths.get(System.getProperty("user.dir"), "data", "qweather.properties");
        if (!Files.exists(file)) {
            return;
        }
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            System.err.println("读取和风天气配置失败: " + e.getMessage());
            return;
        }
        projectId = props.getProperty("projectId", "").trim();
        keyId = props.getProperty("keyId", "").trim();
        String host = props.getProperty("apiHost", "").trim();
        if (!host.isEmpty()) {
            apiHost = host;
        }
        String pem = props.getProperty("privateKey", "").trim();
        if (pem.isEmpty()) {
            return;
        }
        pem = pem.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
        try {
            byte[] keyBytes = Base64.getDecoder().decode(pem);
            privateKey = KeyFactory.getInstance("Ed25519")
                    .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        } catch (Exception e) {
            System.err.println("和风天气私钥解析失败: " + e.getMessage());
        }
    }

    /** 是否已正确配置凭证 */
    public boolean isConfigured() {
        return privateKey != null && !projectId.isEmpty() && !keyId.isEmpty();
    }

    /**
     * 生成和风天气 JWT：
     * header  = {"alg":"EdDSA","kid":"凭证ID"}
     * payload = {"sub":"项目ID","iat":签发时间,"exp":过期时间(15分钟)}
     * 使用 Ed25519 私钥签名。
     */
    private String createJwt() throws Exception {
        long iat = Instant.now().getEpochSecond() - 30;
        long exp = iat + 900;
        String header = "{\"alg\":\"EdDSA\",\"kid\":\"" + keyId + "\"}";
        String payload = "{\"sub\":\"" + projectId + "\",\"iat\":" + iat + ",\"exp\":" + exp + "}";
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        String data = encoder.encodeToString(header.getBytes(StandardCharsets.UTF_8))
                + "." + encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        Signature signature = Signature.getInstance("Ed25519");
        signature.initSign(privateKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        return data + "." + encoder.encodeToString(signature.sign());
    }

    /** 使用 JWT（Authorization: Bearer）调用和风天气 API 并返回 JSON 响应 */
    private JsonObject callApi(String path, String query) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://" + apiHost + path + "?" + query))
                .header("Authorization", "Bearer " + createJwt())
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    /**
     * 城市编号查询：返回输入城市的编号（和风天气 GeoAPI 城市查询），失败返回 null。
     */
    public String getCityCode(String address) {
        try {
            String query = "location=" + URLEncoder.encode(address, StandardCharsets.UTF_8) + "&lang=zh";
            JsonObject body = callApi("/v2/city/lookup", query);
            String code = body.has("code") ? body.get("code").getAsString() : "";
            if (!"200".equals(code)) {
                System.out.println("城市查询失败(错误码:" + code + "，城市:" + address + ")");
                return null;
            }
            if (body.getAsJsonArray("location").isEmpty()) {
                System.out.println("未找到城市：" + address);
                return null;
            }
            return body.getAsJsonArray("location").get(0).getAsJsonObject()
                    .get("id").getAsString();
        } catch (Exception e) {
            System.out.println("城市查询失败：" + e.getMessage());
            return null;
        }
    }

    /**
     * 城市天气查询：返回城市当前的天气信息，失败返回错误信息。
     */
    public String getWeather(String cityCode) {
        try {
            JsonObject body = callApi("/v7/weather/now", "location=" + cityCode + "&lang=zh");
            String code = body.has("code") ? body.get("code").getAsString() : "";
            if (!"200".equals(code)) {
                return "天气查询失败(错误码:" + code + ")，请检查城市编号与凭证配置。";
            }
            JsonObject now = body.getAsJsonObject("now");
            return String.format("天气:%s | 气温:%s℃ | 体感温度:%s℃ | 风向:%s | 风力:%s级 | 相对湿度:%s%% | 数据更新时间:%s",
                    now.get("text").getAsString(),
                    now.get("temp").getAsString(),
                    now.get("feelsLike").getAsString(),
                    now.get("windDir").getAsString(),
                    now.get("windScale").getAsString(),
                    now.get("humidity").getAsString(),
                    now.get("obsTime").getAsString());
        } catch (Exception e) {
            return "天气查询失败：" + e.getMessage();
        }
    }

    /**
     * 反复进行城市的天气查询：输入城市名称后查询当前天气，输入空行退出。
     */
    public void showWeather() {
        System.out.println("\n--- 天气查询 ---");
        if (!isConfigured()) {
            System.out.println("尚未配置和风天气 JWT 凭证，请在 data/qweather.properties 中填写 projectId、keyId、privateKey。");
            return;
        }
        while (true) {
            String city = InputData.readLine("请输入要查询的城市名称(直接回车退出): ");
            if (city.isEmpty()) {
                System.out.println("退出天气查询。");
                return;
            }
            String cityCode = getCityCode(city);
            if (cityCode == null) {
                continue;
            }
            System.out.println(city + " 的城市编号:" + cityCode);
            System.out.println(getWeather(cityCode));
        }
    }
}
