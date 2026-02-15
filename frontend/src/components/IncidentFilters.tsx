import React from 'react';
import { Search, X } from 'lucide-react';
import { SeverityLevel, IncidentStatus } from '../types';
import Button from './Button';

interface IncidentFiltersProps {
  search?: string;
  service?: string;
  severity?: string;
  status?: string;
  owner?: string;
  onSearchChange: (value: string) => void;
  onServiceChange: (value: string) => void;
  onSeverityChange: (value: string) => void;
  onStatusChange: (value: string) => void;
  onOwnerChange: (value: string) => void;
  onReset: () => void;
}

const IncidentFilters: React.FC<IncidentFiltersProps> = ({
  search = '',
  service = '',
  severity = '',
  status = '',
  owner = '',
  onSearchChange,
  onServiceChange,
  onSeverityChange,
  onStatusChange,
  onOwnerChange,
  onReset,
}) => {
  const hasFilters = search || service || severity || status || owner;

  return (
    <div className="bg-white border border-gray-200 rounded-lg p-4 mb-6 space-y-4">
      {/* Search Bar */}
      <div className="relative">
        <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" />
        <input
          type="text"
          placeholder="Search incidents by title..."
          value={search}
          onChange={(e) => onSearchChange(e.target.value)}
          className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
        />
      </div>

      {/* Filters */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 border-t border-gray-200 pt-4">
        <div>
          <label htmlFor="service" className="block text-sm font-medium text-gray-700 mb-2">
            Service
          </label>
          <input
            id="service"
            type="text"
            placeholder="e.g., API, Database"
            value={service}
            onChange={(e) => onServiceChange(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
          />
        </div>

        <div>
          <label htmlFor="severity" className="block text-sm font-medium text-gray-700 mb-2">
            Severity
          </label>
          <select
            id="severity"
            value={severity}
            onChange={(e) => onSeverityChange(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
          >
            <option value="">All Severities</option>
            {Object.values(SeverityLevel).map((level) => (
              <option key={level} value={level}>
                {level}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label htmlFor="status" className="block text-sm font-medium text-gray-700 mb-2">
            Status
          </label>
          <select
            id="status"
            value={status}
            onChange={(e) => onStatusChange(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
          >
            <option value="">All Statuses</option>
            {Object.values(IncidentStatus).map((s) => (
              <option key={s} value={s}>
                {s}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label htmlFor="owner" className="block text-sm font-medium text-gray-700 mb-2">
            Owner
          </label>
          <input
            id="owner"
            type="text"
            placeholder="e.g., John Doe"
            value={owner}
            onChange={(e) => onOwnerChange(e.target.value)}
            className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
          />
        </div>
      </div>

      {/* Active Filters */}
      {hasFilters && (
        <div className="flex flex-wrap gap-2 pt-2 border-t border-gray-200">
          {search && (
            <span className="inline-flex items-center gap-2 bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm border border-blue-300">
              Search: {search}
              <X
                className="w-4 h-4 cursor-pointer hover:text-blue-900"
                onClick={() => onSearchChange('')}
              />
            </span>
          )}
          {service && (
            <span className="inline-flex items-center gap-2 bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm border border-blue-300">
              Service: {service}
              <X
                className="w-4 h-4 cursor-pointer hover:text-blue-900"
                onClick={() => onServiceChange('')}
              />
            </span>
          )}
          {severity && (
            <span className="inline-flex items-center gap-2 bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm border border-blue-300">
              Severity: {severity}
              <X
                className="w-4 h-4 cursor-pointer hover:text-blue-900"
                onClick={() => onSeverityChange('')}
              />
            </span>
          )}
          {status && (
            <span className="inline-flex items-center gap-2 bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm border border-blue-300">
              Status: {status}
              <X
                className="w-4 h-4 cursor-pointer hover:text-blue-900"
                onClick={() => onStatusChange('')}
              />
            </span>
          )}
          {owner && (
            <span className="inline-flex items-center gap-2 bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm border border-blue-300">
              Owner: {owner}
              <X
                className="w-4 h-4 cursor-pointer hover:text-blue-900"
                onClick={() => onOwnerChange('')}
              />
            </span>
          )}
          <Button size="sm" variant="secondary" onClick={onReset} className="flex items-center gap-2">
            Clear All
          </Button>
        </div>
      )}
    </div>
  );
};

export default IncidentFilters;
