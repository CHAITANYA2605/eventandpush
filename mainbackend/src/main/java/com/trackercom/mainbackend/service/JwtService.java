package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.dto.AuthPrincipal;
import com.trackercom.mainbackend.model.CompanyMember;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final TrackerProperties trackerProperties;

    public String createToken(CompanyMember member, Instant expiresAt) {
        try {
            Map<String, Object> header = Map.of("alg", "HS256", "typ", "JWT");
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("iss", trackerProperties.getJwtIssuer());
            payload.put("sub", member.getId());
            payload.put("companyId", member.getCompanyId());
            payload.put("email", member.getEmail());
            payload.put("role", member.getRole().name());
            payload.put("iat", Instant.now().getEpochSecond());
            payload.put("exp", expiresAt.getEpochSecond());

            String headerPart = base64Url(toJson(header).getBytes(StandardCharsets.UTF_8));
            String payloadPart = base64Url(toJson(payload).getBytes(StandardCharsets.UTF_8));
            String signingInput = headerPart + "." + payloadPart;
            return signingInput + "." + sign(signingInput);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not create JWT", ex);
        }
    }

    public AuthPrincipal verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid JWT");
            }
            String signingInput = parts[0] + "." + parts[1];
            if (!constantTimeEquals(sign(signingInput), parts[2])) {
                throw new IllegalArgumentException("Invalid JWT signature");
            }
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            if (!trackerProperties.getJwtIssuer().equals(readStringClaim(payload, "iss"))) {
                throw new IllegalArgumentException("Invalid JWT issuer");
            }
            long exp = readLongClaim(payload, "exp");
            if (Instant.now().getEpochSecond() >= exp) {
                throw new IllegalArgumentException("JWT expired");
            }
            return new AuthPrincipal(
                    readStringClaim(payload, "sub"),
                    readStringClaim(payload, "companyId"),
                    readStringClaim(payload, "email"),
                    readStringClaim(payload, "role")
            );
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid JWT");
        }
    }

    private String sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(trackerProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return base64Url(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean constantTimeEquals(String left, String right) {
        return java.security.MessageDigest.isEqual(
                left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String toJson(Map<String, Object> values) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!first) {
                json.append(',');
            }
            first = false;
            json.append('"').append(escapeJson(entry.getKey())).append('"').append(':');
            Object value = entry.getValue();
            if (value instanceof Number || value instanceof Boolean) {
                json.append(value);
            } else {
                json.append('"').append(escapeJson(String.valueOf(value))).append('"');
            }
        }
        return json.append('}').toString();
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String readStringClaim(String json, String claim) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(claim) + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        if (!matcher.find()) {
            throw new IllegalArgumentException("JWT missing " + claim);
        }
        return matcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private long readLongClaim(String json, String claim) {
        Matcher matcher = Pattern.compile("\"" + Pattern.quote(claim) + "\"\\s*:\\s*(\\d+)").matcher(json);
        if (!matcher.find()) {
            throw new IllegalArgumentException("JWT missing " + claim);
        }
        return Long.parseLong(matcher.group(1));
    }
}
