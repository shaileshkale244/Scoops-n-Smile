import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/v1';
const token = localStorage.getItem('token');

const authHeaders = () => ({
    headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
    }
});

// Product APIs
export const fetchProducts = (params = {}) =>
    axios.get(`${API_BASE_URL}/products`, { params });

export const fetchProductById = (id) =>
    axios.get(`${API_BASE_URL}/products/${id}`);

export const createProduct = (product) =>
    axios.post(`${API_BASE_URL}/products`, product, authHeaders());

export const updateProduct = (product) =>
    axios.put(`${API_BASE_URL}/products/${product.id}`, product, authHeaders());

export const deleteProduct = (productId) =>
    axios.delete(`${API_BASE_URL}/products/${productId}`, authHeaders());

// Delivery Person APIs
export const fetchDeliveryPersons = (params = {}) =>
    axios.get(`${API_BASE_URL}/delivery_person`, { params, ...authHeaders() });

export const createDeliveryPerson = (deliveryPerson) =>
    axios.post(`${API_BASE_URL}/delivery_person`, deliveryPerson, authHeaders());

export const updateDeliveryPerson = (deliveryPerson) =>
    axios.put(`${API_BASE_URL}/delivery_person/${deliveryPerson.id}`, deliveryPerson, authHeaders());

export const deleteDeliveryPerson = (deliveryPersonId) =>
    axios.delete(`${API_BASE_URL}/delivery_person/${deliveryPersonId}`, authHeaders());

// Order APIs
export const fetchOrders = (params = {}) =>
    axios.get(`${API_BASE_URL}/orders`, { params, ...authHeaders() });

export const fetchOrderById = (id) =>
    axios.get(`${API_BASE_URL}/orders/${id}`, authHeaders());

export const fetchOrdersByCustomer = (customerId, params = {}) =>
    axios.get(`${API_BASE_URL}/orders/customer/${customerId}`, { params, ...authHeaders() });

export const updateOrderStatus = (orderId, status) =>
    axios.put(`${API_BASE_URL}/orders/${orderId}/status`, { status }, authHeaders());

// Cart APIs
export const createOrder = (orderRequest) =>
    axios.post(`${API_BASE_URL}/orders`, orderRequest, authHeaders());

// Payment APIs
export const createPaymentOrder = (paymentDto) =>
    axios.post(`${API_BASE_URL}/payments/create-order`, paymentDto, authHeaders());

export const verifyPayment = (paymentDto) =>
    axios.post(`${API_BASE_URL}/payments/success`, paymentDto, authHeaders());

// Bill APIs
export const fetchBills = (params = {}) =>
    axios.get(`${API_BASE_URL}/bills`, { params, ...authHeaders() });

export const fetchBillById = (id) =>
    axios.get(`${API_BASE_URL}/bills/${id}`, authHeaders());

export const fetchBillByOrderId = (orderId) =>
    axios.get(`${API_BASE_URL}/bills/order/${orderId}`, authHeaders());

export const createBill = (billDto) =>
    axios.post(`${API_BASE_URL}/bills`, billDto, authHeaders());

export const updateBillPaymentStatus = (id, status) =>
    axios.put(`${API_BASE_URL}/bills/${id}/payment-status`, null, { params: { status }, ...authHeaders() });

// Delivery APIs
export const fetchDeliveries = (params = {}) =>
    axios.get(`${API_BASE_URL}/deliveries`, { params, ...authHeaders() });

export const fetchDeliveryById = (id) =>
    axios.get(`${API_BASE_URL}/deliveries/${id}`, authHeaders());

export const fetchDeliveryByOrderId = (orderId) =>
    axios.get(`${API_BASE_URL}/deliveries/order/${orderId}`, authHeaders());

export const createDelivery = (deliveryDto) =>
    axios.post(`${API_BASE_URL}/deliveries`, deliveryDto, authHeaders());

export const updateDelivery = (id, deliveryDto) =>
    axios.put(`${API_BASE_URL}/deliveries/${id}`, deliveryDto, authHeaders());

export const deleteDelivery = (id) =>
    axios.delete(`${API_BASE_URL}/deliveries/${id}`, authHeaders());

export const assignDeliveryPerson = (orderId, deliveryPersonId) =>
    axios.post(`${API_BASE_URL}/deliveries/${orderId}/assign-delivery-person/${deliveryPersonId}`, {}, authHeaders());

export const verifyOtp = (orderId, otpCode) =>
    axios.post(`${API_BASE_URL}/deliveries/${orderId}/verify-otp`, null, { params: { otpCode }, ...authHeaders() });

export const fetchDeliveriesByDeliveryPerson = (deliveryPersonId, params = {}) =>
    axios.get(`${API_BASE_URL}/deliveries/delivery-person/${deliveryPersonId}`, { params, ...authHeaders() });

// Order Item APIs
export const fetchOrderItems = (params = {}) =>
    axios.get(`${API_BASE_URL}/order-items`, { params, ...authHeaders() });

export const fetchOrderItemById = (id) =>
    axios.get(`${API_BASE_URL}/order-items/${id}`, authHeaders());

export const fetchOrderItemsByOrder = (orderId, params = {}) =>
    axios.get(`${API_BASE_URL}/order-items/order/${orderId}`, { params, ...authHeaders() });

export const createOrderItem = (orderItemDto) =>
    axios.post(`${API_BASE_URL}/order-items`, orderItemDto, authHeaders());

export const updateOrderItem = (id, orderItemDto) =>
    axios.put(`${API_BASE_URL}/order-items/${id}`, orderItemDto, authHeaders());

export const deleteOrderItem = (id) =>
    axios.delete(`${API_BASE_URL}/order-items/${id}`, authHeaders());

// OTP APIs
export const createOtp = (otpDto) =>
    axios.post(`${API_BASE_URL}/otps`, otpDto, authHeaders());

export const fetchOtpById = (id) =>
    axios.get(`${API_BASE_URL}/otps/${id}`, authHeaders());

export const fetchOtpByOrderId = (orderId) =>
    axios.get(`${API_BASE_URL}/otps/order/${orderId}`, authHeaders());

export const verifyOtpApi = (orderId, otpCode) =>
    axios.post(`${API_BASE_URL}/otps/${orderId}/verify`, null, { params: { otpCode }, ...authHeaders() });

// Admin APIs
export const createAdmin = (adminDto) =>
    axios.post(`${API_BASE_URL}/admin`, adminDto, authHeaders());

// Customer APIs (Register)
export const registerCustomer = (customerDto) =>
    axios.post(`${API_BASE_URL}/customers/register`, customerDto);
