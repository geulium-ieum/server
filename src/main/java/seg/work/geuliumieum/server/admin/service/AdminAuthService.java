package seg.work.geuliumieum.server.admin.service;

import io.jsonwebtoken.Claims;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import seg.work.geuliumieum.server.auth.dto.request.PasswordResetRequest;
import seg.work.geuliumieum.server.auth.dto.request.PasswordResetVerifyRequest;
import seg.work.geuliumieum.server.common.dto.UserInfo;
import seg.work.geuliumieum.server.common.entity.User;
import seg.work.geuliumieum.server.common.exception.ApiException;
import seg.work.geuliumieum.server.common.exception.ErrorCode;
import seg.work.geuliumieum.server.common.mail.MailClient;
import seg.work.geuliumieum.server.common.repository.UserRepository;
import seg.work.geuliumieum.server.config.security.UserRole;
import seg.work.geuliumieum.server.config.security.jwt.JwtTokenProvider;
import seg.work.geuliumieum.server.util.RedisUtil;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final MailClient mailClient;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    private static final String RT_KEY_PREFIX = "rt:user:";
    private static final String BL_ACCESS_PREFIX = "bl:access:";

    private static final String PR_CODE_PREFIX = "pf:code:";
    private static final String PR_TRIES_PREFIX = "pf:tries:";
    private static final String PR_COOLDOWN_PREFIX = "pf:cooldown:";

    @Value("${auth.password.reset.admin-url}")
    private String passwordResetAdminUrl;
    @Value("${auth.password.reset.maxRetry}")
    private int passwordResetMaxRetry;
    @Value("${auth.password.reset.ttl}")
    private int passwordResetTtlMinutes;
    @Value("${auth.password.reset.coolDown}")
    private int passwordResetResendCooldownSeconds;

    public void requestPasswordReset(PasswordResetRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        // 관리자급 권한만 검색
        Optional<User> opt = userRepository.findByRoleInAndEmailAndDeletedAtIsNull(List.of(UserRole.SUPER_ADMIN, UserRole.ADMIN), email);
        if (opt.isEmpty()) {
            // 존재하지 않아도 동일 응답(열거 방지)
            return;
        }
        User user = opt.get();

        String cooldownKey = PR_COOLDOWN_PREFIX + email;
        if (RedisUtil.has(cooldownKey)) {
            // 존재하는 사용자에 대해서만 쿨다운을 적용(존재하지 않으면 조용히 성공)
            throw new ApiException(ErrorCode.PASSWORD_RESET_RESEND_COOLDOWN);
        }

        String code = UUID.randomUUID().toString();
        RedisUtil.setWithExpiryMin(PR_CODE_PREFIX + email, code, passwordResetTtlMinutes);
        RedisUtil.setWithExpiryMin(PR_TRIES_PREFIX + email, "0", passwordResetTtlMinutes);
        RedisUtil.setWithExpirySec(cooldownKey, "1", passwordResetResendCooldownSeconds);

        mailClient.sendPasswordResetEmail(email, user.getName(), passwordResetAdminUrl, code, passwordResetTtlMinutes);
    }

    public void verifyPasswordReset(UserInfo userInfo, PasswordResetVerifyRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String codeKey = PR_CODE_PREFIX + email;
        String triesKey = PR_TRIES_PREFIX + email;

        String stored = RedisUtil.getStringValue(codeKey);
        if (stored == null) {
            throw new ApiException(ErrorCode.PASSWORD_RESET_CODE_EXPIRED);
        }
        Long tries = RedisUtil.getLongValue(triesKey);
        long currentTries = tries == null ? 0L : tries;
        if (currentTries >= passwordResetMaxRetry) {
            throw new ApiException(ErrorCode.PASSWORD_RESET_TOO_MANY_ATTEMPTS);
        }
        if (!stored.equals(request.getCode())) {
            RedisUtil.setWithExpiryMin(triesKey, String.valueOf(currentTries + 1), passwordResetTtlMinutes);
            throw new ApiException(ErrorCode.PASSWORD_RESET_CODE_INVALID);
        }

        User user = userRepository.findByRoleInAndEmailAndDeletedAtIsNull(List.of(UserRole.SUPER_ADMIN, UserRole.ADMIN), email)
            .orElseThrow(() -> new ApiException(ErrorCode.ADMIN_NOT_FOUND));
        user.setPwd(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // 무효화: 리프레시 토큰 삭제
        RedisUtil.delete(RT_KEY_PREFIX + user.getId());

        // 액세스 토큰 블랙리스트(Authorization 헤더가 제공된 경우)
        if (userInfo == null || StringUtils.hasText(userInfo.getToken())) {
            try {
                Claims ac = jwtTokenProvider.parseClaims(userInfo.getToken());
                long ttlMs = ttlMsFromClaims(ac);
                if (ttlMs > 0) {
                    RedisUtil.setWithExpiryMs(BL_ACCESS_PREFIX + ac.getId(), "1", ttlMs);
                }
            } catch (Exception ignore) {
            }
        }

        // 사용된 코드 및 보조 키 삭제
        RedisUtil.delete(codeKey);
        RedisUtil.delete(triesKey);
        RedisUtil.delete(PR_COOLDOWN_PREFIX + email);
    }

    private long ttlMsFromClaims(Claims claims) {
        Instant exp = claims.getExpiration().toInstant();
        long ttl = exp.toEpochMilli() - System.currentTimeMillis();
        return Math.max(ttl, 0);
    }
}
