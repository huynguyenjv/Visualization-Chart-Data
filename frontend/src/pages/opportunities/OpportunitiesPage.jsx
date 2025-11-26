import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { potentialNeedAPI, departmentAPI, customerAPI } from '../../api/client';
import { Plus, Search, Filter, Edit, Trash2, Target, TrendingUp, DollarSign, Building2 } from 'lucide-react';
import OpportunityModal from '../../components/opportunities/OpportunityModal';
import { useAuth } from '../../contexts/AuthContext';

const OpportunitiesPage = () => {
  const queryClient = useQueryClient();
  const { canEdit } = useAuth();
  
  const [page, setPage] = useState(0);
  const [filters, setFilters] = useState({
    status: '',
    priority: '',
    targetDepartmentId: '',
  });
  const [showModal, setShowModal] = useState(false);
  const [selectedOpportunity, setSelectedOpportunity] = useState(null);

  const { data: opportunitiesData, isLoading } = useQuery({
    queryKey: ['opportunities', page, filters],
    queryFn: () => {
      if (filters.status || filters.priority || filters.targetDepartmentId) {
        return potentialNeedAPI.search({
          ...filters,
          page,
          size: 20,
        });
      }
      return potentialNeedAPI.getAll({ page, size: 20 });
    },
  });

  const { data: departmentsData } = useQuery({
    queryKey: ['departments'],
    queryFn: () => departmentAPI.getAll(),
  });

  const deleteMutation = useMutation({
    mutationFn: (id) => potentialNeedAPI.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['opportunities'] });
    },
  });

  const opportunities = opportunitiesData?.data?.content || [];
  const totalPages = opportunitiesData?.data?.totalPages || 0;
  const departments = departmentsData?.data || [];

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
      maximumFractionDigits: 0,
    }).format(value);
  };

  const getPriorityBadge = (priority) => {
    const badges = {
      HIGH: 'badge-danger',
      MEDIUM: 'badge-warning',
      LOW: 'badge-info',
    };
    return badges[priority] || 'badge-info';
  };

  const getStatusBadge = (status) => {
    const badges = {
      IDENTIFIED: 'badge-info',
      IN_PROGRESS: 'badge-warning',
      CONVERTED: 'badge-success',
      LOST: 'badge-danger',
    };
    return badges[status] || 'badge-info';
  };

  const handleEdit = (opportunity) => {
    setSelectedOpportunity(opportunity);
    setShowModal(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this opportunity?')) {
      try {
        await deleteMutation.mutateAsync(id);
      } catch (error) {
        alert('Failed to delete opportunity: ' + (error.response?.data?.message || error.message));
      }
    }
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setSelectedOpportunity(null);
  };

  // Calculate statistics
  const stats = {
    total: opportunities.length,
    totalValue: opportunities.reduce((sum, opp) => sum + (opp.estimatedValue || 0), 0),
    highPriority: opportunities.filter(opp => opp.priority === 'HIGH').length,
    converted: opportunities.filter(opp => opp.status === 'CONVERTED').length,
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Cross-Sell Opportunities</h1>
          <p className="text-gray-600 mt-1">Manage and track cross-selling opportunities</p>
        </div>
        {canEdit && (
          <button
            onClick={() => setShowModal(true)}
            className="btn-primary flex items-center gap-2"
          >
            <Plus className="w-5 h-5" />
            Add Opportunity
          </button>
        )}
      </div>

      {/* Statistics */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div className="card bg-gradient-to-br from-blue-500 to-blue-600 text-white">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-blue-100">Total Opportunities</p>
              <p className="text-3xl font-bold mt-2">{stats.total}</p>
            </div>
            <Target className="w-12 h-12 text-blue-200" />
          </div>
        </div>

        <div className="card bg-gradient-to-br from-green-500 to-green-600 text-white">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-green-100">Total Value</p>
              <p className="text-2xl font-bold mt-2">
                {formatCurrency(stats.totalValue)}
              </p>
            </div>
            <DollarSign className="w-12 h-12 text-green-200" />
          </div>
        </div>

        <div className="card bg-gradient-to-br from-red-500 to-red-600 text-white">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-red-100">High Priority</p>
              <p className="text-3xl font-bold mt-2">{stats.highPriority}</p>
            </div>
            <TrendingUp className="w-12 h-12 text-red-200" />
          </div>
        </div>

        <div className="card bg-gradient-to-br from-purple-500 to-purple-600 text-white">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-purple-100">Converted</p>
              <p className="text-3xl font-bold mt-2">{stats.converted}</p>
            </div>
            <TrendingUp className="w-12 h-12 text-purple-200" />
          </div>
        </div>
      </div>

      {/* Filters */}
      <div className="card">
        <div className="flex items-center gap-2 mb-4">
          <Filter className="w-5 h-5 text-gray-600" />
          <h3 className="font-semibold text-gray-900">Filters</h3>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Status
            </label>
            <select
              value={filters.status}
              onChange={(e) => setFilters({ ...filters, status: e.target.value })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            >
              <option value="">All Statuses</option>
              <option value="IDENTIFIED">Identified</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="CONVERTED">Converted</option>
              <option value="LOST">Lost</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Priority
            </label>
            <select
              value={filters.priority}
              onChange={(e) => setFilters({ ...filters, priority: e.target.value })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            >
              <option value="">All Priorities</option>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">
              Target Department
            </label>
            <select
              value={filters.targetDepartmentId}
              onChange={(e) => setFilters({ ...filters, targetDepartmentId: e.target.value })}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            >
              <option value="">All Departments</option>
              {departments.map(dept => (
                <option key={dept.id} value={dept.id}>{dept.name}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Opportunities List */}
      <div className="card">
        {isLoading ? (
          <div className="flex justify-center py-12">
            <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
          </div>
        ) : opportunities.length > 0 ? (
          <>
            <div className="space-y-4">
              {opportunities.map((opportunity) => (
                <div
                  key={opportunity.id}
                  className="border border-gray-200 rounded-lg p-4 hover:shadow-md transition-shadow"
                >
                  <div className="flex items-start justify-between">
                    <div className="flex-1">
                      <div className="flex items-center gap-2 mb-2">
                        <span className={`badge ${getPriorityBadge(opportunity.priority)}`}>
                          {opportunity.priority}
                        </span>
                        <span className={`badge ${getStatusBadge(opportunity.status)}`}>
                          {opportunity.status.replace('_', ' ')}
                        </span>
                      </div>

                      <h3 className="text-lg font-semibold text-gray-900 mb-2">
                        {opportunity.productService}
                      </h3>

                      <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
                        <div className="flex items-center gap-2 text-gray-600">
                          <Building2 className="w-4 h-4" />
                          <span>Customer: {opportunity.customer?.name}</span>
                        </div>
                        <div className="flex items-center gap-2 text-gray-600">
                          <Target className="w-4 h-4" />
                          <span>Target: {opportunity.targetDepartment?.name}</span>
                        </div>
                        <div className="flex items-center gap-2 text-green-600 font-semibold">
                          <DollarSign className="w-4 h-4" />
                          <span>{formatCurrency(opportunity.estimatedValue)}</span>
                        </div>
                      </div>

                      {opportunity.notes && (
                        <p className="text-sm text-gray-500 mt-2 italic">
                          {opportunity.notes}
                        </p>
                      )}
                    </div>

                    {canEdit && (
                      <div className="flex gap-2 ml-4">
                        <button
                          onClick={() => handleEdit(opportunity)}
                          className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                        >
                          <Edit className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() => handleDelete(opportunity.id)}
                          className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex items-center justify-center gap-2 mt-6">
                <button
                  onClick={() => setPage(Math.max(0, page - 1))}
                  disabled={page === 0}
                  className="px-4 py-2 border border-gray-300 rounded-lg disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                >
                  Previous
                </button>
                <span className="text-gray-600">
                  Page {page + 1} of {totalPages}
                </span>
                <button
                  onClick={() => setPage(Math.min(totalPages - 1, page + 1))}
                  disabled={page >= totalPages - 1}
                  className="px-4 py-2 border border-gray-300 rounded-lg disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                >
                  Next
                </button>
              </div>
            )}
          </>
        ) : (
          <div className="text-center py-12 text-gray-500">
            <Target className="w-12 h-12 mx-auto mb-3 text-gray-400" />
            <p>No opportunities found</p>
          </div>
        )}
      </div>

      {/* Modal */}
      {showModal && (
        <OpportunityModal
          opportunity={selectedOpportunity}
          onClose={handleCloseModal}
        />
      )}
    </div>
  );
};

export default OpportunitiesPage;
