package com.quizapp.service.push;

/** Delivers one notification to one device. ApnsPushSender in production; tests swap in their own. */
public interface PushSender {

    enum Result {
        SENT,
        /** The token is dead (app deleted, notifications turned off for good) - stop using it. */
        UNREGISTERED,
        /** Anything else: logged, and the token is kept for next time. */
        FAILED
    }

    /** False until the credentials are set - nothing is attempted then. */
    boolean isConfigured();

    Result send(String token, PushMessage message);
}
