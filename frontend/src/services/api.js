
import axios from "axios";

import {
    saveLogin,
    clearLogin,
    isAdmin,
    isLoggedIn
} from "./AuthService";

const api = axios.create({
    baseURL: "/api",
    withCredentials: true
});

api.interceptors.response.use(
    response => response,
    error => {
        if (error.response?.status === 401 && isLoggedIn()) {
            const page = isAdmin() ? "/admin/login" : "/login";
            clearLogin();
            window.location.replace(page);
        }
        return Promise.reject(error);
    }
);

export const auth = {

    async login(fields) {
        clearLogin();

        const response = await api.post("/auth/login", fields);

        if (response.data.success) {
            saveLogin(fields.loginType);
        }

        return response;
    },

    register: fields => api.post("/auth/register", fields),

    async logout() {
        const response = await api.post("/auth/logout");
        clearLogin();
        return response;
    }
};

export const cart = {

    add: (productId, quantity) => {

        return api.post("/cart/add", {

            productId,

            quantity
        });
    },

    update: (id, quantity) => {

        return api.put("/cart/" + id, {

            quantity
        });
    },

    remove: (id) => {

        return api.delete("/cart/" + id);
    }
};


// CHECKOUT APIs

export const checkout = {

    validate: (address) => {

        return api.post(
            "/checkout/validate-address",
            address
        );
    },

    place: (shippingAddress, payment) => {

        return api.post(
            "/checkout/place-order",
            {

                shippingAddress,

                payment
            }
        );
    }
};


// ERROR MESSAGES

export function errorText(error) {

    if (error.response?.data?.message) {

        return error.response.data.message;
    }

    if (error.response?.status === 401) {

        return "Please login again.";
    }

    if (error.response?.status === 403) {

        return "You do not have permission to access this feature.";
    }

    if (error.response?.status === 404) {

        return "Requested information not found.";
    }

    if (error.response?.status === 500) {

        return "Internal server error.";
    }

    return "Request failed. Check Spring Boot and the API port.";
}


export default api;