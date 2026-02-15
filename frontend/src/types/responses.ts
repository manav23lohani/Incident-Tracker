export interface PaginatedResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  isLast: boolean;
  isFirst: boolean;
  hasMore: boolean;
}

export interface ErrorResponse {
  message: string;
  statusCode: number;
  timestamp: string;
}
