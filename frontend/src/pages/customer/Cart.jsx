import { useState } from "react";

import {
  Layout,
  Result,
  ProductImage,
  money
} from "../../components/Shared";

import CartSummary from "../../components/CartSummary";

import useData from "../../services/useData";

import {
  cart,
  errorText
} from "../../services/api";

import "../../styles/cart.css";

function Cart() {

  // Fetch cart information from Spring Boot
  const request = useData("/cart");

  // Track update and remove operations
  const [busy, setBusy] = useState(false);

  // Store error messages
  const [error, setError] = useState("");

  // Store cart response
  const data = request.data;

  // Update or remove cart item
  async function change(id, quantity) {

    if (busy) {
      return;
    }

    setBusy(true);

    setError("");

    try {

      // Remove product
      if (quantity === undefined) {

        await cart.remove(id);

      } else {

        // Update product quantity
        await cart.update(id, quantity);

      }

      // Fetch updated cart information
      request.reload();

    } catch (e) {

      setError(errorText(e));

    } finally {

      setBusy(false);

    }
  }

  return (

    <Layout view="cart">

      <main>

        <h1 className="cart-title">
          My Shopping Cart
        </h1>

        <p role="alert">{error}</p>

        <Result request={request}>

          {data && (

            <div className="cart-container">

              <div className="cart-items">

                {data.cartItems.length === 0 && (

                  <p>Your cart is empty.</p>

                )}

                {data.cartItems.map((item) => (

                  <div
                    className="cart-item"
                    key={item.cartItemId}
                  >

                    <ProductImage item={item} />

                    <div className="cart-product-info">

                      <h2>{item.productName}</h2>

                      <p>
                        Price: {money(item.unitPrice)}
                      </p>

                      <form
                        onSubmit={(e) => {

                          e.preventDefault();

                          change(
                            item.cartItemId,
                            Number(
                              e.currentTarget.elements.quantity.value
                            )
                          );

                        }}
                      >

                        <label>

                          Quantity:{" "}

                          <input
                            name="quantity"
                            type="number"
                            min="1"
                            required
                            className="quantity-input"
                            defaultValue={item.quantity}
                          />

                        </label>

                        <button disabled={busy}>
                          Update
                        </button>

                      </form>

                      <button
                        disabled={busy}
                        className="remove-button"
                        onClick={() => change(item.cartItemId)}
                      >
                        Remove
                      </button>

                    </div>

                    <div className="cart-product-total">

                      {money(item.subtotal)}

                    </div>

                  </div>

                ))}

              </div>

              {/* Reusable Cart Summary Component */}

              <CartSummary
                cart={data}
                busy={busy}
              />

            </div>

          )}

        </Result>

      </main>

    </Layout>

  );
}

export default Cart;