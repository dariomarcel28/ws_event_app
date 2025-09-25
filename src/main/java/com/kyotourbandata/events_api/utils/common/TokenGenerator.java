package com.kyotourbandata.events_api.utils.common;

import java.security.SecureRandom;
import java.util.Base64;

public final class TokenGenerator {
    private static final SecureRandom RNG = new SecureRandom();
    public static String newCode(int bytes) { // 16..24 bytes → 22..32 chars base64url
        byte[] buf = new byte[bytes];
        RNG.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }
}
