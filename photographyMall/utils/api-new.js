/**
 * api.js - Unified API Client
 * Handles all HTTP requests to backend with automatic Bearer token injection
 * Supports photo booking platform APIs
 */

const API_BASE_URL = 'http://localhost:8000';

/**
 * Make HTTP request with automatic token injection
 * @param {string} method HTTP method
 * @param {string} url API endpoint
 * @param {object} data Request data (for POST/PUT)
 * @returns {Promise<object>} API response
 */
async function request(method, url, data = null) {
  const options = {
    method,
    headers: {
      'Content-Type': 'application/json',
    },
  };

  // Add Bearer token if available
  const token = wx.getStorageSync('auth_token');
  if (token) {
    options.headers['Authorization'] = `Bearer ${token}`;
  }

  if (data && ['POST', 'PUT'].includes(method)) {
    options.body = JSON.stringify(data);
  }

  try {
    const response = await fetch(`${API_BASE_URL}${url}`, options);
    const result = await response.json();

    // Handle 401 unauthorized - clear token and redirect to login
    if (response.status === 401) {
      wx.removeStorageSync('auth_token');
      wx.removeStorageSync('auth_user');
      wx.navigateTo({ url: '/pages/login/index' });
    }

    return result;
  } catch (error) {
    console.error('API request error:', error);
    throw error;
  }
}

/**
 * Shorthand request methods
 */
const get = (url) => request('GET', url);
const post = (url, data) => request('POST', url, data);
const put = (url, data) => request('PUT', url, data);
const del = (url) => request('DELETE', url);

/**
 * API Export - Grouped by domain
 */
const api = {
  /**
   * Authentication APIs
   */
  auth: {
    login: (data) => post('/auth/login', data),
    profile: () => get('/auth/profile'),
  },

  /**
   * Category APIs
   */
  category: {
    list: (params = {}) => {
      const query = new URLSearchParams(params).toString();
      return get(`/categories${query ? '?' + query : ''}`);
    },
  },

  /**
   * Service APIs
   */
  service: {
    list: (params = {}) => {
      const query = new URLSearchParams(params).toString();
      return get(`/services${query ? '?' + query : ''}`);
    },
    detail: (id) => get(`/services/${id}`),
  },

  /**
   * Appointment APIs
   */
  appointment: {
    create: (data) => post('/appointments', data),
    
    list: (params = {}) => {
      const query = new URLSearchParams(params).toString();
      return get(`/appointments${query ? '?' + query : ''}`);
    },
    
    detail: (id) => get(`/appointments/${id}`),
    
    update: (id, data) => put(`/appointments/${id}`, data),
    
    cancel: (id, data) => put(`/appointments/${id}/cancel`, data),
  },

  /**
   * Admin APIs - Service Management
   */
  admin: {
    service: {
      list: (params = {}) => {
        const query = new URLSearchParams(params).toString();
        return get(`/admin/services${query ? '?' + query : ''}`);
      },
      
      create: (data) => post('/admin/services', data),
      
      update: (id, data) => put(`/admin/services/${id}`, data),
      
      delete: (id) => del(`/admin/services/${id}`),
    },

    /**
     * Admin APIs - Appointment Management
     */
    appointment: {
      list: (params = {}) => {
        const query = new URLSearchParams(params).toString();
        return get(`/admin/appointments${query ? '?' + query : ''}`);
      },
      
      confirm: (id) => put(`/admin/appointments/${id}/confirm`, {}),
      
      complete: (id) => put(`/admin/appointments/${id}/complete`, {}),
      
      cancel: (id, data) => put(`/admin/appointments/${id}/cancel`, data),
      
      stats: () => get('/admin/appointments/stats'),
    },
  },
};

export default api;
