import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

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

// Helper to get auth headers for direct axios calls (if needed)
export const authHeaders = () => {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
};

// Product APIs
export const fetchProducts = (params = {}) => api.get('/products', { params });
export const fetchProductById = (productId) => api.get(`/products/${productId}`);
export const createProduct = (product) => api.post('/products', product);
export const updateProduct = (product) => api.put(`/products/${product.id}`, product);
export const deleteProduct = (productId) => api.delete(`/products/${productId}`);

// Customer APIs
export const fetchCustomers = (params = {}) => api.get('/customers', { params });
export const fetchCustomerById = (customerId) => api.get(`/customers/${customerId}`);
export const fetchCustomerByEmail = (email) => api.get(`/customers/email/${email}`);
export const registerCustomer = (customerData) => api.post('/customers/register', customerData);
export const updateCustomer = (customerId, customerData) => api.put(`/customers/${customerId}`, customerData);
export const deleteCustomer = (customerId) => api.delete(`/customers/${customerId}`);

// Order APIs
export const fetchOrders = (params = {}) => api.get('/orders', { params });
export const fetchOrdersByStatus = (status, params = {}) => api.get(`/orders/status/${status}`, { params });
export const fetchOrdersByCustomer = (customerId, params = {}) => api.get(`/orders/customer/${customerId}`, { params });
export const fetchOrderById = (orderId) => api.get(`/orders/${orderId}`);
export const createOrder = (orderData) => api.post('/orders', orderData);
export const updateOrderStatus = (orderId, status) => api.put(`/orders/${orderId}`, { status });
export const deleteOrder = (orderId) => api.delete(`/orders/${orderId}`);

// Auth APIs
export const authenticate = (credentials) => api.post('/auth/login', credentials);

// Delivery Person APIs
export const fetchDeliveryPersons = (params = {}) => api.get('/delivery-persons', { params });
export const createDeliveryPerson = (deliveryPerson) => api.post('/delivery-persons', deliveryPerson);
export const updateDeliveryPerson = (deliveryPerson) => api.put(`/delivery-persons/${deliveryPerson.id}`, deliveryPerson);
export const deleteDeliveryPerson = (deliveryPersonId) => api.delete(`/delivery-persons/${deliveryPersonId}`);

// Delivery APIs
export const fetchDeliveries = (params = {}) => api.get('/deliveries', { params });
export const fetchDeliveriesByDeliveryPerson = (deliveryPersonId, params = {}) => api.get(`/deliveries/delivery-person/${deliveryPersonId}`, { params });
export const fetchDeliveryById = (deliveryId) => api.get(`/deliveries/${deliveryId}`);
export const assignDeliveryPerson = (deliveryData) => api.post('/deliveries/assign', deliveryData);
export const verifyDeliveryOtp = (deliveryId, otp) => api.post(`/deliveries/${deliveryId}/verify-otp`, { otp });
export const updateDeliveryStatus = (deliveryId, status) => api.put(`/deliveries/${deliveryId}/status`, { status });

// OTP APIs
export const requestOtp = (email, type) => api.post('/otps/request', { email, type });
export const verifyOtp = (email, otpCode, type) => api.post('/otps/verify', { email, otpCode, type });

// Bill APIs
export const fetchBills = (params = {}) => api.get('/bills', { params });
export const fetchBillById = (billId) => api.get(`/bills/${billId}`);
export const createBill = (billData) => api.post('/bills', billData);
export const updateBill = (billId, billData) => api.put(`/bills/${billId}`, billData);
export const deleteBill = (billId) => api.delete(`/bills/${billId}`);

// Order Item APIs
export const fetchOrderItems = (params = {}) => api.get('/order-items', { params });
export const fetchOrderItemsByOrder = (orderId, params = {}) => api.get(`/order-items/order/${orderId}`, { params });
export const createOrderItem = (orderItem) => api.post('/order-items', orderItem);
export const updateOrderItem = (orderItemId, orderItem) => api.put(`/order-items/${orderItemId}`, orderItem);
export const deleteOrderItem = (orderItemId) => api.delete(`/order-items/${orderItemId}`);

// Admin APIs
export const fetchAdmins = (params = {}) => api.get('/admin', { params });
export const fetchAdminById = (adminId) => api.get(`/admin/${adminId}`);
export const createAdmin = (adminData) => api.post('/admin', adminData);
export const updateAdmin = (adminId, adminData) => api.put(`/admin/${adminId}`, adminData);
export const deleteAdmin = (adminId) => api.delete(`/admin/${adminId}`);

// Payment APIs
export const createPaymentOrder = (amount, currency) => api.post('/payments/create-order', { amount, currency });
export const verifyPayment = (paymentData) => api.post('/payments/verify', paymentData);

export default api;