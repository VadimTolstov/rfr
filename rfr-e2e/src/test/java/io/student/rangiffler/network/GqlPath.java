package io.student.rangiffler.network;

/** Builds JSON paths for fields in GraphQL responses. */
public final class GqlPath {
    private GqlPath() {
    }

    public static String likes(String description) {
        return "$.data.feed.photos.edges[?(@.node.description == '"
            + description.replace("\\", "\\\\").replace("'", "\\'") + "')].node.likes.total";
    }
}
