package seg.work.geuliumieum.server.common.exception.handler;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import seg.work.geuliumieum.server.common.exception.ApiException;
import seg.work.geuliumieum.server.common.exception.ErrorCode;
import seg.work.geuliumieum.server.common.exception.ErrorResponse;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        log.error("ApiException occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ex.getErrorCode(),
            ex.getMessage(),
            ex.getDetails()
        );
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    // 어노테이션 코드별 우선순위 정의 (숫자가 작을수록 먼저 노출)
    private static final Map<String, Integer> PRIORITY_MAP = Map.of(
        "NotBlank", 1,
        "NotNull", 1,
        "NotEmpty", 1,

        "Size", 2,

        "Email", 3,
        "UUID", 3,
        "Pattern", 3
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("MethodArgumentNotValidException occurred: {}", ex.getMessage(), ex);

        List<Map<String, Object>> details = ex.getBindingResult().getFieldErrors().stream()
            // 우선순위 순으로 정렬
            .sorted(Comparator.comparingInt(error ->
                PRIORITY_MAP.getOrDefault(error.getCode(), 99)
            ))
            // 동일한 필드(field)가 이미 처리되었다면 건너뛰기 (가장 우선순위 높은 1개만 유지)
            .filter(distinctByKey(FieldError::getField))
            .map(this::toFieldError)
            .toList();

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.VALIDATION_FAILED,
            ErrorCode.VALIDATION_FAILED.getDefaultMessage(),
            details
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler({BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        log.error("BadCredentialsException occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.AUTH_INVALID_CREDENTIALS,
            ErrorCode.AUTH_INVALID_CREDENTIALS.getDefaultMessage(),
            null
        );
        return ResponseEntity.status(ErrorCode.AUTH_INVALID_CREDENTIALS.getStatus()).body(body);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFound(UsernameNotFoundException ex) {
        log.error("UsernameNotFoundException occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.USER_NOT_FOUND,
            ex.getMessage(),
            null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException ex) {
        log.error("ResponseStatusException occurred: {}", ex.getMessage(), ex);

        HttpStatus status = ex.getStatusCode() instanceof HttpStatus ? (HttpStatus) ex.getStatusCode() : HttpStatus.BAD_REQUEST;
        ErrorResponse body = ErrorResponse.of(
            ErrorCode.BAD_REQUEST,
            ex.getReason(),
            null
        );
        return ResponseEntity.status(status).headers(new HttpHeaders()).body(body);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        log.error("AccessDeniedException occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.FORBIDDEN,
            ErrorCode.FORBIDDEN.getDefaultMessage(),
            null
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(body);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        log.error("HttpRequestMethodNotSupportedException occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.BAD_REQUEST,
            "지원하지 않는 HTTP 메서드입니다: " + ex.getMethod(),
            null
        );
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex) {
        log.warn("NoResourceFoundException occurred: {}", ex.getMessage());

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.NOT_FOUND,
            "요청하신 리소스를 찾을 수 없습니다: " + ex.getResourcePath(),
            null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReference(PropertyReferenceException ex) {
        log.warn("PropertyReferenceException occurred: {}", ex.getMessage());

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.SORT_BAD_PROPERTY,
            "프로퍼티 참조 오류: " + ex.getMessage(),
            null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAny(Exception ex) {
        log.error("Exception occurred: {}", ex.getMessage(), ex);

        ErrorResponse body = ErrorResponse.of(
            ErrorCode.INTERNAL_ERROR,
            ErrorCode.INTERNAL_ERROR.getDefaultMessage()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    private Map<String, Object> toFieldError(FieldError fe) {
        Map<String, Object> map = new HashMap<>();
        map.put("field", fe.getField());
        map.put("rejectedValue", fe.getRejectedValue());
        map.put("message", fe.getDefaultMessage());
        return map;
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }
}
