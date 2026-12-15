import React, { useEffect, useState } from 'react'
import { Card, CardContent, Typography, TextField, Button, Box, Alert, CircularProgress } from '@mui/material';
import { useSelector } from 'react-redux';
import { fetchDeliveriesByDeliveryPerson, verifyDeliveryOtp } from '../api/api';

const DeliveriesList = () => {
    const [deliveries, setDeliveries] = useState([]);
    const [otp, setOtp] = useState({});
    const [verificationStatus, setVerificationStatus] = useState({});
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const { id } = useSelector((state) => state.user);

    useEffect(() => {
        const fetchDeliveries = async () => {
            try {
                const response = await fetchDeliveriesByDeliveryPerson(id);
                // Handle new paginated API response
                if (response.data.success && response.data.data && response.data.data.content) {
                    setDeliveries(response.data.data.content);
                } else if (response.data.success && response.data.data) {
                    setDeliveries(response.data.data);
                } else {
                    setDeliveries(response.data);
                }
                setLoading(false);
            } catch (err) {
                setError(err.message);
                setLoading(false);
            }
        };

        fetchDeliveries();
    }, [id]);

    const handleOtpChange = (e, deliveryId) => {
        setOtp({ ...otp, [deliveryId]: e.target.value });
    };

    const handleVerifyOtp = async (deliveryId, orderId) => {
        const otpcode = otp[deliveryId];
        if (!otpcode) {
            setVerificationStatus((prev) => ({
                ...prev,
                [deliveryId]: 'Please enter OTP',
            }));
            return;
        }

        try {
            const response = await verifyDeliveryOtp(deliveryId, otpcode);

            if (response.data.success) {
                setVerificationStatus((prev) => ({
                    ...prev,
                    [deliveryId]: 'Verified',
                }));
            } else {
                setVerificationStatus((prev) => ({
                    ...prev,
                    [deliveryId]: response.data.message || 'Invalid OTP',
                }));
            }
        } catch (err) {
            setError(err.message);
            setVerificationStatus((prev) => ({
                ...prev,
                [deliveryId]: 'Error verifying OTP',
            }));
        }
    };

    if (loading) {
        return (
            <Box sx={{ display: 'flex', justifyContent: 'center', padding: '2rem' }}>
                <CircularProgress />
            </Box>
        );
    }

    return (
        <Box sx={{ padding: '2rem' }}>
            {error && (
                <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>
                    {error}
                </Alert>
            )}
            {deliveries.length === 0 && (
                <Typography variant="h6" sx={{ textAlign: 'center', py: 4 }}>
                    No deliveries assigned yet
                </Typography>
            )}
            {deliveries.map((delivery) => (
                <Card key={delivery.id} sx={{ marginBottom: '1rem' }}>
                    <CardContent>
                        <Typography variant="h6">Delivery ID: {delivery.id}</Typography>
                        <Typography variant="body1">Order ID: {delivery.orderId}</Typography>
                        <Typography variant="body2">Delivery Date: {delivery.deliveryDate}</Typography>
                        <Typography variant="body2">Delivery Status: {delivery.status}</Typography>

                        <Box sx={{ marginTop: '1rem' }}>
                            <TextField
                                label="Enter OTP"
                                variant="outlined"
                                value={otp[delivery.id] || ''}
                                onChange={(e) => handleOtpChange(e, delivery.id)}
                                sx={{ marginRight: '1rem' }}
                                disabled={verificationStatus[delivery.id] === 'Verified'}
                            />
                            <Button
                                variant="contained"
                                color="primary"
                                onClick={() => handleVerifyOtp(delivery.id, delivery.orderId)}
                                disabled={verificationStatus[delivery.id] === 'Verified'}
                            >
                                Verify OTP
                            </Button>
                        </Box>

                        {verificationStatus[delivery.id] && (
                            <Typography variant="body2" color={verificationStatus[delivery.id] === 'Verified' ? 'success' : 'error'} sx={{ marginTop: '0.5rem' }}>
                                {verificationStatus[delivery.id]}
                            </Typography>
                        )}
                    </CardContent>
                </Card>
            ))}
        </Box>
    );
};

export default DeliveriesList;
