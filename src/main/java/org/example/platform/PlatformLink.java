package org.example.platform;

import lombok.Getter;
import lombok.ToString;

import java.net.URI;

@Getter

public class PlatformLink {
    private final Platform platform;
    private final String link;

    public PlatformLink(Platform platform, String link) {
        this.platform = platform;
        this.link = link;
    }

    public URI toURI(){
        return URI.create(link);
    }
    @Override
    public String toString(){
        return link  +" -> "+ platform;
    }
}
