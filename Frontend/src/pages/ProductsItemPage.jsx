import { useState, useEffect } from 'react';
import Loading from '../components/Loading';
import Error from '../components/Error';
import { Link, useParams } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { addProduct, deleteProduct } from '../features/cart/CartSlice';
import { displayProduct, getProducts } from '../features/products/ProductsSlice';
import { useAuth } from '../hooks/useAuth';
import {
  Box,
  Stack,
  CardMedia,
  Typography,
  Container,
  Button,
  IconButton,
  Snackbar,
  Rating,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import RemoveIcon from '@mui/icons-material/Remove';
import CloseIcon from '@mui/icons-material/Close';
import { AmountButtons } from '../styles/buttons/buttons';
import { PageContainer } from '../styles/page/containers';
import { Colors } from '../styles/theme/theme';

const ProductsItemPage = () => {
  const { productId } = useParams();
  const dispatch = useDispatch();
  const { isAuth } = useAuth();
  const { error, loading, product, products } = useSelector((state) => state.products);
  const { cartProducts } = useSelector((state) => state.cart);

  // Find product either from the displayed product or from the products list
  const currentProduct = product || products?.find(p => p.id === parseInt(productId));
  const productQuantity = currentProduct ? cartProducts?.find((item) => item.id === currentProduct.id) : null;
  const quantity = productQuantity?.quantity;

  const [open, setOpen] = useState(false);

  useEffect(() => {
    if (productId && (!product || product.id !== parseInt(productId))) {
      dispatch(getProducts({ page: 0, size: 50 })); // Fetch enough products to find the one we need
    }
  }, [productId, product, dispatch]);

  const handleClick = () => {
    setOpen(true);
  };

  const handleClose = (event, reason) => {
    if (reason === 'clickaway') {
      return;
    }

    setOpen(false);
  };

  const action = (
    <>
      <Link to="/login">
        <Button color="primary" size="small" onClick={handleClose}>
          log in
        </Button>
      </Link>
      <IconButton
        size="small"
        aria-label="close"
        color="inherit"
        onClick={handleClose}
      >
        <CloseIcon fontSize="small" />
      </IconButton>
    </>
  );

  if (!currentProduct) {
    return loading ? <Loading /> : <Error />;
  }

  return (
    <>
      {loading ? (
        <Loading />
      ) : error !== '' ? (
        <Error />
      ) : (
        <PageContainer>
          <Box
            sx={{
              display: 'flex',
              flexDirection: { xs: 'column', md: 'row' },
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <CardMedia
              sx={{
                width: { xs: 300, md: 1000 },
                height: { xs: 400, md: 450 },
                margin: '0 auto',
                mb: { xs: '2rem' },
                marginRight: { md: '3.5rem' },
              }}
              image={currentProduct.image}
            />
            <Box sx={{ width: { xs: '90vw', md: '80vw' } }}>
              <Typography
                variant="h6"
                sx={{ color: Colors.primary, mb: '1rem' }}
                onClick={() => console.log(quantity)}
              >
                {currentProduct.flavor}
              </Typography>
              <Typography variant="h5" sx={{ mb: '1rem' }}>
                {currentProduct.name}
              </Typography>
              <Typography variant="h6" sx={{ mb: '1rem' }}>
                <Rating name="read-only" value={currentProduct.rating} readOnly />
              </Typography>
              <Typography variant="body1" sx={{ mb: '2rem' }}>
                {currentProduct.description}
              </Typography>
              <Typography variant="h4" sx={{ mb: '1.5rem' }}>
                Rs. {currentProduct.price}
              </Typography>

              <Box
                sx={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                }}
              >
                {quantity ? (
                  <AmountButtons>
                    <RemoveIcon
                      onClick={() => dispatch(deleteProduct(currentProduct))}
                      aria-label="Remove one unit"
                    />

                    <Typography>{quantity ? quantity : 0}</Typography>
                    <AddIcon
                      onClick={() => dispatch(addProduct(currentProduct))}
                      aria-label="Add one unit"
                    />
                  </AmountButtons>
                ) : (
                  <Button
                    variant="outlined"
                    onClick={() =>
                      isAuth ? dispatch(addProduct(currentProduct)) : handleClick()
                    }
                    aria-label="Buy"
                  >
                    Buy
                  </Button>
                )}

                <Link to={'/cart'} aria-label="Go to Cart">
                  <Button variant="contained" sx={{ marginLeft: '1rem' }}>
                    Go to Cart
                  </Button>
                </Link>
              </Box>
            </Box>
          </Box>

          <Snackbar
            open={open}
            autoHideDuration={6000}
            onClose={handleClose}
            message="To add an item to your cart, you need to"
            action={action}
            anchorOriginBottomLeft
          />
        </PageContainer>
      )}
    </>
  );
};

export default ProductsItemPage;
