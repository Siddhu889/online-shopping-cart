import { Outlet } from "react-router-dom";
import { createContext, useState } from "react";
// A validated address is shared only between checkout and payment.
// Refreshing the page clears it. Card details never go in this context.
export const CheckoutContext = createContext(null);
export function CheckoutProvider() {
  const [address, setAddress] = useState(null);
  return (
    <CheckoutContext.Provider value={{ address, setAddress }}>
      <Outlet />
    </CheckoutContext.Provider>
  );
}
