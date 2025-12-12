package com.example.forumtest.exception;

import com.example.forumtest.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolationException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice//处理控制器异常的类，可以处理控制器抛出的异常，并返回 ResponseEntity 对象。 拦截所有Controller异常 + 返回JSON响应
// 1. @ControllerAdvice 作用：拦截所有@Controller和@RestController的异常    2. @ResponseBody 作用：方法返回值直接作为HTTP响应体，不跳转页面
// *    - 类比：公司的"客服中心"，处理所有客户的投诉和问题                                *    - 因为我们是REST API，需要返回JSON，不是HTML页面
public class GlobalExceptionHandler {

    /**
     * 处理HTTP请求方法不支持异常
     * 使用场景：使用了错误的HTTP方法访问接口（如用POST访问GET接口）
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpRequestMethodNotSupportedException(
            HttpRequestMethodNotSupportedException e) {

        String supportedMethods = e.getSupportedMethods() != null ?
                String.join(", ", e.getSupportedMethods()) : "未知";

        String errorMessage = String.format(
                "请求方法不支持。当前方法: %s，支持的方法: %s",
                e.getMethod(), supportedMethods
        );

        ApiResponse<Object> response = ApiResponse.error(errorMessage);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    /**
     * 处理404路由不存在异常
     * 使用场景：访问了不存在的URL路径
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFoundException(
            NoHandlerFoundException e) {

        String errorMessage = String.format("路由不存在: %s %s", e.getHttpMethod(), e.getRequestURL());
        ApiResponse<Object> response = ApiResponse.error("路由不存在或已被移除");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    /**
     * 处理业务异常（RuntimeException及其子类）
     * 使用场景：Service层抛出的业务逻辑异常
     * 比如：用户不存在、邮箱已存在等业务规则违反
     *      @ExceptionHandler
     *  * 作用：标记这个方法专门处理某种特定类型的异常
     *  * 语法：@ExceptionHandler(异常类型.class)
     *  ResponseEntity
     *  代表完整的HTTP响应，包括状态码、头部信息、响应体
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Object>> handleRuntimeException(RuntimeException e) {
        e.printStackTrace();
        ApiResponse<Object> response = ApiResponse.error(e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
    /**
     * 处理数据验证异常
     * 使用场景：@Valid注解验证请求参数失败时
     * 比如：UserCreatRequest中的@NotBlank、@Size等验证失败
     *   MethodArgumentNotValidException e
     * // 这是Spring在@Valid验证失败时自动抛出的异常
     * // 里面包含了所有字段的验证错误信息
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException e) {

        // 收集所有字段验证错误信息
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        // 返回详细的验证错误信息
        ApiResponse<Map<String, String>> response = ApiResponse.error("数据验证失败", errors);
        return ResponseEntity.badRequest().body(response);
    }
    /**
     * 处理参数验证异常
     * 使用场景：@RequestParam、@PathVariable等参数验证失败时
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolationException(
            ConstraintViolationException e) {

        ApiResponse<Object> response = ApiResponse.error("参数验证失败: " + e.getMessage());
        return ResponseEntity.badRequest().body(response);
    }
    /**
     * 处理所有其他未捕获的异常
     * 使用场景：系统内部错误、未知异常等
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception e) {
        // 生产环境中应该记录日志，但不要返回详细错误信息给客户端
        e.printStackTrace(); // 开发阶段打印堆栈跟踪

        // 返回500 Internal Server Error，但不暴露具体错误细节
        ApiResponse<Object> response = ApiResponse.error("系统内部错误，请稍后重试");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }


}
