import { Link } from "react-router-dom";
import AddToCart from "./AddToCart";
import { ProductImage, money } from "./Shared";
export default function ProductCard({ product, details = false, back }) {
  const Title = details ? "h1" : "h2";
  const inStock =
    product.availability?.toLowerCase() === "in stock" &&
    product.stockQuantity > 0;
  return (
    <div className={details ? "container" : "products-card"}>
      <div className="product-image">
        <ProductImage item={product} />
      </div>
      <div className="product-info">
        <Title className="product-name">{product.productName}</Title>
        <p className="price">{money(product.price)}</p>
        <p className="description">
          {details
            ? product.productDetails || product.productDescription
            : product.productDescription}
        </p>
        {details && (
          <>
            <h2>Key Features</h2>
            <p className="features">
              {product.productFeatures || "No features available."}
            </p>
          </>
        )}
        <p className="availability">
          <strong>Availability: </strong>
          <span className={inStock ? "instock" : "outofstock"}>
            {inStock ? "In Stock" : "Out of Stock"}
          </span>
        </p>
        {details ? (
          <p>Category: {product.categoryName}</p>
        ) : (
          <Link
            className="details-button"
            to={"/products/" + product.productId}
          >
            View Details
          </Link>
        )}
        <AddToCart product={product} details={details} />
        {details && (
          <Link className="back-link" to={back}>
            Back to Products
          </Link>
        )}
      </div>
    </div>
  );
}
