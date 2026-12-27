import { Link } from "react-router-dom";
import Navbar from "./Navbar";
import Footer from "./Footer";
export function Layout({ view, children }) {
  return (
    <div className={"view-" + view}>
      {view !== "confirmation" && <Navbar variant={view} />}
      {children}
      <Footer variant={view} />
    </div>
  );
}
export function Result({ request, children }) {
  if (request.loading) return <p role="status">Loading…</p>;
  if (request.error)
    return (
      <p className="notice" role="alert">
        {request.error}{" "}
        {request.login ? (
          <Link to="/login">Customer login</Link>
        ) : (
          <button onClick={request.reload}>Retry</button>
        )}
      </p>
    );
  return children;
}
export function ProductImage({ item }) {
  if (!item.productImage) return null;
  const path = item.productImage.replaceAll("\\", "/").replace(/^\/+/, "");
  return (
    <img src={"/" + path} className="product-img" alt={item.productName} />
  );
}
export const money = (value) => "₹" + Number(value).toFixed(2);
export function ItemSummary({ item, confirmation = false }) {
  const prefix = confirmation ? "order-product" : "checkout-product";
  return (
    <div className={prefix}>
      <div className={prefix + "-image"}>
        <ProductImage item={item} />
      </div>
      <div className={prefix + "-info"}>
        <h3>{item.productName}</h3>
        <p>Price: {money(item.unitPrice)}</p>
        <p>Quantity: {item.quantity}</p>
        <p>Subtotal: {money(item.subtotal)}</p>
      </div>
    </div>
  );
}
