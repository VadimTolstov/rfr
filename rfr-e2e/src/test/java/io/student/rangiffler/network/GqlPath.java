package io.student.rangiffler.network;

import io.student.rangiffler.data.MockPhoto;

/** Builds JSON paths for fields in GraphQL responses. */
public final class GqlPath {
    private GqlPath() {
    }

    public static String likes(MockPhoto photo) {
        return "$.data.feed.photos.edges[?(@.node.description == '"
            + photo.description().replace("\\", "\\\\").replace("'", "\\'") + "')].node.likes.total";
    }
}
