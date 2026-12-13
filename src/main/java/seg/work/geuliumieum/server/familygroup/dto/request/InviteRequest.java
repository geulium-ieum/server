package seg.work.geuliumieum.server.familygroup.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import seg.work.geuliumieum.server.common.validation.OrderedValidation;

@Getter
@Setter
@OrderedValidation
@Schema(name = "FamilyGroupInviteRequest", description = "가족 그룹 멤버 초대 요청")
public class InviteRequest {

    @NotNull
    @Schema(description = "초대할 사용자 이메일", example = "user@example.com")
    private String email;

    @Schema(description = "역할(member|admin)", example = "member")
    private String role = "member";

    @Schema(description = "관계(선택)", example = "아들")
    private String relationship;
}
