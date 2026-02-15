import { SeverityLevel, IncidentStatus } from './enums';

export interface CreateIncidentRequest {
  title: string;
  service: string;
  severity: SeverityLevel;
  owner: string;
  summary: string;
}

export interface UpdateIncidentRequest {
  status?: IncidentStatus;
  owner?: string;
  summary?: string;
}
