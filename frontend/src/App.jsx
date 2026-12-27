import {
  Routes,
  Route,
  Link,
  Navigate,
  useLocation
} from "react-router-dom";

// Customer Context

import {
  CheckoutProvider
} from "./context/CheckoutContext";

// Customer Pages

import Home from "./pages/customer/Home";

import LoginOption from "./pages/customer/LoginOption";

import Login from "./pages/customer/Login";

import Register from "./pages/customer/Register";

import CategoryPage, {
  categories
} from "./pages/customer/CategoryPage";

import ProductDetails from "./pages/customer/ProductDetails";

import Cart from "./pages/customer/Cart";

import Checkout from "./pages/customer/Checkout";

import Payment from "./pages/customer/Payment";

import OrderConfirmation from "./pages/customer/OrderConfirmation";

// Admin Layout

import AdminLayout from "./components/AdminLayout";

// Admin Pages

import Dashboard from "./pages/admin/Dashboard";

import ManageProducts from "./pages/admin/ManageProducts";

import AddProduct from "./pages/admin/AddProduct";

import UpdateProduct from "./pages/admin/UpdateProduct";

import ManageCategories from "./pages/admin/ManageCategories";

import ManageCustomers from "./pages/admin/ManageCustomers";

import ManageOrders from "./pages/admin/ManageOrders";

// Common CSS

import "./styles/common.css";

function App() {

  const location = useLocation();

  // Refresh dashboard information when returning to it
  const dashboardKey =
    location.pathname === "/admin/dashboard"
      ? "dashboard"
      : "management";

  return (

    <Routes>

      {/* Home Page */}

      <Route
        path="/"
        element={<Home />}
      />

      {/* Login and Registration */}

      <Route
        path="/login-option"
        element={<LoginOption />}
      />

      <Route
        path="/login"
        element={<Login />}
      />

      <Route
        path="/register"
        element={<Register />}
      />

      {/* Customer Categories */}

      {categories.map((category) => (

        <Route
          key={category.id}
          path={category.path}
          element={

            <CategoryPage
              key={category.id}
              category={category}
            />

          }
        />

      ))}

      {/* Product Details */}

      <Route
        path="/products/:id"
        element={<ProductDetails />}
      />

      {/* Shopping Cart */}

      <Route
        path="/cart"
        element={<Cart />}
      />

      {/* Checkout and Payment */}

      <Route element={<CheckoutProvider />}>

        <Route
          path="/checkout"
          element={<Checkout />}
        />

        <Route
          path="/payment"
          element={<Payment />}
        />

      </Route>

      {/* Order Confirmation */}

      <Route
        path="/order-confirmation/:id"
        element={<OrderConfirmation />}
      />

      {/* Admin Login */}

      <Route
        path="/admin/login"
        element={<Login admin />}
      />

      {/* Admin Section */}

      <Route
        path="/admin"
        element={
          <AdminLayout key={dashboardKey} />
        }
      >

        <Route
          index
          element={
            <Navigate to="dashboard" replace />
          }
        />

        <Route
          path="dashboard"
          element={<Dashboard />}
        />

        <Route
          path="products"
          element={<ManageProducts />}
        />

        <Route
          path="products/add"
          element={<AddProduct />}
        />

        <Route
          path="products/edit"
          element={<ManageProducts />}
        />

        <Route
          path="products/edit/:id"
          element={<UpdateProduct />}
        />

        <Route
          path="categories"
          element={<ManageCategories />}
        />

        <Route
          path="users"
          element={<ManageCustomers />}
        />

        <Route
          path="orders"
          element={<ManageOrders />}
        />

      </Route>

      {/* Invalid URL */}

      <Route
        path="*"
        element={

          <div>

            <h2>Page Not Found</h2>

            <Link to="/">
              Go to Home
            </Link>

          </div>

        }
      />

    </Routes>

  );
}

export default App;