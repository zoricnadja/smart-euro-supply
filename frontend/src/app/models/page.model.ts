export interface Sort {
  sorted: boolean;
  unsorted: boolean;
  empty: boolean;
}

export interface Pageable {
  offset: number;
  pageNumber: number;
  pageSize: number;
  paged: boolean;
  unpaged: boolean;
  sort: Sort;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;            
  number: number;         
  first: boolean;
  last: boolean;
  numberOfElements: number;
  empty: boolean;
  sort: Sort;
  pageable: Pageable;
}
