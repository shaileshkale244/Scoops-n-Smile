import Form from "./Form";
import { useDispatch } from "react-redux";
import { setUser } from "../features/user/UserSlice";
import { useNavigate } from "react-router-dom";
import { Button, Typography, Box } from "@mui/material";
import api from "../api/api";

const Login = () => {

  const dispatch = useDispatch();
  const navigate = useNavigate();

  const handleLogin = async (email, password) => {
    try {
      // Send a POST request to your backend API for login
      const response = await api.post('/authenticate', { email, password });

      // Updated backend returns: { token, email, role, name, id }
      const { token, email: userEmail, role, name, id } = response.data;
      console.log(response.data);

      // Dispatch the user details to Redux store
      dispatch(
        setUser({
          email: userEmail,
          id: id,
          token: token,
          role: role,
          name: name
        })
      );

      // Store the token in localStorage for future API requests
      localStorage.setItem('token', token);
      localStorage.setItem('user', JSON.stringify({ email: userEmail, id, role, name }));

      console.log(role);

      // Redirect to the homepage or another protected route
      switch (role) {
        case "ROLE_ADMIN": navigate("/admin/products");
          break;
        case "ROLE_CUSTOMER": navigate("/");
          break;
        case "ROLE_DELIVERY": navigate("/delivery");
          break;
        default: navigate("/");
          break;
      }
    } catch (error) {
      const errorMessage = error.response?.data?.message || "User does not exist or wrong credentials!";
      alert(errorMessage);
      console.log(error.response ? error.response.data : error.message);
    }
  };

  return (
    <Box>
      <Form title="LOGIN" handleClick={handleLogin} />
      <Typography variant="subtitle2">OR</Typography>
    </Box>
  );
};

export default Login;