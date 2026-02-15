import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ArrowLeft, AlertCircle } from 'lucide-react';
import { Incident, UpdateIncidentRequest, IncidentStatus } from '../types';
import { incidentAPI } from '../services/api';
import { getSeverityColor, getStatusColor, formatDate } from '../utils';
import Button from './Button';

const IncidentDetailPage = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [incident, setIncident] = useState<Incident | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [isSaving, setIsSaving] = useState(false);

  const [formData, setFormData] = useState<UpdateIncidentRequest>({});

  useEffect(() => {
    if (id) {
      fetchIncident();
    }
  }, [id]);

  const fetchIncident = async () => {
    if (!id) return;

    setIsLoading(true);
    setError(null);
    try {
      const data = await incidentAPI.getIncident(id);
      setIncident(data);
      setFormData({});
    } catch (err: any) {
      setError(err?.message || 'Failed to load incident');
    } finally {
      setIsLoading(false);
    }
  };

  const handleSave = async () => {
    if (!incident || !id) return;

    // Check if it's resolved - can't edit resolved incidents
    if (incident.status === 'RESOLVED') {
      setError('Cannot edit resolved incidents');
      return;
    }

    setIsSaving(true);
    setError(null);
    try {
      const updated = await incidentAPI.updateIncident(id, formData);
      setIncident(updated);
      setIsEditing(false);
      setFormData({});
    } catch (err: any) {
      setError(err?.message || 'Failed to save incident');
    } finally {
      setIsSaving(false);
    }
  };

  const handleCancel = () => {
    setFormData({});
    setIsEditing(false);
  };

  const handleBack = () => {
    navigate('/');
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-96">
        <div className="text-center">
          <div className="inline-block animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mb-4" />
          <p className="text-gray-600">Loading incident...</p>
        </div>
      </div>
    );
  }

  if (!incident) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <button
            onClick={handleBack}
            className="p-2 hover:bg-gray-100 rounded-lg transition"
          >
            <ArrowLeft className="w-6 h-6 text-gray-600" />
          </button>
        </div>
        <div className="bg-red-50 border border-red-200 rounded-lg p-4">
          <p className="text-red-700">Incident not found</p>
        </div>
      </div>
    );
  }

  const isResolved = incident.status === 'RESOLVED';

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <button
            onClick={handleBack}
            className="p-2 hover:bg-gray-100 rounded-lg transition"
          >
            <ArrowLeft className="w-6 h-6 text-gray-600" />
          </button>
          <div>
            <h1 className="text-3xl font-bold text-gray-900">{incident.title}</h1>
            <p className="text-sm text-gray-500 mt-1">{incident.id}</p>
          </div>
        </div>
        {!isEditing && !isResolved && (
          <Button onClick={() => setIsEditing(true)}>Edit</Button>
        )}
        {isEditing && (
          <div className="flex gap-2">
            <Button variant="secondary" onClick={handleCancel}>
              Cancel
            </Button>
            <Button isLoading={isSaving} onClick={handleSave}>
              Save Changes
            </Button>
          </div>
        )}
      </div>

      {/* Error Message */}
      {error && (
        <div className="bg-red-50 border border-red-200 rounded-lg p-4 flex items-start gap-3">
          <AlertCircle className="w-5 h-5 text-red-600 flex-shrink-0 mt-0.5" />
          <p className="text-red-700">{error}</p>
        </div>
      )}

      {/* Warning for resolved incidents */}
      {isResolved && (
        <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-4 flex items-start gap-3">
          <AlertCircle className="w-5 h-5 text-yellow-600 flex-shrink-0 mt-0.5" />
          <p className="text-yellow-700">This incident is resolved and cannot be edited.</p>
        </div>
      )}

      {/* Content Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Main Content */}
        <div className="lg:col-span-2 space-y-6">
          {/* Summary */}
          <div className="bg-white border border-gray-200 rounded-lg p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Summary</h2>
            {isEditing ? (
              <textarea
                value={formData.summary !== undefined ? formData.summary : incident.summary}
                onChange={(e) => setFormData({ ...formData, summary: e.target.value })}
                disabled={isResolved}
                className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
                rows={4}
              />
            ) : (
              <p className="text-gray-700 whitespace-pre-wrap">{incident.summary}</p>
            )}
          </div>

          {/* Metadata */}
          <div className="bg-white border border-gray-200 rounded-lg p-6">
            <h2 className="text-lg font-semibold text-gray-900 mb-4">Details</h2>
            <div className="space-y-4">
              <div>
                <label className="text-sm font-medium text-gray-600">Service</label>
                <p className="text-gray-900 mt-1">{incident.service}</p>
              </div>

              <div>
                <label className="text-sm font-medium text-gray-600">Severity</label>
                <div className="mt-1">
                  <span className={`inline-block px-3 py-1 rounded-full text-sm font-medium border ${getSeverityColor(incident.severity)}`}>
                    {incident.severity}
                  </span>
                </div>
              </div>

              <div>
                <label className="text-sm font-medium text-gray-600">Created At</label>
                <p className="text-gray-900 mt-1">{formatDate(incident.createdAt)}</p>
              </div>

              <div>
                <label className="text-sm font-medium text-gray-600">Updated At</label>
                <p className="text-gray-900 mt-1">{formatDate(incident.updatedAt)}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Sidebar */}
        <div className="space-y-6">
          {/* Status */}
          <div className="bg-white border border-gray-200 rounded-lg p-6">
            <h3 className="text-sm font-semibold text-gray-900 mb-4">Status</h3>
            {isEditing ? (
              <select
                value={formData.status !== undefined ? formData.status : incident.status}
                onChange={(e) => setFormData({ ...formData, status: e.target.value as IncidentStatus })}
                disabled={isResolved}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
              >
                {Object.values(IncidentStatus).map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
            ) : (
              <span className={`inline-block px-3 py-1 rounded-full text-sm font-medium border ${getStatusColor(incident.status)}`}>
                {incident.status}
              </span>
            )}
          </div>

          {/* Owner */}
          <div className="bg-white border border-gray-200 rounded-lg p-6">
            <h3 className="text-sm font-semibold text-gray-900 mb-4">Owner</h3>
            {isEditing ? (
              <input
                type="text"
                value={formData.owner !== undefined ? formData.owner : incident.owner}
                onChange={(e) => setFormData({ ...formData, owner: e.target.value })}
                disabled={isResolved}
                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
              />
            ) : (
              <p className="text-gray-900">{incident.owner}</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default IncidentDetailPage;
