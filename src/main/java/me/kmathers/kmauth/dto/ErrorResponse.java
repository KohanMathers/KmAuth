package me.kmathers.kmauth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private String error;
    private String errorMessage;
    private String cause;

    /* ===================== */
    /* Getters / Setters     */
    /* ===================== */

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getCause() {
        return cause;
    }

    public void setCause(String cause) {
        this.cause = cause;
    }

    /* ===================== */
    /* Builder               */
    /* ===================== */

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private String error;
        private String errorMessage;
        private String cause;

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public Builder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }

        public Builder cause(String cause) {
            this.cause = cause;
            return this;
        }

        public ErrorResponse build() {
            ErrorResponse response = new ErrorResponse();
            response.error = this.error;
            response.errorMessage = this.errorMessage;
            response.cause = this.cause;
            return response;
        }
    }

    /* ===================== */
    /* Factory methods       */
    /* ===================== */

    public static ErrorResponse forbidden(String message) {
        return ErrorResponse.builder()
                .error("ForbiddenOperationException")
                .errorMessage(message)
                .build();
    }

    public static ErrorResponse invalidCredentials() {
        return ErrorResponse.builder()
                .error("ForbiddenOperationException")
                .errorMessage("Invalid credentials. Invalid username or password.")
                .build();
    }

    public static ErrorResponse invalidToken() {
        return ErrorResponse.builder()
                .error("ForbiddenOperationException")
                .errorMessage("Invalid token.")
                .build();
    }

    public static ErrorResponse unsupported(String message) {
        return ErrorResponse.builder()
                .error("UnsupportedMediaType")
                .errorMessage(message)
                .build();
    }

    public static ErrorResponse illegalArgument(String message) {
        return ErrorResponse.builder()
                .error("IllegalArgumentException")
                .errorMessage(message)
                .build();
    }

    public static ErrorResponse badRequest(String message) {
        return ErrorResponse.builder()
                .error("BadRequestException")
                .errorMessage(message)
                .build();
    }
}
