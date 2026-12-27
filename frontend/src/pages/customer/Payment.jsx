import { useContext, useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { CheckoutContext } from "../../context/CheckoutContext";
import { Layout } from "../../components/Shared";
import Field from "../../components/Field";
import { checkout, errorText } from "../../services/api";
import "../../styles/payment.css";

const methods = {
  "debit-card": "Debit Card",
  "credit-card": "Credit Card",
  upi: "UPI",
  cod: "Cash on Delivery",
};
export default function Payment() {
  const { address } = useContext(CheckoutContext);
  const navigate = useNavigate();
  const [method, setMethod] = useState("");
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  if (!address) return <Navigate to="/checkout" replace />;
  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    const payment = {
      paymentMethod: method,
      paymentConfirmed: fields.confirm === "yes",
    };
    if (method.endsWith("-card")) {
      const [month, year] = fields.expiryDate.split("/").map(Number);
      if (new Date(2000 + year, month, 1) <= new Date())
        return setError("Card expiry is in the past.");
      payment.cardNumber = fields.cardNumber;
      payment.expiryDate = fields.expiryDate;
      payment.cvv = fields.cvv;
    } else if (method === "upi") payment.upiId = fields.upiId;
    setBusy(true);
    setError("");
    try {
      const { data } = await checkout.place(address, payment);
      if (!data.orderId)
        return setError(
          data.message || "Check your orders before trying again.",
        );
      navigate("/order-confirmation/" + data.orderId, { replace: true });
    } catch (e) {
      setError(
        e.response?.data?.message ||
          "Could not confirm the result. Check your orders before retrying.",
      );
    } finally {
      setBusy(false);
    }
  }
  return (
    <Layout view="payment">
      <div className="payment-container">
        <div className="payment-details">
          <h1>Payment Details</h1>
          <p>Demo only. Use fictitious payment details.</p>
          <form id="payment-form" onSubmit={submit} autoComplete="off">
            <div className="payment-method-selection">
              <h3>Select Payment Method</h3>
              {Object.entries(methods).map(([value, label]) => (
                <label key={value}>
                  <input
                    type="radio"
                    name="method"
                    value={value}
                    required
                    disabled={busy}
                    checked={method === value}
                    onChange={() => {
                      setMethod(value);
                      setError("");
                    }}
                  />
                  {label}
                </label>
              ))}
            </div>
            <div id="payment-method-details" key={method}>
              {method.endsWith("-card") && (
                <div>
                  <h3>{methods[method]} Details</h3>
                  <Field
                    name="cardNumber"
                    label="Card Number"
                    inputMode="numeric"
                    pattern="[0-9]{16}"
                    maxLength={16}
                    placeholder="16 demo digits"
                  />
                  <Field
                    name="expiryDate"
                    label="Expiry Date"
                    pattern="(0[1-9]|1[0-2])/[0-9]{2}"
                    placeholder="MM/YY"
                    maxLength={5}
                  />
                  <Field
                    name="cvv"
                    type="password"
                    label="CVV"
                    pattern="[0-9]{3}"
                    maxLength={3}
                    inputMode="numeric"
                  />
                </div>
              )}
              {method === "upi" && (
                <div>
                  <h3>UPI Payment Details</h3>
                  <Field
                    name="upiId"
                    label="UPI ID"
                    pattern={String.raw`[A-Za-z0-9._\-]+@[A-Za-z0-9.\-]+`}
                    placeholder="demo@bank"
                  />
                </div>
              )}
              {method === "cod" && (
                <div>
                  <h3>Cash on Delivery</h3>
                  <p>Pay when your order arrives.</p>
                </div>
              )}
            </div>
            <div className="payment-confirmation">
              <label>
                <input type="checkbox" name="confirm" value="yes" required />I
                confirm my payment details are correct.
              </label>
            </div>
            <p role="alert">{error}</p>
            <div className="button">
              <button id="confirm-button" disabled={busy}>
                {busy ? "Placing order…" : "Confirm Payment"}
              </button>
            </div>
          </form>
        </div>
      </div>
    </Layout>
  );
}
