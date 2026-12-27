import {
  Link,
  useOutletContext
} from "react-router-dom";

import { money } from "../../components/Shared";

function Dashboard() {

  // Receive dashboard information from AdminLayout
  const {
    dashboardData,
    refreshDashboard
  } = useOutletContext();

  // Separate backend response data
  const summary = dashboardData.summary;

  const recentOrders =
    dashboardData.recentOrders || [];

  const lowStockProducts =
    dashboardData.lowStockProducts || [];

  return (

    <>

      {/* Dashboard Heading */}

      <div className="dashboard-heading">

        <div>

          <h1>Admin Dashboard</h1>

          <p>Manage your online shopping store</p>

        </div>

        <button
          className="admin-button"
          onClick={refreshDashboard}
        >
          Refresh
        </button>

      </div>

      {/* Summary Cards */}

      <div className="summary-cards">

        <div className="total-products">

          <h3>Total Products</h3>

          <p>{summary.totalProducts}</p>

        </div>

        <div className="total-users">

          <h3>Total Users</h3>

          <p>{summary.totalUsers}</p>

        </div>

        <div className="total-orders">

          <h3>Total Orders</h3>

          <p>{summary.totalOrders}</p>

        </div>

        <div className="total-revenue">

          <h3>Total Revenue</h3>

          <p>Unavailable</p>

        </div>

      </div>

      {/* Recent Orders */}

      <div className="recent-orders">

        <h2>Recent Orders</h2>

        <div className="table-container">

          <table>

            <thead>

              <tr>

                <th>Order ID</th>
                <th>Customer</th>
                <th>Date</th>
                <th>Amount</th>
                <th>Status</th>

              </tr>

            </thead>

            <tbody>

              {recentOrders.length > 0 ? (

                recentOrders.map((order) => (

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

                    <td>
                      {order.orderStatus}
                    </td>

                  </tr>

                ))

              ) : (

                <tr>

                  <td colSpan="5">
                    No recent orders found.
                  </td>

                </tr>

              )}

            </tbody>

          </table>

        </div>

      </div>

      {/* Low Stock Products */}

      <div className="low-stock-products">

        <h2>Low Stock Products</h2>

        <div className="table-container">

          <table>

            <thead>

              <tr>

                <th>Product ID</th>
                <th>Product Name</th>
                <th>Category</th>
                <th>Stock</th>
                <th>Action</th>

              </tr>

            </thead>

            <tbody>

              {lowStockProducts.length > 0 ? (

                lowStockProducts.map((product) => (

                  <tr key={product.productId}>

                    <td>
                      {product.productId}
                    </td>

                    <td>
                      {product.productName}
                    </td>

                    <td>
                      {product.categoryName}
                    </td>

                    <td className="low-stock">

                      {product.stockQuantity}

                    </td>

                    <td>

                      <Link
                        className="admin-button"
                        to={
                          "/admin/products/edit/" +
                          product.productId
                        }
                      >
                        Edit
                      </Link>

                    </td>

                  </tr>

                ))

              ) : (

                <tr>

                  <td colSpan="5">

                    No low stock products found.

                  </td>

                </tr>

              )}

            </tbody>

          </table>

        </div>

      </div>

      {/* Quick Actions */}

      <div className="quick-actions">

        <h2>Quick Actions</h2>

        <div className="action-links">

          <Link to="/admin/products/add">
            Add Product
          </Link>

          <Link to="/admin/products">
            View Products
          </Link>

          <Link to="/admin/users">
            View Users
          </Link>

          <Link to="/admin/orders">
            View Orders
          </Link>

        </div>

      </div>

    </>

  );
}

export default Dashboard;