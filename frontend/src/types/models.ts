import { SeverityLevel, IncidentStatus } from './enums';

export interface Incident {
  id: string;
  title: string;
  service: string;
  severity: SeverityLevel;
  status: IncidentStatus;
  owner: string;
  summary: string;
  createdAt: string;
  updatedAt: string;
}
