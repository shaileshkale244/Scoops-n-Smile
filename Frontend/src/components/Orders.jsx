import React, { useEffect, useState } from 'react';
import { Typography, Card, Paper, Divider, ListItemText, ListItem, List, Pagination, Box } from '@mui/material';
import { Colors } from '../styles/theme/theme';
import { useSelector, useDispatch } from 'react-redux';
import { fetchOrdersByCustomer } from '../api/api';

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const size = 10;

  const { id } = useSelector((state) => state.user);

  useEffect(() => {
    const fetchOrders = async () => {
      try {
        setLoading(true);
        const response = await fetchOrdersByCustomer(id, { page, size });
        // Handle both old and new API response format
        if (response.data.success && response.data.data) {
          setOrders(response.data.data.content);
          setTotalElements(response.data.data.totalElements);
          setTotalPages(response.data.data.totalPages);
        } else {
          setOrders(response.data);
        }
        setLoading(false);
      } catch (err) {
        setError(err.message);
        setLoading(false);
      }
    };

    fetchOrders();
  }, [page, id]);

  const handlePageChange = (event, value) => {
    setPage(value - 1);
  };

  return (
    <Paper
      elevation={3}
      sx={{
        padding: '1.5rem',
        maxWidth: { xs: '90vw', md: '70vw' },
        margin: '0 auto',
      }}
    >
      <Typography variant="h5" textAlign="left">
        My Orders
      </Typography>
      {loading && <Typography mt="1rem">Loading...</Typography>}
      {error && <Typography mt="1rem" color="error">{error}</Typography>}
      {!loading && orders.length === 0 && (
        <Typography
          mt="1rem"
          sx={{ color: Colors.grayLight }}
          variant="subtitle1"
        >
          You have no orders yet
        </Typography>
      )}
      {!loading && orders.length > 0 && (
        <div>
          {orders.map((order) => (
            <Card key={order.id} sx={{ margin: '1rem 0', padding: '1rem' }}>
              <Typography variant="h6">Order #{order.id}</Typography>
              <Typography variant="body2" sx={{ color: Colors.grayDark }}> Date: {order.orderDate}
              </Typography>
              <Typography variant="body2" sx={{ color: Colors.grayDark }}>
                Status: {order.status}
              </Typography>

              <Divider sx={{ margin: '1rem 0' }} />
            </Card>
          ))}
          {totalPages > 1 && (
            <Box sx={{ display: 'flex', justifyContent: 'center', mt: '2rem' }}>
              <Pagination
                count={totalPages}
                page={page + 1}
                onChange={handlePageChange}
                color="primary"
                variant="outlined"
                shape="rounded"
                showFirstButton
                showLastButton
                boundaryCount={1}
                siblingCount={1}
              />
            </Box>
          )}
        </div>
      )}
    </Paper>
  );
};

export default Orders;