import { ChevronUp, ChevronDown } from 'lucide-react';
import { Incident } from '../types';
import { getSeverityColor, getStatusColor, formatTimeAgo } from '../utils';

interface IncidentTableProps {
  incidents: Incident[];
  isLoading: boolean;
  sortField?: string;
  sortDirection?: 'asc' | 'desc';
  onSort?: (field: string) => void;
  onRowClick?: (incident: Incident) => void;
}

const IncidentTable: React.FC<IncidentTableProps> = ({
  incidents,
  isLoading,
  sortField,
  sortDirection,
  onSort,
  onRowClick,
}) => {
  const handleSort = (field: string) => {
    if (onSort) {
      onSort(field);
    }
  };

  const SortIcon = ({ field }: { field: string }) => {
    if (sortField !== field) {
      return <div className="w-4 h-4" />;
    }
    return sortDirection === 'asc' ? (
      <ChevronUp className="w-4 h-4" />
    ) : (
      <ChevronDown className="w-4 h-4" />
    );
  };

  const TableHeader = ({ label, field }: { label: string; field: string }) => (
    <th
      onClick={() => handleSort(field)}
      className="px-6 py-3 text-left text-xs font-medium text-gray-700 bg-gray-50 border-b cursor-pointer hover:bg-gray-100 transition"
    >
      <div className="flex items-center gap-2">
        {label}
        <SortIcon field={field} />
      </div>
    </th>
  );

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mb-4" />
          <p className="text-gray-600">Loading incidents...</p>
        </div>
      </div>
    );
  }

  if (incidents.length === 0) {
    return (
      <div className="flex items-center justify-center h-64">
        <p className="text-gray-500">No incidents found</p>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto border border-gray-200 rounded-lg">
      <table className="w-full">
        <thead>
          <tr>
            <TableHeader label="Title" field="title" />
            <TableHeader label="Service" field="service" />
            <TableHeader label="Severity" field="severity" />
            <TableHeader label="Status" field="status" />
            <TableHeader label="Owner" field="owner" />
            <TableHeader label="Created" field="createdAt" />
          </tr>
        </thead>
        <tbody>
          {incidents.map((incident) => (
            <tr
              key={incident.id}
              onClick={() => onRowClick?.(incident)}
              className="border-b hover:bg-gray-50 cursor-pointer transition"
            >
              <td className="px-6 py-4 text-sm font-medium text-blue-600 hover:underline">
                {incident.title}
              </td>
              <td className="px-6 py-4 text-sm text-gray-700">{incident.service}</td>
              <td className="px-6 py-4">
                <span className={`inline-block px-3 py-1 rounded-full text-xs font-medium border ${getSeverityColor(incident.severity)}`}>
                  {incident.severity}
                </span>
              </td>
              <td className="px-6 py-4">
                <span className={`inline-block px-3 py-1 rounded-full text-xs font-medium border ${getStatusColor(incident.status)}`}>
                  {incident.status}
                </span>
              </td>
              <td className="px-6 py-4 text-sm text-gray-700">{incident.owner}</td>
              <td className="px-6 py-4 text-sm text-gray-500">{formatTimeAgo(incident.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default IncidentTable;
