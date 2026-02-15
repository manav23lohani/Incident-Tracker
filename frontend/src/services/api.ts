import axios, { AxiosInstance } from 'axios';
import { Incident, CreateIncidentRequest, UpdateIncidentRequest, PaginatedResponse, ErrorResponse } from '../types';

const baseURL = (import.meta.env.VITE_API_URL as string) || 'http://localhost:8080/api';

const apiClient: AxiosInstance = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const errorResponse: ErrorResponse = error.response?.data || {
      message: error.message || 'An error occurred',
      statusCode: error.response?.status || 500,
      timestamp: new Date().toISOString(),
    };
    return Promise.reject(errorResponse);
  }
);

export const incidentAPI = {
  // List incidents with pagination, filtering, and sorting
  getIncidents: async (
    page: number = 0,
    size: number = 10,
    sort?: string,
    direction?: 'asc' | 'desc',
    title?: string,
    service?: string,
    severity?: string,
    status?: string,
    owner?: string
  ): Promise<PaginatedResponse<Incident>> => {
    const params = new URLSearchParams();
    params.append('pageNumber', page.toString());
    params.append('pageSize', size.toString());
    if (sort) params.append('sortBy', sort);
    if (direction) params.append('sortDirection', direction.toUpperCase());
    if (title) params.append('title', title);
    if (service) params.append('service', service);
    if (severity) params.append('severity', severity);
    if (status) params.append('status', status);
    if (owner) params.append('owner', owner);

    const url = `/incidents?${params.toString()}`;
    console.log('API Request URL:', url);
    console.log('API Request Params:', {
      title,
      service,
      severity,
      status,
      owner,
    });

    const response = await apiClient.get<PaginatedResponse<Incident>>(url);
    return response.data;
  },

  // Get a single incident
  getIncident: async (id: string): Promise<Incident> => {
    const response = await apiClient.get<Incident>(`/incidents/${id}`);
    return response.data;
  },

  // Create a new incident
  createIncident: async (data: CreateIncidentRequest): Promise<Incident> => {
    const response = await apiClient.post<Incident>('/incidents', data);
    return response.data;
  },

  // Update an incident
  updateIncident: async (id: string, data: UpdateIncidentRequest): Promise<Incident> => {
    const response = await apiClient.patch<Incident>(`/incidents/${id}`, data);
    return response.data;
  },
};

export default apiClient;
