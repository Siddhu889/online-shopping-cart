import { useState } from "react";

import useData from "../../services/useData";

import {
  updateOrderStatus
} from "../../services/AdminService";

import {
  errorText
} from "../../services/api";

import {
  money
} from "../../components/Shared";

// Backend-supported order statuses
const statuses = [

  "pending",
  "confirmed",
  "shipped",
  "delivered",
  "cancelled"

];

function ManageOrders() {

  const request = useData("/orders");

  const orders = request.data || [];

  const [search, setSearch] = useState("");

  const [filter, setFilter] = useState("all");

  const [message, setMessage] = useState("");

  const [busy, setBusy] = useState(false);

  // Search and filter orders

  const filteredOrders = orders.filter((order) => {

    const searchText =
      search.trim().toLowerCase();

    const matchesSearch =

      String(order.orderId).includes(searchText)

      ||

      (order.customerName || "")
        .toLowerCase()
        .includes(searchText);

    const matchesStatus =

      filter === "all"

      ||

      order.orderStatus
        ?.toLowerCase() === filter;

    return matchesSearch && matchesStatus;

  });

  // Update selected order status

  async function handleUpdate(event, orderId) {

    event.preventDefault();

    if (busy) {
      return;
    }

    const formData = new FormData(
      event.currentTarget
    );

    const selectedStatus =
      formData.get("orderStatus");

    setBusy(true);

    try {

      const response = await updateOrderStatus(
        orderId,
        selectedStatus
      );

      setMessage(response.data.message);

      request.reload();

    } catch (error) {

      setMessage(errorText(error));

    } finally {

      setBusy(false);

    }

  }

  return (

    <div>

      <div className="admin-page-heading">

        <h1>Orders Management</h1>

      </div>

      <p>View and manage customer orders.</p>

      {/* Search and Filter */}

      <div className="admin-search">

        <input
          type="text"
          placeholder="Search by Order ID or Customer Name"
          value={search}
          onChange={(e) =>
            setSearch(e.target.value)
          }
        />

        <select
          value={filter}
          onChange={(e) =>
            setFilter(e.target.value)
          }
        >

          <option value="all">
            All Orders
          </option>

          {statuses.map((status) => (

            <option
              key={status}
              value={status}
            >

              {status.charAt(0).toUpperCase() +
                status.slice(1)}

            </option>

          ))}

        </select>

      </div>

      <p className="admin-message" role="status">
        {message}
      </p>

      <div className="admin-section">

        <h2>All Orders</h2>

        {request.loading && (

          <p>Loading orders...</p>

        )}

        {request.error && (

          <p className="admin-error">
            {request.error}
          </p>

        )}

        {!request.loading && !request.error && (

          <div className="table-container">

            <table>

              <thead>

                <tr>

                  <th>Order ID</th>
                  <th>Customer</th>
                  <th>Order Date</th>
                  <th>Total Amount</th>
                  <th>Payment Status</th>
                  <th>Order Status</th>
                  <th>Action</th>

                </tr>

              </thead>

              <tbody>

                {filteredOrders.length > 0 ? (

                  filteredOrders.map((order) => (

                    <tr key={order.orderId}>

                      <td>{order.orderId}</td>

                      <td>{order.customerName}</td>

                      <td>

                        {order.orderDate
                          ? order.orderDate.replace("T", " ")
                          : "-"}

                      </td>

                      <td>

                        {money(order.totalAmount)}

                      </td>

                      <td>{order.paymentStatus}</td>

                      <td>

                        <span className="order-status">

                          {order.orderStatus}

                        </span>

                      </td>

                      <td>

                        <form
                          className="admin-actions"
                          onSubmit={(e) =>
                            handleUpdate(
                              e,
                              order.orderId
                            )
                          }
                        >

                          <select
                            name="orderStatus"
                            defaultValue={
                              order.orderStatus
                                ?.toLowerCase()
                            }
                            required
                          >

                            {statuses.map((status) => (

                              <option
                                key={status}
                                value={status}
                              >

                                {status.charAt(0)
                                  .toUpperCase() +
                                  status.slice(1)}

                              </option>

                            ))}

                          </select>

                          <button
                            type="submit"
                            className="admin-button"
                            disabled={busy}
                          >
                            Update Status
                          </button>

                        </form>

                      </td>

                    </tr>

                  ))

                ) : (

                  <tr>

                    <td colSpan="7">

                      No orders found.

                    </td>

                  </tr>

                )}

              </tbody>

            </table>

          </div>

        )}

      </div>

    </div>

  );
}

export default ManageOrders;