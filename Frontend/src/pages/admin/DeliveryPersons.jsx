import React, { useState, useEffect } from 'react';
import DeliveryPersonForm from '../../components/admin/DeliveryPersonForm';
import { fetchDeliveryPersons, deleteDeliveryPerson } from '../../api/api.js';
import { List, ListItem, ListItemText, Button, Container, CircularProgress, Pagination, Box } from '@mui/material';

const DeliveryPersons = () => {
    const [deliveryPersons, setDeliveryPersons] = useState([]);
    const [selectedDeliveryPerson, setSelectedDeliveryPerson] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState(null);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const size = 10;

    useEffect(() => {
        refreshDeliveryPersons();
    }, [page]);

    const refreshDeliveryPersons = async () => {
        setLoading(true);
        setError(null);
        try {
            const result = await fetchDeliveryPersons({ page, size });
            // Handle new paginated API response
            if (result.data.success && result.data.data && result.data.data.content) {
                setDeliveryPersons(result.data.data.content);
                setTotalPages(result.data.data.totalPages);
                setTotalElements(result.data.data.totalElements);
            } else {
                setDeliveryPersons(result.data);
            }

        } catch (err) {
            setError('Failed to load delivery persons.');
        } finally {
            setLoading(false);
        }
    };

    const handleDelete = async (deliveryPersonId) => {
        setLoading(true);
        setError(null);
        try {
            await deleteDeliveryPerson(deliveryPersonId);
            refreshDeliveryPersons();
        } catch (err) {
            setError('Failed to delete delivery person.');
        } finally {
            setLoading(false);
        }
    };

    const handleEdit = (deliveryPerson) => {
        setSelectedDeliveryPerson(deliveryPerson);
    };

    const handlePageChange = (event, value) => {
        setPage(value - 1);
    };

    return (
        <Container>
            <h2>Manage Delivery Persons</h2>
            <DeliveryPersonForm
                selectedDeliveryPerson={selectedDeliveryPerson}
                refreshDeliveryPersons={refreshDeliveryPersons}
                clearSelection={() => setSelectedDeliveryPerson(null)}  // Clears the form after edit
            />
            {loading ? (
                <CircularProgress />
            ) : error ? (
                <p>{error}</p>
            ) : (
                <>
                    <List>
                        {deliveryPersons.map((deliveryPerson) => (
                            <ListItem key={deliveryPerson.id}>
                                <ListItemText
                                    primary={deliveryPerson.name}
                                    secondary={`Phone: ${deliveryPerson.phone}`}
                                />
                                <Button
                                    variant="contained"
                                    color="success"
                                    onClick={() => handleEdit(deliveryPerson)}
                                    style={{ marginRight: '10px' }}
                                >
                                    Edit
                                </Button>
                                <Button
                                    variant="contained"
                                    color="error"
                                    onClick={() => handleDelete(deliveryPerson.id)}
                                >
                                    Delete
                                </Button>
                            </ListItem>
                        ))}
                    </List>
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
                </>
            )}
        </Container>
    );
};

export default DeliveryPersons;
