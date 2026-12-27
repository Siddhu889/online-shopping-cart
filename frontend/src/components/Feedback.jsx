import { useEffect, useState } from "react";

import api from "../services/api";

// Decide which success message to display
function successText(method, url) {

  // POST requests

  if (method === "post") {

    if (url === "/auth/login") {
      return "Login successful.";
    }

    if (url === "/auth/logout") {
      return "Logged out successfully.";
    }

    if (url === "/products") {
      return "Product added successfully.";
    }

    if (url === "/checkout/validate-address") {
      return "Address validated.";
    }

  }

  // PUT requests

  if (
    method === "put" &&
    url.startsWith("/products/")
  ) {

    return "Product updated successfully.";

  }

  if (
    method === "put" &&
    url.startsWith("/cart/")
  ) {

    return "Cart updated successfully.";

  }

  // DELETE requests

  if (
    method === "delete" &&
    url.startsWith("/cart/")
  ) {

    return "Item removed from cart.";

  }

  return "";
}

// Reusable notification component

function Feedback() {

  const [notice, setNotice] = useState(null);

  // Check API responses

  useEffect(() => {

    const id = api.interceptors.response.use(

      // Successful API response

      (response) => {

        const { method, url } = response.config;

        const text = successText(method, url);

        if (
          text &&
          response.data?.success === true
        ) {

          setNotice({

            type: "success",

            text: text

          });

        } else if (method !== "get") {

          setNotice(null);

        }

        return response;

      },

      // Failed API response

      (error) => {

        const status = error.response?.status;

        const url = error.config?.url;

        // Customer is not logged in

        if (
          status === 401 &&
          url === "/cart/add"
        ) {

          setNotice({

            type: "error",

            text: "Please log in before adding a product."

          });

        }

        // Unauthorized admin access

        else if (

          (status === 401 || status === 403) &&

          url === "/admin/dashboard"

        ) {

          setNotice({

            type: "error",

            text: "Please sign in with an admin account."

          });

        }

        else if (error.code !== "ERR_CANCELED") {

          setNotice(null);

        }

        return Promise.reject(error);

      }

    );

    // Remove interceptor when component is removed

    return () => {

      api.interceptors.response.eject(id);

    };

  }, []);

  // Automatically hide notification after 5 seconds

  useEffect(() => {

    if (!notice) {
      return;
    }

    const timer = setTimeout(() => {

      setNotice(null);

    }, 5000);

    return () => {

      clearTimeout(timer);

    };

  }, [notice]);

  // Do not display anything when no message exists

  if (!notice) {
    return null;
  }

  return (

    <div
      className={"shop-notice " + notice.type}
      role={notice.type === "error" ? "alert" : "status"}
    >

      <span>

        {notice.text}

      </span>

      <button
        type="button"
        aria-label="Close message"
        onClick={() => setNotice(null)}
      >

        ×

      </button>

    </div>

  );

}

export default Feedback;