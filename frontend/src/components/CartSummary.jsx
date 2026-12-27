import { Link } from "react-router-dom";
import { money } from "./Shared";

function CartSummary({
  cart,
  busy = false,
  checkout = false
}) {

  // Format the total amount received from backend
  const total = money(cart.totalAmount);

  // Display summary on checkout page
  if (checkout) {

    return (
      <>
        <div className="subtotal">
          Subtotal: {total}
        </div>

        <div className="delivery-charge">
          Delivery Charge: ₹0.00
        </div>

        <div className="total-amount">
          Total Amount: {total}
        </div>
      </>
    );
  }

  // Display summary on cart page
  return (
    <div className="cart-summary">

      <h2>Cart Summary</h2>

      <p>
        Total Items:{" "}
        <span className="total-items">
          {cart.totalItems}
        </span>
      </p>

      <p>
        Total Amount:{" "}
        <span className="total-amount">
          {total}
        </span>
      </p>

      <Link className="continue-button" to="/">
        Continue Shopping
      </Link>

      {cart.cartItems.length > 0 && !busy && (

        <Link
          className="checkout-button"
          to="/checkout"
        >
          Proceed to Checkout
        </Link>

      )}

    </div>
  );
}

export default CartSummary;