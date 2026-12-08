package seg.work.geuliumieum.server.admin.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import seg.work.geuliumieum.server.admin.service.AdminAuthService;
import seg.work.geuliumieum.server.auth.dto.request.PasswordResetRequest;
import seg.work.geuliumieum.server.auth.dto.request.PasswordResetVerifyRequest;
import seg.work.geuliumieum.server.auth.dto.response.MessageResponse;
import seg.work.geuliumieum.server.common.dto.UserInfo;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/auth")
@Tag(name = "Admin Auth", description = "관리자 계정 관리 API")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /**
     * 비밀번호 재설정 메일 발송을 요청합니다. 성공 시 204 No Content.
     */
    @Operation(summary = "비밀번호 재설정 요청", description = "비밀번호 재설정 메일 발송을 요청합니다(ADMIN|SUPER_ADMIN)")
    @PostMapping("/password-reset/request")
    public ResponseEntity<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        adminAuthService.requestPasswordReset(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * 비밀번호 재설정 검증을 수행하고 비밀번호를 변경합니다.
     */
    @Operation(summary = "비밀번호 재설정 검증", description = "전달된 검증 코드 및 새 비밀번호로 재설정을 완료합니다(ADMIN|SUPER_ADMIN)")
    @PostMapping("/password-reset/verify")
    public ResponseEntity<MessageResponse> verifyPasswordReset(UserInfo userInfo, @Valid @RequestBody PasswordResetVerifyRequest request) {
        adminAuthService.verifyPasswordReset(userInfo, request);
        return ResponseEntity.ok(new MessageResponse("비밀번호가 변경되었습니다"));
    }
}
