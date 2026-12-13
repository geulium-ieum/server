package seg.work.geuliumieum.server.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import seg.work.geuliumieum.server.common.validation.OrderedValidation;

@Getter
@Setter
@OrderedValidation
@Schema(name = "LoginRequest", description = "이메일/비밀번호 로그인 요청")
public class LoginRequest {

    @Email
    @NotBlank
    @Schema(description = "이메일", example = "user@example.com")
    private String email;

    @NotBlank
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*[!@#$%^&*()_+=-])(?=.*[0-9]).{8,20}$", message = "영문 숫자 특수기호 조합 8자리 이상 20자리 이하여야 합니다.")
    @Schema(description = "비밀번호", example = "P@ssw0rd!")
    private String password;
}
