package com.enterprise.canteen.utils;

import java.util.UUID;

public final class UuidUtils {

    private UuidUtils() {
    }

    public static String randomToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
