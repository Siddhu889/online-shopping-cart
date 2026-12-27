import { Link } from "react-router-dom";
import "../../styles/option.css";
export default function LoginOption() {
  return (
    <main className="view-option">
      <div className="option">
        <h1>Login</h1>
        <p>Please select how you want to login:</p>
        <Link className="choice" to="/login">
          Login as Customer
        </Link>
        <br />
        <Link className="choice" to="/admin/login">
          Login as Admin
        </Link>
      </div>
    </main>
  );
}
