import React from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { useState, useEffect } from 'react';
import {
  Card,
  Container,
  CardContent,
  CardMedia,
  Typography,
  CardActions,
  Button,
  Box,
} from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import AddIcon from '@mui/icons-material/Add';
import RemoveIcon from '@mui/icons-material/Remove';
import {
  addProduct,
  deleteProduct,
  deleteAllProduct,
  clearCart,selectProductIdsAndQuantities
} from '../features/cart/CartSlice';
import { AmountButtons } from '../styles/buttons/buttons';
import { PageContainer } from '../styles/page/containers';
import { Colors } from '../styles/theme/theme';
import { useNavigate } from 'react-router';
import { useAuth } from '../hooks/useAuth';
import { createPaymentOrder } from '../api/api';


const CartPage = () => {
  const { cartProducts } = useSelector((state) => state.cart);
  const { email, id, role } = useSelector((state) => state.user);
  const productIdsAndQuantities = useSelector(selectProductIdsAndQuantities);
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const [total, setTotal] = useState(0);
  const { token } = useAuth()

  useEffect(() => {
    let number = 0;
    cartProducts.map((item) => (number += item.quantity * item.price));
    setTotal(number.toFixed(2));
  }, [cartProducts]);


  //payment handling mechanism
  const handlePayment = async (amount) => {
    try {
      console.log(productIdsAndQuantities);

      const paymentDto = {
        amount: amount,
        currency: "INR",
        orderId: null
      };

      const response = await createPaymentOrder(paymentDto);
      const { data } = response.data; // New API response format: { success: true, data: "razorpayOrderJsonString" }

      const parsedOrder = JSON.parse(data);

      const options = {
        key: 'rzp_test_hJjVKLZjSCpVAy',
        amount: parsedOrder.amount,
        currency: parsedOrder.currency,
        name: "ScoopsNSmile",
        description: "Test Transaction for user " + id,
        order_id: parsedOrder.id,
        handler: async function (response) {
          try {
            // Verify payment with backend
            const verifyResponse = await verifyPayment({
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature
            });

            if (verifyResponse.data.data) {
              alert('Payment successful');
              dispatch(clearCart());
              navigate("/");
            } else {
              alert('Payment verification failed');
            }
          } catch (error) {
            console.error('Payment success handling failed', error);
            alert('There was an issue handling payment success. Please contact support.');
          }
        },
        prefill: {
          name: role,
          email: email,
          contact: "9999999999"
        },
        theme: {
          color: "#3399cc"
        }
      };

      const rzp1 = new window.Razorpay(options);
      rzp1.open();
    } catch (error) {
      console.error('Payment failed', error);
    }
  };

  return (
    <PageContainer>
      {cartProducts.length === 0 ? (
        <Typography variant="h4" sx={{ color: Colors.primary }}>
          Your Cart is empty
        </Typography>
      ) : (
        <>
          <Typography variant="h4" sx={{ textAlign: 'center', mb: '3rem' }}>
            MY CART
          </Typography>
          <Box>
            {cartProducts.map((item) => (
              <Card
                key={item.id}
                sx={{
                  display: 'flex',
                  flexDirection: { xs: 'column', md: 'row' },
                  alignItems: 'center',
                  justifyContent: 'center',
                  mb: '2rem',
                  padding: '1rem',
                }}
              >
                <CardMedia
                  sx={{ height: '20rem', width: '40vw' }}
                  image={item.image}
                />
                <CardContent sx={{ width: { xs: '90vw', md: '60vw' } }}>
                  <Typography variant="h5">{item.name}</Typography>
                  <Typography
                    variant="subtitle1"
                    sx={{ mt: '1rem', fontWeight: 600, fontSize: '1.5rem' }}
                  >
                    Rs. {item.price}
                  </Typography>
                </CardContent>
                <CardActions>
                  <AmountButtons>
                    <RemoveIcon
                      onClick={() => dispatch(deleteProduct(item))}
                      aria-label="Remove one unit"
                    />

                    <Typography>{item.quantity}</Typography>
                    <AddIcon
                      onClick={() => dispatch(addProduct(item))}
                      aria-label="Add one unit"
                    />
                  </AmountButtons>

                  <Button
                    sx={{ marginLeft: '1rem' }}
                    onClick={() => dispatch(deleteAllProduct(item))}
                    aria-label="delete all units of this product"
                  >
                    <DeleteIcon color="primary" sx={{ fontSize: '2rem' }} />
                  </Button>
                </CardActions>
              </Card>
            ))}
            <Typography
              variant="h5"
              sx={{ fontWeight: '600', marginTop: '4rem' }}
            >
              TOTAL: Rs. {total}
            </Typography>
            <Button variant="contained" sx={{ marginLeft: '1rem' }} onClick={() => handlePayment(total)}>
              Proceed to checkout
            </Button>
          </Box>
        </>
      )}
    </PageContainer>
  );
};

export default CartPage;