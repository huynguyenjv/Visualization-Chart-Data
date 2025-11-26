import { useState, useEffect } from 'react';
import { useMutation } from '@tanstack/react-query';
import { customerAPI } from '../../api/client';
import { X, Save } from 'lucide-react';

const CustomerModal = ({ customer, departments, onClose, onSuccess }) => {
  const [formData, setFormData] = useState({
    name: '',
    taxCode: '',
    address: '',
    contactPerson: '',
    phoneNumber: '',
    email: '',
    businessSector: '',
    annualRevenue: '',
    employeeCount: '',
    departmentId: '',
    status: 'ACTIVE',
    notes: '',
  });

  const [errors, setErrors] = useState({});

  useEffect(() => {
    if (customer) {
      setFormData({
        name: customer.name || '',
        taxCode: customer.taxCode || '',
        address: customer.address || '',
        contactPerson: customer.contactPerson || '',
        phoneNumber: customer.phoneNumber || '',
        email: customer.email || '',
        businessSector: customer.businessSector || '',
        annualRevenue: customer.annualRevenue || '',
        employeeCount: customer.employeeCount || '',
        departmentId: customer.department?.id || '',
        status: customer.status || 'ACTIVE',
        notes: customer.notes || '',
      });
    }
  }, [customer]);

  const mutation = useMutation({
    mutationFn: (data) => {
      if (customer) {
        return customerAPI.update(customer.id, data);
      }
      return customerAPI.create(data);
    },
    onSuccess: () => {
      onSuccess();
    },
    onError: (error) => {
      if (error.validationErrors) {
        setErrors(error.validationErrors);
      }
    },
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    setErrors({});
    mutation.mutate(formData);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full max-h-[90vh] overflow-y-auto">
        <div className="sticky top-0 bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between">
          <h2 className="text-2xl font-bold text-gray-900">
            {customer ? 'Edit Customer' : 'Add New Customer'}
          </h2>
          <button
            onClick={onClose}
            className="p-2 hover:bg-gray-100 rounded-lg transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="md:col-span-2">
              <label htmlFor="name" className="label">
                Customer Name *
              </label>
              <input
                type="text"
                id="name"
                name="name"
                value={formData.name}
                onChange={handleChange}
                className="input"
                required
              />
              {errors.name && <p className="text-red-600 text-sm mt-1">{errors.name}</p>}
            </div>

            <div>
              <label htmlFor="taxCode" className="label">
                Tax Code *
              </label>
              <input
                type="text"
                id="taxCode"
                name="taxCode"
                value={formData.taxCode}
                onChange={handleChange}
                className="input"
                required
              />
              {errors.taxCode && <p className="text-red-600 text-sm mt-1">{errors.taxCode}</p>}
            </div>

            <div>
              <label htmlFor="departmentId" className="label">
                Department *
              </label>
              <select
                id="departmentId"
                name="departmentId"
                value={formData.departmentId}
                onChange={handleChange}
                className="input"
                required
              >
                <option value="">Select Department</option>
                {departments.map((dept) => (
                  <option key={dept.id} value={dept.id}>
                    {dept.name}
                  </option>
                ))}
              </select>
              {errors.departmentId && (
                <p className="text-red-600 text-sm mt-1">{errors.departmentId}</p>
              )}
            </div>

            <div className="md:col-span-2">
              <label htmlFor="address" className="label">
                Address *
              </label>
              <input
                type="text"
                id="address"
                name="address"
                value={formData.address}
                onChange={handleChange}
                className="input"
                required
              />
            </div>

            <div>
              <label htmlFor="contactPerson" className="label">
                Contact Person *
              </label>
              <input
                type="text"
                id="contactPerson"
                name="contactPerson"
                value={formData.contactPerson}
                onChange={handleChange}
                className="input"
                required
              />
            </div>

            <div>
              <label htmlFor="phoneNumber" className="label">
                Phone Number *
              </label>
              <input
                type="tel"
                id="phoneNumber"
                name="phoneNumber"
                value={formData.phoneNumber}
                onChange={handleChange}
                className="input"
                required
              />
            </div>

            <div>
              <label htmlFor="email" className="label">
                Email *
              </label>
              <input
                type="email"
                id="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                className="input"
                required
              />
            </div>

            <div>
              <label htmlFor="businessSector" className="label">
                Business Sector *
              </label>
              <input
                type="text"
                id="businessSector"
                name="businessSector"
                value={formData.businessSector}
                onChange={handleChange}
                className="input"
                required
              />
            </div>

            <div>
              <label htmlFor="annualRevenue" className="label">
                Annual Revenue (VND) *
              </label>
              <input
                type="number"
                id="annualRevenue"
                name="annualRevenue"
                value={formData.annualRevenue}
                onChange={handleChange}
                className="input"
                required
                min="0"
              />
            </div>

            <div>
              <label htmlFor="employeeCount" className="label">
                Employee Count *
              </label>
              <input
                type="number"
                id="employeeCount"
                name="employeeCount"
                value={formData.employeeCount}
                onChange={handleChange}
                className="input"
                required
                min="1"
              />
            </div>

            <div>
              <label htmlFor="status" className="label">
                Status *
              </label>
              <select
                id="status"
                name="status"
                value={formData.status}
                onChange={handleChange}
                className="input"
                required
              >
                <option value="ACTIVE">Active</option>
                <option value="INACTIVE">Inactive</option>
                <option value="POTENTIAL">Potential</option>
              </select>
            </div>

            <div className="md:col-span-2">
              <label htmlFor="notes" className="label">
                Notes
              </label>
              <textarea
                id="notes"
                name="notes"
                value={formData.notes}
                onChange={handleChange}
                className="input"
                rows="3"
              />
            </div>
          </div>

          <div className="flex items-center justify-end gap-3 pt-4 border-t border-gray-200">
            <button
              type="button"
              onClick={onClose}
              className="btn-secondary"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={mutation.isPending}
              className="btn-primary flex items-center gap-2 disabled:opacity-50"
            >
              {mutation.isPending ? (
                <>
                  <div className="animate-spin rounded-full h-4 w-4 border-b-2 border-white"></div>
                  <span>Saving...</span>
                </>
              ) : (
                <>
                  <Save className="w-4 h-4" />
                  <span>{customer ? 'Update' : 'Create'}</span>
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CustomerModal;
