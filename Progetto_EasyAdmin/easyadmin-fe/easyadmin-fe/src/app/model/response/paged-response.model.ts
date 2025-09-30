export interface PagedResponse<T> {
    content: T[];
    page: {
        totalElements: number;
        totalPages: number;
        currentPage: number;
        pageSize: number;
    };
}
