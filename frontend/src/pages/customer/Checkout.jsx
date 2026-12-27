import { useState, useContext } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  Layout,
  Result,
  ItemSummary
} from "../../components/Shared";

import CartSummary from "../../components/CartSummary";
import Field from "../../components/Field";
import useData from "../../services/useData";
import { checkout, errorText } from "../../services/api";
import { CheckoutContext } from "../../context/CheckoutContext";
import "../../styles/checkout.css";
export default function Checkout() {
  const request = useData("/cart");
  const data = request.data;
  const { address, setAddress } = useContext(CheckoutContext);
  const navigate = useNavigate();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    // The old form includes email. ShippingAddressRequest has no email property.
    const shippingAddress = {
      fullName: fields.fullName.trim(),
      mobileNumber: fields.mobileNumber,
      city: fields.city.trim(),
      state: fields.state.trim(),
      pinCode: fields.pinCode,
      addressLine: fields.addressLine.trim(),
      addressType: "Home",
    };
    setBusy(true);
    try {
      const result = await checkout.validate(shippingAddress);
      if (!result.data.success) return setError(result.data.message);
      setAddress(shippingAddress);
      navigate("/payment");
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }
  return (
    <Layout view="checkout">
      <Result request={request}>
        {data?.cartItems.length ? (
          <div className="checkout-container">
            <form id="customer-information" onSubmit={submit}>
              <div className="checkout-info">
                <h1>Checkout</h1>
                <Field
                  name="fullName"
                  label="Name"
                  defaultValue={address?.fullName}
                />
                <Field
                  name="email"
                  label="Email"
                  type="email"
                  autoComplete="email"
                />
                <Field
                  name="mobileNumber"
                  label="Mobile Number"
                  type="tel"
                  title="Enter a 10-digit number beginning with 6–9"
                  pattern="[6-9][0-9]{9}"
                  maxLength={10}
                  defaultValue={address?.mobileNumber}
                />
              </div>
              <div className="delivery-address">
                <h2>Delivery Address</h2>
                <Field name="city" label="City" defaultValue={address?.city} />
                <Field
                  name="state"
                  label="State"
                  defaultValue={address?.state}
                />
                <Field
                  name="pinCode"
                  label="Pincode"
                  pattern="[1-9][0-9]{5}"
                  maxLength={6}
                  defaultValue={address?.pinCode}
                />
                <label htmlFor="addressLine">Address:</label>
                <textarea
                  name="addressLine"
                  id="addressLine"
                  required
                  minLength={5}
                  maxLength={255}
                  defaultValue={address?.addressLine}
                />
              </div>
            </form>
            <div className="order-summary">
              <h2>Order Summary</h2>
              {data.cartItems.map((item) => (
                <ItemSummary item={item} key={item.cartItemId} />
              ))}
            </div>
            <CartSummary
               cart={data}
               checkout={true}
            />
            <p role="alert">{error}</p>
            <div className="button">
              <button
                form="customer-information"
                id="confirm-button"
                disabled={busy}
              >
                Continue to Payment
              </button>
            </div>
          </div>
        ) : (
          <Link to="/cart">Your cart is empty. Return to cart</Link>
        )}
      </Result>
    </Layout>
  );
}
