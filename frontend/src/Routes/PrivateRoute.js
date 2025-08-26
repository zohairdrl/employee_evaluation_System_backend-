import { Navigate } from 'react-router-dom';

const PrivateRoute = ({ children }) => {
  const isAuthenticated = localStorage.getItem('token'); // adjust as needed
  return isAuthenticated ? children : <Navigate to="/" />;
};

export default PrivateRoute;
