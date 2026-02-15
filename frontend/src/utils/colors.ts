import { SeverityLevel, IncidentStatus } from '../types';
// Format severity with color
export const getSeverityColor = (severity: SeverityLevel): string => {
  switch (severity) {
    case SeverityLevel.SEV1:
      return 'bg-red-100 text-red-800 border-red-300';
    case SeverityLevel.SEV2:
      return 'bg-orange-100 text-orange-800 border-orange-300';
    case SeverityLevel.SEV3:
      return 'bg-yellow-100 text-yellow-800 border-yellow-300';
    case SeverityLevel.SEV4:
      return 'bg-blue-100 text-blue-800 border-blue-300';
    default:
      return 'bg-gray-100 text-gray-800 border-gray-300';
  }
};

// Format status with color
export const getStatusColor = (status: IncidentStatus): string => {
  switch (status) {
    case IncidentStatus.OPEN:
      return 'bg-red-100 text-red-800 border-red-300';
    case IncidentStatus.MITIGATED:
      return 'bg-yellow-100 text-yellow-800 border-yellow-300';
    case IncidentStatus.RESOLVED:
      return 'bg-green-100 text-green-800 border-green-300';
    default:
      return 'bg-gray-100 text-gray-800 border-gray-300';
  }
};
