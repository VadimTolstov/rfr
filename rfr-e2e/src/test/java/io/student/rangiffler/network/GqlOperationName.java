package io.student.rangiffler.network;

/** Identifies the GraphQL operations intercepted by browser tests. */
public enum GqlOperationName {
    GET_USER("GetUser"),
    GET_FRIENDS("GetFriends"),
    GET_PEOPLE("GetPeople"),
    GET_FEED("GetFeed"),
    FRIENDSHIP_ACTION("FriendshipAction");

    private final String operation;

    GqlOperationName(String operation) {
        this.operation = operation;
    }

    @Override
    public String toString() {
        return operation;
    }
}
