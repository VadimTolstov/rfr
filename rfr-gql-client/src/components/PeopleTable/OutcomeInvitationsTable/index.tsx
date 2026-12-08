import {useState} from "react";
import {PeopleTable} from "..";
import {useGetOutcomeInvitations} from "../../../hooks/useGetOutcomeInvitations";

export const OutcomeInvitationsTable = () => {
    const [page, setPage] = useState(0);
    const [search, setSearch] = useState("");

    const handleInputSearch = (value: string) => {
        setSearch(value);
        setPage(0);
    }
    const {data, loading, error, hasNextPage, hasPreviousPage, refetch} = useGetOutcomeInvitations({page, search});

    return (
        <PeopleTable
            data={data}
            loading={loading}
            error={error}
            page={page}
            setPage={setPage}
            hasNextPage={hasNextPage}
            hasPreviousPage={hasPreviousPage}
            setSearch={handleInputSearch}
            onRefresh={() => refetch()}
        />
    )
}
