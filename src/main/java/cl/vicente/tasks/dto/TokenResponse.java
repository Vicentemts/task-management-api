package cl.vicente.tasks.dto;

public record TokenResponse(String token, String type) {

    public static TokenResponse bearer(String token) {
        return new TokenResponse(token, "Bearer");
    }
}
