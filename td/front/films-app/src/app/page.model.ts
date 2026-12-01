// Format de réponse paginée renvoyé par le back (PagedModel de Spring Data)
export interface Page<T> {
  content: T[];
  page: {
    size: number;
    number: number;
    totalElements: number;
    totalPages: number;
  };
}
