package io.student.rangiffler.network;

/** Pairs each prepared GraphQL response with the operation it answers. */
public enum GqlFixture {
    FRIENDS_WITH_STUB_FRIEND(GqlOperationName.GET_FRIENDS, "gql/get-friends-with-stub-friend.json"),
    PEOPLE_WITH_STUB_USER(GqlOperationName.GET_PEOPLE, "gql/get-people-with-stub-user.json"),
    FEED_WITHOUT_AMSTERDAM(GqlOperationName.GET_FEED, "gql/get-feed-without-amsterdam.json");

    private final GqlOperationName operation;
    private final String resource;

    GqlFixture(GqlOperationName operation, String resource) {
        this.operation = operation;
        this.resource = resource;
    }

    public GqlOperationName operation() {
        return operation;
    }

    public String resource() {
        return resource;
    }

    @Override
    public String toString() {
        return operation + " — " + resource;
    }
}
