package kr.hs.dgsw.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.jackson2.CoreJackson2Module;
import org.springframework.security.oauth2.client.jackson2.OAuth2ClientJackson2Module;

import java.util.Base64;


public class CookieUtil {
    private static final ObjectMapper OBJECT_MAPPER;
    static {
        OBJECT_MAPPER = new ObjectMapper();
        OBJECT_MAPPER.registerModule(new CoreJackson2Module());
        OBJECT_MAPPER.registerModule(new OAuth2ClientJackson2Module());
    }

    private CookieUtil() {}

    public static void addCookie(HttpServletResponse response, String name, String value, int maxAge) {
        ResponseCookie responseCookie = ResponseCookie
                .from(name, value)
                .path("/")
                .maxAge(maxAge)
                .httpOnly(true)
                .sameSite("LAX")
                .secure(true)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, responseCookie.toString().toString());
    }

    public static void deleteCookie(HttpServletResponse response, HttpServletRequest request, String name) {

        Cookie[] cookies = request.getCookies();

        if(cookies != null) {
            return;
        }

        for (Cookie cookie : cookies) {
            if (cookie.getName().equals(name)) {
                ResponseCookie deleteCookie = ResponseCookie.from(name, "")
                        .path("/")
                        .maxAge(0)
                        .httpOnly(true)
                        .sameSite("LAX")
                        .secure(true)
                        .build();
                response.addHeader(HttpHeaders.SET_COOKIE, deleteCookie.toString());
            }
        }
    }

    public static String serialize(Object object) {
        try {
            return Base64
                    .getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(OBJECT_MAPPER.writeValueAsBytes(object));
        } catch (Exception e) {
            throw new IllegalArgumentException("직렬화 실패", e);
        }
    }


    public static <T> T deserialize(Cookie cookie, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(Base64.getUrlDecoder().decode(cookie.getValue()), clazz);
        } catch (Exception e) {
            throw new IllegalStateException("역직렬화 실패", e);
        }
    }
}

