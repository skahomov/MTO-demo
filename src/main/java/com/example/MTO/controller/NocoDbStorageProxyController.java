package com.example.MTO.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URI;
import java.util.Collections;
import java.util.Map;

@Controller
@RequestMapping("/nocodb-file")
public class NocoDbStorageProxyController {

    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.base-url}")
    private String BASE_URL;

    @Autowired
    private RestTemplate restTemplate;

    private static final Map<String, String> MIME_BY_EXT = Map.of(
            "jpg",  "image/jpeg",
            "jpeg", "image/jpeg",
            "png",  "image/png",
            "gif",  "image/gif",
            "webp", "image/webp",
            "svg",  "image/svg+xml",
            "pdf",  "application/pdf"
    );

    @GetMapping("/**")
    public void proxyFile(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // Tomcat в зависимости от версии и настроек может отдавать getRequestURI()
        // как decoded (кириллица читаемая) или как encoded (%D0%A1...).
        // В логах видно что приходит уже encoded строка — значит кодировать повторно нельзя.
        //
        // Берём raw encoded URI напрямую из Tomcat через внутренний атрибут,
        // который гарантированно содержит оригинальную строку запроса без декодирования.
        String rawUri = request.getRequestURI();

        // Пробуем получить реально raw URI из атрибутов Tomcat (если доступен)
        Object rawUriAttr = request.getAttribute("org.apache.catalina.connector.CoyoteAdapter.REQUEST_URI");
        if (rawUriAttr != null) {
            rawUri = rawUriAttr.toString();
        }

        String contextPath = request.getContextPath();
        String withoutContext = rawUri.substring(contextPath.length());

        // Убираем префикс /nocodb-file/ — остаток это путь к файлу в NocoDB
        // Например: dltemp/M9uNhjIZSEh2maWs/.../small.jpg
        // или:      download/noco/.../photo.jpg
        String remainingPath = withoutContext.replaceFirst("^/nocodb-file/", "");

        // BASE_URL = "http://localhost:8080/" — убираем trailing slash
        String baseUrl = BASE_URL.endsWith("/")
                ? BASE_URL.substring(0, BASE_URL.length() - 1)
                : BASE_URL;

        // Строим итоговый URL.
        // remainingPath уже encoded (содержит %D0%A1 и т.д.) — передаём как есть через URI.create()
        // URI.create() принимает уже-encoded строку и не трогает её повторно.
        String targetUrl = baseUrl + "/" + remainingPath;

        System.out.println("[Proxy] remainingPath: " + remainingPath);
        System.out.println("[Proxy] targetUrl:     " + targetUrl);

        HttpHeaders headers = new HttpHeaders();
        headers.set("xc-token", TOKEN);
        headers.setAccept(Collections.singletonList(MediaType.ALL));
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<byte[]> resp = restTemplate.exchange(
                    URI.create(targetUrl),
                    HttpMethod.GET,
                    entity,
                    byte[].class
            );

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {

                // 1. Content-Type из ответа NocoDB
                String contentType = null;
                if (resp.getHeaders().getContentType() != null) {
                    contentType = resp.getHeaders().getContentType().toString();
                }

                // 2. Fallback: по расширению файла
                if (contentType == null
                        || contentType.equals(MediaType.APPLICATION_OCTET_STREAM_VALUE)
                        || contentType.startsWith("application/octet-stream")) {
                    // Декодируем только для определения расширения
                    String decodedPath = java.net.URLDecoder.decode(remainingPath, "UTF-8");
                    String ext = getExtension(decodedPath).toLowerCase();
                    contentType = MIME_BY_EXT.getOrDefault(ext, MediaType.APPLICATION_OCTET_STREAM_VALUE);
                }

                // 3. Последний рубеж: magic bytes
                if (contentType.equals(MediaType.APPLICATION_OCTET_STREAM_VALUE)) {
                    contentType = detectByMagicBytes(resp.getBody());
                }

                System.out.println("[Proxy] OK — type: " + contentType + ", size: " + resp.getBody().length);

                response.setContentType(contentType);
                response.setContentLength(resp.getBody().length);
                response.setHeader("Cache-Control", "public, max-age=3600");
                response.getOutputStream().write(resp.getBody());
                response.flushBuffer();

            } else {
                System.out.println("[Proxy] NocoDB ответил: " + resp.getStatusCode());
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (Exception e) {
            System.err.println("[Proxy] Ошибка: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "File proxy error: " + e.getMessage());
        }
    }

    private String getExtension(String path) {
        int queryIdx = path.indexOf('?');
        if (queryIdx != -1) path = path.substring(0, queryIdx);
        int dotIdx = path.lastIndexOf('.');
        int slashIdx = path.lastIndexOf('/');
        if (dotIdx > slashIdx && dotIdx < path.length() - 1) {
            return path.substring(dotIdx + 1);
        }
        return "";
    }

    private String detectByMagicBytes(byte[] data) {
        if (data.length < 4) return MediaType.APPLICATION_OCTET_STREAM_VALUE;

        // PNG: 89 50 4E 47
        if (data[0] == (byte) 0x89 && data[1] == 0x50 && data[2] == 0x4E && data[3] == 0x47)
            return "image/png";
        // JPEG: FF D8 FF
        if (data[0] == (byte) 0xFF && data[1] == (byte) 0xD8 && data[2] == (byte) 0xFF)
            return "image/jpeg";
        // GIF: 47 49 46 38
        if (data[0] == 0x47 && data[1] == 0x49 && data[2] == 0x46 && data[3] == 0x38)
            return "image/gif";
        // WebP: RIFF....WEBP
        if (data.length >= 12
                && data[0] == 0x52 && data[1] == 0x49 && data[2] == 0x46 && data[3] == 0x46
                && data[8] == 0x57 && data[9] == 0x45 && data[10] == 0x42 && data[11] == 0x50)
            return "image/webp";

        return MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}
