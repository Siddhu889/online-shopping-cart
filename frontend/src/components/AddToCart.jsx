import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { cart, errorText } from "../services/api";
export default function AddToCart({ product, details = false }) {
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");
  const navigate = useNavigate();
  const available =
    product.stockQuantity > 0 &&
    product.availability?.toLowerCase() === "in stock";
  async function add(event) {
    event.preventDefault();
    if (busy) return;
    const quantity = details
      ? Number(event.currentTarget.elements.quantity.value)
      : 1;
    setBusy(true);
    try {
      const { data } = await cart.add(product.productId, quantity);
      setMessage(data.message);
    } catch (error) {
      if (error.response?.status === 401) navigate("/login");
      else setMessage(errorText(error));
    } finally {
      setBusy(false);
    }
  }
  return (
    <form className="add-to-cart-form" onSubmit={add}>
      {details && available && (
        <label>
          Quantity:{" "}
          <input
            type="number"
            name="quantity"
            defaultValue="1"
            required
            min="1"
            max={product.stockQuantity}
          />
        </label>
      )}
      <button className="cart-button" disabled={!available || busy}>
        {available ? (busy ? "Adding…" : "Add to Cart") : "Out of Stock"}
      </button>
      <span role="status">{message}</span>
    </form>
  );
}
