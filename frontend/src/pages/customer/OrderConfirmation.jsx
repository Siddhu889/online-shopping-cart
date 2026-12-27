import { Link, useParams } from "react-router-dom";
import useData from "../../services/useData";
import { Layout, Result, ItemSummary, money } from "../../components/Shared";
import "../../styles/confirmation.css";
export default function OrderConfirmation() {
  const { id } = useParams();
  const request = useData("/orders/" + id + "/confirmation");
  const order = request.data;
  const address = order?.shippingAddress;
  return (
    <Layout view="confirmation">
      <Result request={request}>
        {order && (
          <div className="order-confirm-container">
            <div className="success-section">
              <div className="success-icon">✓</div>
              <h1>Order Confirmed!</h1>
              <p>
                Your order has been confirmed. Thank you for shopping with us!
              </p>
            </div>
            <div className="order-information">
              <h2>Order Details</h2>
              <p>
                <strong>Order ID:</strong> {order.orderId}
              </p>
              <p>
                <strong>Order Date:</strong>{" "}
                {order.orderDate?.replace("T", " ")}
              </p>
              <p>
                <strong>Order Status:</strong> {order.orderStatus}
              </p>
              <p>
                <strong>Payment Method:</strong>{" "}
                {order.paymentMethod?.toUpperCase().replace("-", " ")}
              </p>
              <p>
                <strong>Payment Status:</strong> {order.paymentStatus}
              </p>
            </div>
            <div className="order-summary">
              <h2>Order Summary</h2>
              {order.items.map((item) => (
                <ItemSummary key={item.productId} item={item} confirmation />
              ))}
              <div className="total-amount">
                <h3>Total Amount: {money(order.totalAmount)}</h3>
              </div>
            </div>
            <div className="delivery-information">
              <h2>Delivery Information</h2>
              <p>
                <strong>Expected Delivery:</strong> {order.deliveryDate}
              </p>
              {address && (
                <>
                  <p>
                    <strong>Recipient:</strong> {address.fullName}
                  </p>
                  <p>
                    <strong>Mobile:</strong> {address.mobileNumber}
                  </p>
                  <p>
                    <strong>Address:</strong> {address.addressLine},{" "}
                    {address.city}, {address.state} - {address.pinCode}
                  </p>
                </>
              )}
            </div>
            <Link className="action" id="continue-shopping" to="/">
              Continue Shopping
            </Link>
          </div>
        )}
      </Result>
    </Layout>
  );
}
