import React, { useState, useEffect } from 'react';
import ProductForm from '../../components/admin/ProductForm';
import { fetchProducts, deleteProduct } from '../../api/api.js';
import { List, ListItem, ListItemText, Button, Container, Pagination, Box } from '@mui/material';

const Products = () => {
    const [products, setProducts] = useState([]);
    const [selectedProduct, setSelectedProduct] = useState(null);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const size = 10;

    useEffect(() => {
        refreshProducts();
    }, [page]);

    const refreshProducts = async () => {
        const result = await fetchProducts({ page, size });
        // Handle new paginated API response
        if (result.data.success && result.data.data && result.data.data.content) {
            setProducts(result.data.data.content);
            setTotalPages(result.data.data.totalPages);
            setTotalElements(result.data.data.totalElements);
        } else {
            setProducts(result.data);
        }
    };

    const handleDelete = async (productId) => {
        await deleteProduct(productId);
        refreshProducts();
    };

    const handleEdit = (product) => {
        setSelectedProduct(product);
    };

    const handlePageChange = (event, value) => {
        setPage(value - 1);
    };

    return (
        <Container>
            <h2>Manage Products</h2>
            <ProductForm selectedProduct={selectedProduct} refreshProducts={refreshProducts} />
            <List>
                {products.map(product => (
                    <ListItem key={product.id}>
                        <ListItemText primary={product.name} secondary={`Price: ${product.price}`} />
                        <Button variant="contained" color="success" onClick={() => handleEdit(product)}>
                            Edit
                        </Button>
                        <Button variant="contained" color="error" onClick={() => handleDelete(product.id)}>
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
        </Container>
    );
};

export default Products;
