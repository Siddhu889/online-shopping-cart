import { useState } from "react";
import { Layout, Result } from "../../components/Shared";
import ProductCard from "../../components/ProductCard";
import useData from "../../services/useData";
import "../../styles/catalog.css";

export const categories = [
  { id: 1, path: "/electronics", subtitle: "Find the products you need" },
  { id: 2, path: "/fashion", subtitle: "Discover Fashion Products" },
  { id: 3, path: "/home-appliances", subtitle: "Explore Home Appliances" },
];
export default function CategoryPage({ category }) {
  const [search, setSearch] = useState("");
  const request = useData("/products/category/" + category.id);
  const products = (request.data || []).filter((product) =>
    product.productName.toLowerCase().includes(search.trim().toLowerCase()),
  );
  return (
    <Layout view="catalog">
      <div className="header">
        <div className="header-content">
          <h1 className="website-title">Online Shopping Cart</h1>
          <p className="website-subtitle">{category.subtitle}</p>
        </div>
      </div>
      <div className="search-section">
        <div className="search-form">
          <input
            className="search-input"
            aria-label="Search for products"
            placeholder="Search for products..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>
      <Result request={request}>
        <div className="products">
          {products.length ? (
            products.map((product) => (
              <ProductCard key={product.productId} product={product} />
            ))
          ) : (
            <p>No products found.</p>
          )}
        </div>
      </Result>
    </Layout>
  );
}
