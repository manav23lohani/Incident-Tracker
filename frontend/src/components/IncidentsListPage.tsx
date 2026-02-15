import React, { useState, useEffect } from 'react';
import { AlertCircle } from 'lucide-react';
import { Incident, PaginatedResponse } from '../types';
import { incidentAPI } from '../services/api';
import { useDebounce } from '../hooks/hooks';
import IncidentTable from './IncidentTable';
import IncidentFilters from './IncidentFilters';
import Pagination from './Pagination';
import CreateIncidentModal from './CreateIncidentModal';
import Button from './Button';

const IncidentsListPage: React.FC<{ onSelectIncident: (incident: Incident) => void }> = ({
  onSelectIncident,
}) => {
  // Pagination state
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);

  // Filter and search state
  const [search, setSearch] = useState('');
  const [service, setService] = useState('');
  const [severity, setSeverity] = useState('');
  const [status, setStatus] = useState('');
  const [owner, setOwner] = useState('');

  // Sorting state
  const [sortField, setSortField] = useState('createdAt');
  const [sortDirection, setSortDirection] = useState<'asc' | 'desc'>('desc');

  // Data and UI state
  const [incidents, setIncidents] = useState<Incident[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  // Modal state
  const [showCreateModal, setShowCreateModal] = useState(false);

  // Debounced search
  const debouncedSearch = useDebounce(search, 500);

  // Fetch incidents when filters/pagination changes
  useEffect(() => {
    fetchIncidents();
  }, [currentPage, pageSize, debouncedSearch, service, severity, status, owner, sortField, sortDirection]);

  const fetchIncidents = async () => {
    setIsLoading(true);
    setError(null);
    try {
      const titleParam = debouncedSearch || undefined;
      const serviceParam = service || undefined;

      console.log('Fetching incidents with:', {
        title: titleParam,
        service: serviceParam,
        severity: severity || undefined,
        status: status || undefined,
        owner: owner || undefined,
        page: currentPage,
        size: pageSize,
      });

      const response: PaginatedResponse<Incident> = await incidentAPI.getIncidents(
        currentPage,
        pageSize,
        sortField,
        sortDirection,
        titleParam,
        serviceParam,
        severity || undefined,
        status || undefined,
        owner || undefined
      );

      console.log('Response received:', response);

      setIncidents(response.content);
      setTotalPages(response.totalPages);
      setTotalElements(response.totalElements);
    } catch (err: any) {
      console.error('Error fetching incidents:', err);
      setError(err?.message || 'Failed to load incidents');
      setIncidents([]);
    } finally {
      setIsLoading(false);
    }
  };

  const handleSort = (field: string) => {
    if (sortField === field) {
      // Toggle direction
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      // Change field
      setSortField(field);
      setSortDirection('asc');
    }
    // Reset to first page on sort change
    setCurrentPage(0);
  };

  const handleResetFilters = () => {
    setSearch('');
    setService('');
    setSeverity('');
    setStatus('');
    setOwner('');
    setCurrentPage(0);
  };

  const handleCreateSuccess = (message: string) => {
    setSuccessMessage(message);
    setCurrentPage(0); // Go to first page to see new incident
    setTimeout(() => setSuccessMessage(null), 5000);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-4xl font-bold text-gray-900">Incidents</h1>
          <p className="text-gray-600 mt-1">Manage and track system incidents</p>
        </div>
        <Button size="lg" onClick={() => setShowCreateModal(true)}>
          Create Incident
        </Button>
      </div>

      {/* Success Message */}
      {successMessage && (
        <div className="bg-green-50 border border-green-200 rounded-lg p-4 flex items-start gap-3">
          <div className="text-green-600 font-semibold">✓</div>
          <p className="text-green-700">{successMessage}</p>
        </div>
      )}

      {/* Error Message */}
      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
          <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0 mt-0.5" />
          <div>
            <p className="text-red-700">{error}</p>
            <button
              onClick={fetchIncidents}
              className="text-red-600 hover:text-red-800 text-sm font-medium mt-2 underline"
            >
              Try again
            </button>
          </div>
        </div>
      )}

      {/* Filters */}
      <IncidentFilters
        search={search}
        service={service}
        severity={severity}
        status={status}
        owner={owner}
        onSearchChange={setSearch}
        onServiceChange={setService}
        onSeverityChange={setSeverity}
        onStatusChange={setStatus}
        onOwnerChange={setOwner}
        onReset={handleResetFilters}
      />

      {/* Table */}
      <IncidentTable
        incidents={incidents}
        isLoading={isLoading}
        sortField={sortField}
        sortDirection={sortDirection}
        onSort={handleSort}
        onRowClick={onSelectIncident}
      />

      {/* Pagination */}
      {incidents.length > 0 && (
        <Pagination
          currentPage={currentPage}
          totalPages={totalPages}
          totalElements={totalElements}
          pageSize={pageSize}
          onPageChange={setCurrentPage}
          onPageSizeChange={(newSize) => {
            setPageSize(newSize);
            setCurrentPage(0);
          }}
        />
      )}

      {/* Create Incident Modal */}
      <CreateIncidentModal
        isOpen={showCreateModal}
        onClose={() => setShowCreateModal(false)}
        onSuccess={handleCreateSuccess}
      />
    </div>
  );
};

export default IncidentsListPage;
