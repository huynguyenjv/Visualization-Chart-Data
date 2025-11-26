import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor to handle errors
apiClient.interceptors.response.use(
  (response) => response.data, // Return only data
  (error) => {
    if (error.response?.status === 401) {
      // Unauthorized - clear token and redirect to login
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error.response?.data || error);
  }
);

// Auth API
export const authAPI = {
  login: (credentials) => apiClient.post('/auth/login', credentials),
  register: (userData) => apiClient.post('/auth/register', userData),
  getCurrentUser: () => apiClient.get('/auth/me'),
};

// Department API
export const departmentAPI = {
  getAll: () => apiClient.get('/departments'),
  getById: (id) => apiClient.get(`/departments/${id}`),
  create: (data) => apiClient.post('/departments', data),
  update: (id, data) => apiClient.put(`/departments/${id}`, data),
  delete: (id) => apiClient.delete(`/departments/${id}`),
  getStatistics: () => apiClient.get('/departments/statistics'),
  getCustomers: (id, page = 0, size = 20) =>
    apiClient.get(`/departments/${id}/customers`, { params: { page, size } }),
};

// Customer API
export const customerAPI = {
  getAll: (page = 0, size = 20, sort = 'name,asc') =>
    apiClient.get('/customers', { params: { page, size, sort } }),
  
  search: (params) => apiClient.get('/customers/search', { params }),
  
  getById: (id) => apiClient.get(`/customers/${id}`),
  
  create: (data) => apiClient.post('/customers', data),
  
  update: (id, data) => apiClient.put(`/customers/${id}`, data),
  
  delete: (id) => apiClient.delete(`/customers/${id}`),
  
  getPotentialNeeds: (id) => apiClient.get(`/customers/${id}/potential-needs`),
};

// Potential Need API
export const potentialNeedAPI = {
  getAll: (page = 0, size = 20) =>
    apiClient.get('/potential-needs', { params: { page, size } }),
  
  getById: (id) => apiClient.get(`/potential-needs/${id}`),
  
  create: (data) => apiClient.post('/potential-needs', data),
  
  update: (id, data) => apiClient.put(`/potential-needs/${id}`, data),
  
  delete: (id) => apiClient.delete(`/potential-needs/${id}`),
};

// CSV API
export const csvAPI = {
  downloadTemplate: () =>
    apiClient.get('/csv/template', { responseType: 'blob' }),
  
  upload: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return apiClient.post('/csv/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    });
  },
  
  getUploadHistory: (page = 0, size = 20) =>
    apiClient.get('/csv/upload-history', { params: { page, size } }),
};

// Network API
export const networkAPI = {
  getDiagramData: (departmentId = null) => {
    const params = departmentId ? { departmentId } : {};
    return apiClient.get('/network/diagram-data', { params });
  },
};

export default apiClient;
