import React from 'react';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import Button from './Button';

interface PaginationProps {
  currentPage: number;
  totalPages: number;
  totalElements: number;
  pageSize: number;
  onPageChange: (page: number) => void;
  onPageSizeChange: (size: number) => void;
}

const Pagination: React.FC<PaginationProps> = ({
  currentPage,
  totalPages,
  totalElements,
  pageSize,
  onPageChange,
  onPageSizeChange,
}) => {
  const startIdx = currentPage * pageSize + 1;
  const endIdx = Math.min((currentPage + 1) * pageSize, totalElements);

  const pagesToShow = 5;
  let startPage = Math.max(0, currentPage - Math.floor(pagesToShow / 2));
  let endPage = Math.min(totalPages, startPage + pagesToShow);

  if (endPage - startPage < pagesToShow) {
    startPage = Math.max(0, endPage - pagesToShow);
  }

  const pageNumbers = Array.from({ length: endPage - startPage }, (_, i) => startPage + i);

  return (
    <div className="flex flex-col sm:flex-row items-center justify-between gap-4 mt-6 p-4 bg-white border border-gray-200 rounded-lg">
      <div className="flex items-center gap-2">
        <span className="text-sm text-gray-600">
          Showing {startIdx} to {endIdx} of {totalElements}
        </span>
      </div>

      <div className="flex items-center gap-4">
        <div className="flex items-center gap-2">
          <label htmlFor="pageSize" className="text-sm text-gray-600">
            Per page:
          </label>
          <select
            id="pageSize"
            value={pageSize}
            onChange={(e) => onPageSizeChange(Number(e.target.value))}
            className="px-3 py-1 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
          >
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
            <option value={50}>50</option>
          </select>
        </div>

        <div className="flex items-center gap-2">
          <Button
            size="sm"
            variant="secondary"
            disabled={currentPage === 0}
            onClick={() => onPageChange(currentPage - 1)}
          >
            <ChevronLeft className="w-4 h-4" />
          </Button>

          {startPage > 0 && (
            <>
              <Button
                size="sm"
                variant="secondary"
                onClick={() => onPageChange(0)}
              >
                1
              </Button>
              {startPage > 1 && <span className="text-gray-500">...</span>}
            </>
          )}

          {pageNumbers.map((page) => (
            <Button
              key={page}
              size="sm"
              variant={page === currentPage ? 'primary' : 'secondary'}
              onClick={() => onPageChange(page)}
            >
              {page + 1}
            </Button>
          ))}

          {endPage < totalPages && (
            <>
              {endPage < totalPages - 1 && <span className="text-gray-500">...</span>}
              <Button
                size="sm"
                variant="secondary"
                onClick={() => onPageChange(totalPages - 1)}
              >
                {totalPages}
              </Button>
            </>
          )}

          <Button
            size="sm"
            variant="secondary"
            disabled={currentPage >= totalPages - 1}
            onClick={() => onPageChange(currentPage + 1)}
          >
            <ChevronRight className="w-4 h-4" />
          </Button>
        </div>
      </div>
    </div>
  );
};

export default Pagination;
