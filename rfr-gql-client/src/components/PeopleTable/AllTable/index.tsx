import {useState} from "react";
import {PeopleTable} from ".."
import {useQueryPeople} from "../../../hooks/useQueryPeople";

export const AllTable = () => {
    const [page, setPage] = useState(0);
    const [search, setSearch] = useState("");

    const handleInputSearch = (value: string) => {
        setSearch(value);
        setPage(0);
    }

    const {data, loading, error, hasNextPage, hasPreviousPage, refetch} = useQueryPeople({page, search});

    return (
        <PeopleTable
            data={data}
            loading={loading}
            error={error}
            page={page}
            setPage={setPage}
            hasNextPage={hasNextPage}
            hasPreviousPage={hasPreviousPage}
            onRefresh={() => refetch()}
            setSearch={handleInputSearch}
        />
    )
}
