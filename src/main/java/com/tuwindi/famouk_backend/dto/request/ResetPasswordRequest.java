package com.tuwindi.famouk_backend.dto.request;

import lombok.Data;

public record ResetPasswordRequest (
        String newPassword,
        String currentPassword
) {

}
