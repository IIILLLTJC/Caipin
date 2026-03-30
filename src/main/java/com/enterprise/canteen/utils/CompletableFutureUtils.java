package com.enterprise.canteen.utils;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

public final class CompletableFutureUtils {

    private CompletableFutureUtils() {
    }

    public static <T> T await(CompletableFuture<T> future, String defaultMessage) {
        try {
            return future.join();
        } catch (CompletionException ex) {
            throw toBusinessException(ex, defaultMessage);
        }
    }

    public static BusinessException toBusinessException(Throwable throwable, String defaultMessage) {
        Throwable root = unwrap(throwable);
        if (root instanceof BusinessException businessException) {
            return businessException;
        }
        if (root instanceof TimeoutException) {
            return new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), defaultMessage + " timeout");
        }
        String message = root.getMessage();
        if (message == null || message.isBlank()) {
            message = defaultMessage;
        }
        return new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), message);
    }

    public static String resolveMessage(Throwable throwable, String defaultMessage) {
        Throwable root = unwrap(throwable);
        if (root instanceof TimeoutException) {
            return defaultMessage + " timeout";
        }
        String message = root.getMessage();
        return message == null || message.isBlank() ? defaultMessage : message;
    }

    public static Throwable unwrap(Throwable throwable) {
        Throwable current = throwable;
        while (current instanceof CompletionException || current instanceof ExecutionException) {
            if (current.getCause() == null) {
                break;
            }
            current = current.getCause();
        }
        return current;
    }
}