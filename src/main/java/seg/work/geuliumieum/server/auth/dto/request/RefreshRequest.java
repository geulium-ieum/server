package seg.work.geuliumieum.server.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import seg.work.geuliumieum.server.common.validation.OrderedValidation;

@Getter
@Setter
@OrderedValidation
@Schema(name = "RefreshRequest", description = "Access 토큰 재발급 요청")
public class RefreshRequest {

    @Schema(description = "Refresh 토큰")
    private String refreshToken;
}
