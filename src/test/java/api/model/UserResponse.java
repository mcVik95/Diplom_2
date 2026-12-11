package api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("refreshToken")
    private String refreshToken;

    @JsonProperty("message")
    private String message;

    @JsonProperty("user")
    private UserData user;

    public boolean isSuccess() {
        return success;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public String getMessage() {
        return message;
    }

    public UserData getUser() {
        return user;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class UserData {

        @JsonProperty("email")
        private String email;

        @JsonProperty("name")
        private String name;

        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }
    }
}