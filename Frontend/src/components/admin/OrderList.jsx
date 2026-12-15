import React, { useState, useEffect } from 'react';
import { List, ListItem, ListItemText, Button, TextField, Alert, Box, Snackbar } from '@mui/material';
import { fetchOrders, assignDeliveryPerson } from '../../api/api';

const OrderList = () => {
    const [orders, setOrders] = useState([]);
    const [deliveryPersonID, setDeliveryPersonID] = useState({});
    const [error, setError] = useState(null);
    const [loading, setLoading] = useState(false);
    const [success, setSuccess] = useState(false);

    useEffect(() => {
        const fetchData = async () => {
            try {
                const result = await fetchOrders();
                // Handle new paginated API response
                if (result.data.success && result.data.data && result.data.data.content) {
                    setOrders(result.data.data.content);
                } else {
                    setOrders(result.data);
                }
            } catch (err) {
                setError('Error fetching orders');
            }
        };
        fetchData();
    }, []);

    const handleChange = (e, id) => {
        setDeliveryPersonID({ ...deliveryPersonID, [id]: e.target.value });
    };

    const handleAssignDeliveryPerson = async (orderId) => {
        const deliveryPersonIdValue = deliveryPersonID[orderId];
        if (!deliveryPersonIdValue) {
            setError('Please enter a Delivery Person ID');
            return;
        }

        setLoading(true);
        setError(null);

        try {
            await assignDeliveryPerson({ orderId: Number(orderId), deliveryPersonId: Number(deliveryPersonIdValue) });
            setSuccess(true);
        } catch (err) {
            console.error("API Error:", err);
            setError(err.response?.data?.message || 'Error assigning delivery person');
        } finally {
            setLoading(false);
        }
    };

    return (
        <Box>
            {error && (
                <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
                    {error}
                </Alert>
            )}
            <Snackbar
                open={success}
                autoHideDuration={6000}
                onClose={() => setSuccess(false)}
                message="Delivery person assigned successfully!"
            />
            <List>
                {orders.map(order => (
                    <ListItem key={order.id}>
                        <ListItemText primary={`Order ${order.id}`} secondary={`Status: ${order.status}`} />

                        <TextField
                            label="Enter DeliveryPersonID"
                            variant="outlined"
                            value={deliveryPersonID[order.id] || ''}
                            onChange={(e) => handleChange(e, order.id)}
                            sx={{ marginRight: '1rem', minWidth: 200 }}
                        />
                        <Button
                            variant="contained"
                            color="primary"
                            onClick={() => handleAssignDeliveryPerson(order.id)}
                            disabled={loading}
                        >
                            Assign Delivery Person
                        </Button>
                    </ListItem>
                ))}
            </List>
        </Box>
    );
};

export default OrderList;