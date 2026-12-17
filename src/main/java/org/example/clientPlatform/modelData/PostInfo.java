package org.example.clientPlatform.modelData;

import org.example.platform.Platform;

public record PostInfo(
        Platform platform,
        String url,
        String author,
        String title,
        String publishedAt,
        Long viewCount,
        Long likeCount,
        Long commentCount
) {
}
