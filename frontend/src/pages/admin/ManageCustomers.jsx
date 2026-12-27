import { useState } from "react";

import useData from "../../services/useData";

import {
  changeCustomerStatus,
  deleteCustomer
} from "../../services/AdminService";

import {
  errorText
} from "../../services/api";

function ManageCustomers() {

  const request = useData("/customers");

  const customers = request.data || [];

  const [search, setSearch] = useState("");

  const [message, setMessage] = useState("");

  const [busy, setBusy] = useState(false);

  const searchText = search.trim().toLowerCase();

  // Search customer by name or email
  const filteredCustomers = customers.filter(
    (customer) =>

      (customer.name || "")
        .toLowerCase()
        .includes(searchText)

      ||

      (customer.email || "")
        .toLowerCase()
        .includes(searchText)
  );

  // Activate or block customer
  async function handleStatus(id) {

    if (busy) {
      return;
    }

    setBusy(true);

    try {

      const response =
        await changeCustomerStatus(id);

      setMessage(response.data.message);

      request.reload();

    } catch (error) {

      setMessage(errorText(error));

    } finally {

      setBusy(false);

    }
  }

  // Delete customer
  async function handleDelete(id) {

    if (busy) {
      return;
    }

    const confirmed = window.confirm(
      "Are you sure you want to delete this customer?"
    );

    if (!confirmed) {
      return;
    }

    setBusy(true);

    try {

      const response = await deleteCustomer(id);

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

        <h1>User Management</h1>

      </div>

      <div className="admin-search">

        <input
          type="text"
          placeholder="Search user by name or email"
          value={search}
          onChange={(e) =>
            setSearch(e.target.value)
          }
        />

      </div>

      <p className="admin-message" role="status">
        {message}
      </p>

      <div className="admin-section">

        <h2>Registered Users</h2>

        {request.loading && (
          <p>Loading users...</p>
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

                  <th>User ID</th>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Mobile</th>
                  <th>Registration Date</th>
                  <th>Status</th>
                  <th>Actions</th>

                </tr>

              </thead>

              <tbody>

                {filteredCustomers.length > 0 ? (

                  filteredCustomers.map((customer) => (

                    <tr key={customer.customerId}>

                      <td>{customer.customerId}</td>

                      <td>{customer.name}</td>

                      <td>{customer.email}</td>

                      <td>{customer.phoneNumber}</td>

                      <td>

                        {customer.registrationDate
                          ? customer.registrationDate
                              .replace("T", " ")
                          : "-"}

                      </td>

                      <td>

                        <span
                          className={

                            customer.status
                              ?.toLowerCase() === "active"

                              ? "active-status"

                              : "blocked-status"

                          }
                        >

                          {customer.status}

                        </span>

                      </td>

                      <td>

                        <div className="admin-actions">

                          <button
                            className="admin-button"
                            disabled={busy}
                            onClick={() =>
                              handleStatus(
                                customer.customerId
                              )
                            }
                          >

                            {customer.status
                              ?.toLowerCase() === "active"

                              ? "Block"

                              : "Activate"}

                          </button>

                          <button
                            className="delete-button"
                            disabled={busy}
                            onClick={() =>
                              handleDelete(
                                customer.customerId
                              )
                            }
                          >
                            Delete
                          </button>

                        </div>

                      </td>

                    </tr>

                  ))

                ) : (

                  <tr>

                    <td colSpan="7">

                      No customers found.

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

export default ManageCustomers;