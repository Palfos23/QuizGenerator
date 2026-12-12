package com.quizapp.service.push;

/**
 * One notification. {@code path} is the app page to open when it's tapped; {@code threadId} groups them on the
 * lock screen; {@code collapseId} lets a newer one replace an older one of the same kind instead of piling up.
 */
public record PushMessage(String title, String body, String path, String threadId, String collapseId) {
}
