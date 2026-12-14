import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid - clear localStorage and redirect to login
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// Product APIs
export const fetchProducts = () => api.get('/products');
export const createProduct = (product) => api.post('/products', product);
export const updateProduct = (product) => api.put(`/products/${product.id}`, product);
export const deleteProduct = (productId) => api.delete(`/products/${productId}`);

// Delivery Person APIs
export const fetchDeliveryPersons = () => api.get('/delivery_person');
export const createDeliveryPerson = (deliveryPerson) => api.post('/delivery_person', deliveryPerson);
export const updateDeliveryPerson = (deliveryPerson) => api.put(`/delivery_person/${deliveryPerson.id}`, deliveryPerson);
export const deleteDeliveryPerson = (deliveryPersonId) => api.delete(`/delivery_person/${deliveryPersonId}`);

// Order APIs
export const fetchOrders = () => api.get('/orders');
export const updateOrderStatus = (orderId, status) => api.put(`/orders/${orderId}/status`, { status });

// Payment APIs
export const createPaymentOrder = (amount, currency) => api.post('/payments/create-order', { amount, currency });

export default api;