package com.inverntory.authservice.utils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Utility {

    public static String decode(String encodeToken) {
        byte[] decodedBytes = Base64.getUrlDecoder().decode(encodeToken);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }

}
