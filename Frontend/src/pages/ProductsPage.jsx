import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import {
  Typography,
  Box,
  Button,
  ButtonGroup,
  MenuItem,
  FormControl,
  InputLabel,
  Select,
  Pagination,
  Grid,
} from '@mui/material';
import Products from '../components/Products';
import {
  filterProducts,
  sortProducts,
  setSortingOption,
  getProducts,
  setPagination,
} from '../features/products/ProductsSlice';
import { PageContainer } from '../styles/page/containers';

const sortingOptions = [
  'Top Rated',
  'Price (High to Low)',
  'Price (Low to High)',
];

const filterOptions = ['All', 'Chocolate', 'Vanilla', 'Strawberry', 'Mango', 'Butterscotch'];

const ProductsPage = () => {
  const dispatch = useDispatch();
  const { filteredProducts, sortingOption, page, size, totalPages, totalElements } = useSelector(
    (state) => state.products
  );
  const [currentPage, setCurrentPage] = useState(page);
  const [sortingValue, setSortingValue] = useState(sortingOption || 'Top Rated');

  useEffect(() => {
    dispatch(getProducts({ page: currentPage, size }));
  }, [currentPage, size, dispatch]);

  useEffect(() => {
    dispatch(setSortingOption(sortingValue));
    dispatch(sortProducts());
  }, [sortingValue, dispatch]);

  const handlePageChange = (event, value) => {
    setCurrentPage(value - 1);
    dispatch(setPagination({ page: value - 1 }));
  };

  const handleSortChange = (event) => {
    setSortingValue(event.target.value);
  };

  const handleFilterChange = (filter) => {
    dispatch(filterProducts(filter));
  };

  return (
    <PageContainer>
      <Typography variant="h4" sx={{ textAlign: "center", mb: "2rem" }}>
        Our Flavors
      </Typography>

      <Box
        sx={{
          display: 'flex',
          justifyContent: 'center',
          alignItems: 'center',
          flexDirection: { md: 'row', xs: 'column' },
          flexWrap: 'wrap',
          gap: '1rem',
          mb: '2rem',
        }}
      >
        <ButtonGroup color="primary" aria-label="filter button group" size="small">
          {filterOptions.map((filter, index) => (
            <Button
              variant="outlined"
              key={index}
              onClick={() => handleFilterChange(filter === 'All' ? 'all' : filter.toLowerCase())}
              aria-label={filter}
            >
              {filter}
            </Button>
          ))}
        </ButtonGroup>

        <FormControl sx={{ width: '13rem', minWidth: '150px' }} size="small">
          <InputLabel id="sort-label">Sort By</InputLabel>
          <Select
            labelId="sort-label"
            value={sortingValue}
            label="Sort By"
            displayEmpty
            onChange={handleSortChange}
          >
            {sortingOptions.map((item) => (
              <MenuItem value={item} key={item}>{item}</MenuItem>
            ))}
          </Select>
        </FormControl>
      </Box>

      <Products />

      {totalPages > 1 && (
        <Box sx={{ display: 'flex', justifyContent: 'center', mt: '2rem' }}>
          <Pagination
            count={totalPages}
            page={currentPage + 1}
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

      {totalElements > 0 && (
        <Typography variant="body2" color="text.secondary" sx={{ textAlign: 'center', mt: '1rem' }}>
          Showing {currentPage * size + 1} - {Math.min((currentPage + 1) * size, totalElements)} of {totalElements} products
        </Typography>
      )}
    </PageContainer>
  );
};

export default ProductsPage;
