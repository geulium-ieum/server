package seg.work.geuliumieum.server.user.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import seg.work.geuliumieum.server.common.validation.OrderedValidation;

@Getter
@Setter
@OrderedValidation
@Schema(name = "UserUpdateRequest", description = "사용자 정보 수정 요청")
public class UserUpdateRequest {

    @Size(max = 100)
    @Schema(description = "이름", example = "홍길동")
    private String name;

    @Size(max = 20)
    @Schema(description = "전화번호", example = "010-1234-5678")
    private String phone;

    @Schema(description = "마케팅 정보 수신 동의 여부", example = "true")
    private Boolean marketingAgreed;
}
