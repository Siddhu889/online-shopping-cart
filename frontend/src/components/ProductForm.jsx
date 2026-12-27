import { useState } from "react";

import {
  Link,
  useNavigate
} from "react-router-dom";

import useData from "../services/useData";

import {
  addProduct,
  updateProduct
} from "../services/AdminService";

import {
  errorText
} from "../services/api";

import {
  ProductImage
} from "./Shared";

function ProductForm({ product = null }) {

  const navigate = useNavigate();

  const categoriesRequest = useData("/categories");

  const categories = categoriesRequest.data || [];

  const [error, setError] = useState("");

  const [busy, setBusy] = useState(false);

  // Check whether adding or editing
  const editing = product !== null;

  async function handleSubmit(event) {

    event.preventDefault();

    if (busy) {
      return;
    }

    const formData = new FormData(
      event.currentTarget
    );

    // Prepare ProductRequest DTO data
    const productData = {

      productName:
        formData.get("productName").trim(),

      categoryId:
        Number(formData.get("categoryId")),

      price:
        Number(formData.get("price")),

      stockQuantity:
        Number(formData.get("stockQuantity")),

      productImage:
        formData.get("productImage").trim(),

      productDescription:
        formData.get("productDescription").trim(),

      productDetails:
        formData.get("productDetails").trim(),

      productFeatures:
        formData.get("productFeatures").trim()

    };

    // Basic validation

    if (!productData.productName) {

      setError("Product name is required.");
      return;

    }

    if (productData.price <= 0) {

      setError("Price must be greater than zero.");
      return;

    }

    if (
      productData.stockQuantity < 0 ||
      !Number.isInteger(productData.stockQuantity)
    ) {

      setError("Enter a valid stock quantity.");
      return;

    }

    setBusy(true);

    setError("");

    try {

      if (editing) {

        await updateProduct(
          product.productId,
          productData
        );

      } else {

        await addProduct(productData);

      }

      navigate("/admin/products");

    } catch (e) {

      setError(errorText(e));

    } finally {

      setBusy(false);

    }

  }

  return (

    <div className="admin-section">

      <h2>

        {editing ? "Edit Product" : "Add New Product"}

      </h2>

      <form
        className="admin-form"
        onSubmit={handleSubmit}
      >

        {/* Product Name */}

        <div className="form-group">

          <label htmlFor="productName">
            Product Name
          </label>

          <input
            type="text"
            id="productName"
            name="productName"
            placeholder="Enter product name"
            defaultValue={product?.productName || ""}
            maxLength={100}
            required
          />

        </div>

        {/* Category */}

        <div className="form-group">

          <label htmlFor="categoryId">
            Category
          </label>

          {categoriesRequest.loading ? (

            <p>Loading categories...</p>

          ) : (

            <select
              id="categoryId"
              name="categoryId"
              defaultValue={product?.categoryId || ""}
              required
            >

              <option value="">
                Select Category
              </option>

              {categories.map((category) => (

                <option
                  key={category.categoryId}
                  value={category.categoryId}
                >

                  {category.categoryName}

                </option>

              ))}

            </select>

          )}

          {categoriesRequest.error && (

            <p className="admin-error">
              {categoriesRequest.error}
            </p>

          )}

        </div>

        {/* Product Price */}

        <div className="form-group">

          <label htmlFor="price">
            Price
          </label>

          <input
            type="number"
            id="price"
            name="price"
            min="0.01"
            step="0.01"
            placeholder="Enter product price"
            defaultValue={product?.price ?? ""}
            required
          />

        </div>

        {/* Product Stock */}

        <div className="form-group">

          <label htmlFor="stockQuantity">
            Stock Quantity
          </label>

          <input
            type="number"
            id="stockQuantity"
            name="stockQuantity"
            min="0"
            step="1"
            placeholder="Enter stock quantity"
            defaultValue={product?.stockQuantity ?? ""}
            required
          />

        </div>

        {/* Current Image */}

        {editing && product.productImage && (

          <div className="form-group">

            <label>Current Product Image</label>

            <ProductImage item={product} />

          </div>

        )}

        {/* Product Image Path */}

        <div className="form-group">

          <label htmlFor="productImage">
            Product Image Path
          </label>

          <input
            type="text"
            id="productImage"
            name="productImage"
            placeholder="Images/electronics/laptop.png"
            defaultValue={product?.productImage || ""}
            required
          />

        </div>

        {/* Description */}

        <div className="form-group">

          <label htmlFor="productDescription">
            Product Description
          </label>

          <textarea
            id="productDescription"
            name="productDescription"
            rows={4}
            maxLength={500}
            placeholder="Enter product description"
            defaultValue={
              product?.productDescription || ""
            }
          />

        </div>

        {/* Product Details */}

        <div className="form-group">

          <label htmlFor="productDetails">
            Product Details
          </label>

          <textarea
            id="productDetails"
            name="productDetails"
            rows={5}
            maxLength={1000}
            placeholder="Enter product details"
            defaultValue={
              product?.productDetails || ""
            }
          />

        </div>

        {/* Product Features */}

        <div className="form-group">

          <label htmlFor="productFeatures">
            Product Features
          </label>

          <textarea
            id="productFeatures"
            name="productFeatures"
            rows={4}
            placeholder="Enter product features"
            defaultValue={
              product?.productFeatures || ""
            }
          />

        </div>

        <p className="admin-error">
          {error}
        </p>

        <div className="admin-actions">

          <button
            type="submit"
            className="admin-button"
            disabled={
              busy ||
              categoriesRequest.loading ||
              Boolean(categoriesRequest.error)
            }
          >

            {busy
              ? "Saving..."
              : editing
                ? "Update Product"
                : "Add Product"}

          </button>

          <Link
            className="cancel-button"
            to="/admin/products"
          >
            Cancel
          </Link>

        </div>

      </form>

    </div>

  );
}

export default ProductForm;