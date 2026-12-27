package com.chat.application.auth.service.result;

import com.chat.application.auth.dto.response.AuthResponse;
import com.chat.application.auth.token.IssuedRefreshToken;

public record LoginResult(
        AuthResponse authResponse,

        IssuedRefreshToken refreshToken
) {


}
