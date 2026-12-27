import { useState } from "react";

import { Link } from "react-router-dom";

import useData from "../../services/useData";

import {
  deleteProduct
} from "../../services/AdminService";

import {
  errorText
} from "../../services/api";

import {
  money,
  ProductImage
} from "../../components/Shared";

function ManageProducts() {

  const [search, setSearch] = useState("");

  const [message, setMessage] = useState("");

  const [busy, setBusy] = useState(false);

  // Fetch products from Spring Boot
  const request = useData("/products");

  const products = request.data || [];

  // Search products by name
  const filteredProducts = products.filter((product) =>

    product.productName
      .toLowerCase()
      .includes(search.trim().toLowerCase())

  );

  // Delete product
  async function handleDelete(id) {

    const confirmed = window.confirm(
      "Are you sure you want to delete this product?"
    );

    if (!confirmed || busy) {
      return;
    }

    setBusy(true);

    try {

      const response = await deleteProduct(id);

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

        <h1>Product Management</h1>

        <Link
          className="admin-button"
          to="/admin/products/add"
        >
          Add Product
        </Link>

      </div>

      {/* Search Products */}

      <div className="admin-search">

        <input
          type="text"
          placeholder="Search product by name..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />

      </div>

      <p className="admin-message" role="status">
        {message}
      </p>

      <div className="admin-section">

        <h2>All Products</h2>

        {request.loading && <p>Loading products...</p>}

        {request.error && (
          <p className="admin-error">{request.error}</p>
        )}

        {!request.loading && !request.error && (

          <div className="table-container">

            <table>

              <thead>

                <tr>
                  <th>ID</th>
                  <th>Image</th>
                  <th>Product Name</th>
                  <th>Price</th>
                  <th>Category</th>
                  <th>Stock</th>
                  <th>Availability</th>
                  <th>Features</th>
                  <th>Actions</th>
                </tr>

              </thead>

              <tbody>

                {filteredProducts.length > 0 ? (

                  filteredProducts.map((product) => (

                    <tr key={product.productId}>

                      <td>{product.productId}</td>

                      <td>
                        <ProductImage item={product} />
                      </td>

                      <td>{product.productName}</td>

                      <td>{money(product.price)}</td>

                      <td>{product.categoryName}</td>

                      <td>{product.stockQuantity}</td>

                      <td>{product.availability}</td>

                      <td>{product.productFeatures}</td>

                      <td>

                        <div className="admin-actions">

                          <Link
                            className="admin-button"
                            to={
                              "/admin/products/edit/" +
                              product.productId
                            }
                          >
                            Edit
                          </Link>

                          <button
                            className="delete-button"
                            disabled={busy}
                            onClick={() =>
                              handleDelete(product.productId)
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
                    <td colSpan="9">
                      No products found.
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

export default ManageProducts;