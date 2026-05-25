package com.trackercom.mainbackend.service;

import com.trackercom.mainbackend.dto.*;
import com.trackercom.mainbackend.config.TrackerProperties;
import com.trackercom.mainbackend.model.AuthSession;
import com.trackercom.mainbackend.model.Company;
import com.trackercom.mainbackend.model.CompanyMember;
import com.trackercom.mainbackend.repository.AuthSessionRepository;
import com.trackercom.mainbackend.repository.CompanyMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String ISSUER = "EngageOS";
    private static final char[] BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toCharArray();

    private final CompanyService companyService;
    private final TrackerProperties trackerProperties;
    private final CompanyMemberRepository memberRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, PendingChallenge> challenges = new ConcurrentHashMap<>();

    public LoginChallengeResponse signup(AuthSignupRequest request) {
        CreateCompanyRequest companyRequest = new CreateCompanyRequest();
        companyRequest.setCompanyName(request.getCompanyName());
        companyRequest.setWebsite(request.getWebsite());
        companyRequest.setIndustry(request.getIndustry());
        companyRequest.setFinanceCompany(request.isFinanceCompany());
        companyRequest.setOwnerName(request.getOwnerName());
        companyRequest.setOwnerEmail(request.getOwnerEmail());
        companyRequest.setOwnerPassword(request.getPassword());
        CompanyOnboardingResponse onboarding = companyService.onboard(companyRequest);
        return createChallenge(onboarding.getOwner(), true);
    }

    public LoginChallengeResponse login(LoginRequest request) {
        CompanyMember member = memberRepository.findFirstByEmailIgnoreCaseAndActiveTrue(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (member.getPasswordHash() == null || !passwordEncoder.matches(request.getPassword(), member.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return createChallenge(member, false);
    }

    public AuthSessionResponse verifyTotp(VerifyTotpRequest request) {
        PendingChallenge challenge = challenges.get(request.getChallengeId());
        if (challenge == null || Instant.now().isAfter(challenge.expiresAt())) {
            throw new IllegalArgumentException("Login challenge expired. Please sign in again.");
        }

        CompanyMember member = memberRepository.findById(challenge.memberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        if (!verifyCode(member.getTotpSecret(), request.getCode())) {
            throw new IllegalArgumentException("Invalid authenticator code");
        }
        if (request.getTwoWordPhrase() != null && !request.getTwoWordPhrase().isBlank()) {
            String normalizedPhrase = normalizePhrase(request.getTwoWordPhrase());
            if (member.getTwoWordPhraseHash() == null || member.getTwoWordPhraseHash().isBlank()) {
                member.setTwoWordPhraseHash(passwordEncoder.encode(normalizedPhrase));
            } else if (!passwordEncoder.matches(normalizedPhrase, member.getTwoWordPhraseHash())) {
                throw new IllegalArgumentException("Invalid two-word phrase");
            }
        }

        if (!member.isTwoFactorEnabled()) {
            member.setTwoFactorEnabled(true);
        }
        memberRepository.save(member);
        challenges.remove(request.getChallengeId());
        return issueSession(member);
    }

    public AuthSessionResponse currentSession(AuthPrincipal principal) {
        CompanyMember member = memberRepository.findById(principal.memberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        Company company = companyService.getCompany(principal.companyId());
        return AuthSessionResponse.builder()
                .tokenType("Bearer")
                .company(company)
                .member(member)
                .build();
    }

    private LoginChallengeResponse createChallenge(CompanyMember member, boolean forceSetup) {
        if (member.getTotpSecret() == null || member.getTotpSecret().isBlank()) {
            member.setTotpSecret(generateBase32Secret());
            member.setTwoFactorEnabled(false);
            member = memberRepository.save(member);
        }
        String challengeId = UUID.randomUUID().toString();
        challenges.put(challengeId, new PendingChallenge(member.getId(), Instant.now().plus(5, ChronoUnit.MINUTES)));
        return LoginChallengeResponse.builder()
                .challengeId(challengeId)
                .companyId(member.getCompanyId())
                .memberId(member.getId())
                .email(member.getEmail())
                .requiresTwoFactor(true)
                .twoFactorSetupRequired(forceSetup || !member.isTwoFactorEnabled())
                .totpSecret(member.getTotpSecret())
                .otpauthUri(otpauthUri(member))
                .build();
    }

    private AuthSessionResponse issueSession(CompanyMember member) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(trackerProperties.getJwtTtlHours(), ChronoUnit.HOURS);
        String jwt = jwtService.createToken(member, expiresAt);
        AuthSession session = authSessionRepository.save(AuthSession.builder()
                .memberId(member.getId())
                .companyId(member.getCompanyId())
                .token(jwt)
                .createdAt(now)
                .expiresAt(expiresAt)
                .build());
        Company company = companyService.getCompany(member.getCompanyId());
        return AuthSessionResponse.builder()
                .token(session.getToken())
                .tokenType("Bearer")
                .expiresAt(session.getExpiresAt())
                .company(company)
                .member(member)
                .build();
    }

    private String otpauthUri(CompanyMember member) {
        String label = UriUtils.encodePathSegment(ISSUER + ":" + member.getEmail(), StandardCharsets.UTF_8);
        String issuer = UriUtils.encodeQueryParam(ISSUER, StandardCharsets.UTF_8);
        return "otpauth://totp/" + label + "?secret=" + member.getTotpSecret() + "&issuer=" + issuer + "&digits=6&period=30";
    }

    private String normalizePhrase(String phrase) {
        String normalized = phrase == null ? "" : phrase.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        if (!normalized.matches("[a-z0-9]+ [a-z0-9]+")) {
            throw new IllegalArgumentException("Two-word phrase must contain exactly two words.");
        }
        return normalized;
    }

    private String generateBase32Secret() {
        byte[] bytes = new byte[20];
        secureRandom.nextBytes(bytes);
        StringBuilder result = new StringBuilder((bytes.length * 8 + 4) / 5);
        int buffer = 0;
        int bitsLeft = 0;
        for (byte value : bytes) {
            buffer = (buffer << 8) | (value & 0xff);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                result.append(BASE32[(buffer >> (bitsLeft - 5)) & 31]);
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            result.append(BASE32[(buffer << (5 - bitsLeft)) & 31]);
        }
        return result.toString();
    }

    private boolean verifyCode(String secret, String code) {
        String normalized = code.replaceAll("\\s", "");
        if (!normalized.matches("\\d{6}")) {
            return false;
        }
        long timeWindow = Instant.now().getEpochSecond() / 30;
        for (long offset = -1; offset <= 1; offset++) {
            if (totp(secret, timeWindow + offset).equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    private String totp(String secret, long timeWindow) {
        try {
            byte[] key = decodeBase32(secret);
            byte[] data = ByteBuffer.allocate(8).putLong(timeWindow).array();
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);
            int offset = hash[hash.length - 1] & 0xf;
            int binary = ((hash[offset] & 0x7f) << 24)
                    | ((hash[offset + 1] & 0xff) << 16)
                    | ((hash[offset + 2] & 0xff) << 8)
                    | (hash[offset + 3] & 0xff);
            return String.format(Locale.ROOT, "%06d", binary % 1_000_000);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Could not verify authenticator code");
        }
    }

    private byte[] decodeBase32(String value) {
        String clean = value.replace("=", "").replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        int buffer = 0;
        int bitsLeft = 0;
        byte[] output = new byte[clean.length() * 5 / 8];
        int index = 0;
        for (char c : clean.toCharArray()) {
            int val = c >= 'A' && c <= 'Z' ? c - 'A' : c >= '2' && c <= '7' ? c - '2' + 26 : -1;
            if (val < 0) {
                throw new IllegalArgumentException("Invalid TOTP secret");
            }
            buffer = (buffer << 5) | val;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                output[index++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xff);
                bitsLeft -= 8;
            }
        }
        return output;
    }

    private record PendingChallenge(String memberId, Instant expiresAt) {
    }
}
