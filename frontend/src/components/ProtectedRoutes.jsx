import { Navigate, useLocation } from "react-router-dom";

import {
    isLoggedIn,
    isCustomer,
    isAdmin
} from "../services/AuthService";


function ProtectedRoutes({ children }) {

    const location = useLocation();

    const path = location.pathname
        .toLowerCase()
        .replace(/\/+$/, "") || "/";


    // Public admin login page

    if (path === "/admin/login") {

        return children;
    }


    // Protect admin pages

    if (path === "/admin" || path.startsWith("/admin/")) {

        if (!isLoggedIn()) {

            return <Navigate to="/admin/login" replace />;
        }

        if (!isAdmin()) {

            return <Navigate to="/" replace />;
        }
    }


    // Customer protected pages

    const customerPages = [

        "/cart",

        "/checkout",

        "/payment",

        "/order-confirmation"

    ];


    const customerPage = customerPages.some(

        (page) =>
            path === page ||
            path.startsWith(page + "/")

    );


    // Protect customer pages

    if (customerPage) {

        if (!isLoggedIn()) {

            return <Navigate to="/login" replace />;
        }

        if (!isCustomer()) {

            return <Navigate to="/admin/dashboard" replace />;
        }
    }


    // Allow authorized user

    return children;
}


export default ProtectedRoutes;