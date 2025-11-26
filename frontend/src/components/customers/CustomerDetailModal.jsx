import { useQuery } from '@tanstack/react-query';
import { customerAPI } from '../../api/client';
import { X, Building2, User, Phone, Mail, Briefcase, DollarSign, Users, Target } from 'lucide-react';
import { format } from 'date-fns';

const CustomerDetailModal = ({ customerId, onClose }) => {
  const { data: customerData, isLoading } = useQuery({
    queryKey: ['customer', customerId],
    queryFn: () => customerAPI.getById(customerId),
  });

  const customer = customerData?.data;

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
      maximumFractionDigits: 0,
    }).format(value);
  };

  const getStatusBadge = (status) => {
    const badges = {
      ACTIVE: 'badge-success',
      INACTIVE: 'badge-danger',
      POTENTIAL: 'badge-warning',
    };
    return badges[status] || 'badge-info';
  };

  const getPriorityBadge = (priority) => {
    const badges = {
      HIGH: 'badge-danger',
      MEDIUM: 'badge-warning',
      LOW: 'badge-info',
    };
    return badges[priority] || 'badge-info';
  };

  if (isLoading) {
    return (
      <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div className="bg-white rounded-lg p-8">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600 mx-auto"></div>
          <p className="text-center mt-4 text-gray-600">Loading...</p>
        </div>
      </div>
    );
  }

  if (!customer) return null;

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-lg shadow-xl max-w-4xl w-full max-h-[90vh] overflow-y-auto">
        <div className="sticky top-0 bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between">
          <h2 className="text-2xl font-bold text-gray-900">Customer Details</h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-6 space-y-6">
          {/* Header */}
          <div className="flex items-start justify-between">
            <div>
              <h3 className="text-3xl font-bold text-gray-900">{customer.name}</h3>
              <p className="text-gray-600 mt-1">Tax Code: {customer.taxCode}</p>
            </div>
            <span className={`badge ${getStatusBadge(customer.status)}`}>
              {customer.status}
            </span>
          </div>

          {/* Department */}
          <div className="card bg-gray-50">
            <div className="flex items-center gap-3">
              <div
                className="w-12 h-12 rounded-full flex items-center justify-center"
                style={{ backgroundColor: customer.department?.color }}
              >
                <Building2 className="w-6 h-6 text-white" />
              </div>
              <div>
                <p className="text-sm text-gray-600">Department</p>
                <p className="text-lg font-semibold text-gray-900">
                  {customer.department?.name}
                </p>
              </div>
            </div>
          </div>

          {/* Contact Information */}
          <div>
            <h4 className="text-lg font-semibold text-gray-900 mb-4">Contact Information</h4>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                <User className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Contact Person</p>
                  <p className="font-medium text-gray-900">{customer.contactPerson}</p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                <Phone className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Phone Number</p>
                  <p className="font-medium text-gray-900">{customer.phoneNumber}</p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg md:col-span-2">
                <Mail className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Email</p>
                  <p className="font-medium text-gray-900">{customer.email}</p>
                </div>
              </div>
              <div className="md:col-span-2 p-4 bg-gray-50 rounded-lg">
                <p className="text-sm text-gray-600 mb-1">Address</p>
                <p className="font-medium text-gray-900">{customer.address}</p>
              </div>
            </div>
          </div>

          {/* Business Information */}
          <div>
            <h4 className="text-lg font-semibold text-gray-900 mb-4">Business Information</h4>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                <Briefcase className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Business Sector</p>
                  <p className="font-medium text-gray-900">{customer.businessSector}</p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                <DollarSign className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Annual Revenue</p>
                  <p className="font-medium text-gray-900">
                    {formatCurrency(customer.annualRevenue)}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-4 bg-gray-50 rounded-lg">
                <Users className="w-5 h-5 text-gray-600" />
                <div>
                  <p className="text-sm text-gray-600">Employees</p>
                  <p className="font-medium text-gray-900">{customer.employeeCount}</p>
                </div>
              </div>
            </div>
          </div>

          {/* Cross-Sell Opportunities */}
          {customer.potentialNeeds && customer.potentialNeeds.length > 0 && (
            <div>
              <h4 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                <Target className="w-5 h-5" />
                Cross-Sell Opportunities ({customer.potentialNeeds.length})
              </h4>
              <div className="space-y-3">
                {customer.potentialNeeds.map((need) => (
                  <div key={need.id} className="card bg-gray-50">
                    <div className="flex items-start justify-between">
                      <div className="flex-1">
                        <div className="flex items-center gap-2 mb-2">
                          <span className={`badge ${getPriorityBadge(need.priority)}`}>
                            {need.priority}
                          </span>
                          <span className="badge-info">{need.status}</span>
                        </div>
                        <p className="font-medium text-gray-900 mb-1">
                          {need.productService}
                        </p>
                        <p className="text-sm text-gray-600 mb-2">
                          Target: {need.targetDepartment?.name}
                        </p>
                        {need.notes && (
                          <p className="text-sm text-gray-500 italic">{need.notes}</p>
                        )}
                      </div>
                      <div className="text-right">
                        <p className="text-sm text-gray-600">Estimated Value</p>
                        <p className="font-semibold text-green-600">
                          {formatCurrency(need.estimatedValue)}
                        </p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Notes */}
          {customer.notes && (
            <div>
              <h4 className="text-lg font-semibold text-gray-900 mb-4">Notes</h4>
              <div className="card bg-gray-50">
                <p className="text-gray-700 whitespace-pre-wrap">{customer.notes}</p>
              </div>
            </div>
          )}

          {/* Metadata */}
          <div className="text-sm text-gray-500 border-t border-gray-200 pt-4">
            <p>Created: {format(new Date(customer.createdAt), 'PPpp')}</p>
            <p>Last Updated: {format(new Date(customer.updatedAt), 'PPpp')}</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default CustomerDetailModal;
