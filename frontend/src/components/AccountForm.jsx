import { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import Field from "./Field";
import { auth, errorText } from "../services/api";
import "../styles/login.css";
import "../styles/register.css";
export default function AccountForm({ register = false, admin = false }) {
  const [message, setMessage] = useState("");
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();
  const page = register ? "register" : "login";
  async function submit(event) {
    event.preventDefault();
    if (busy) return;
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    fields.email = fields.email.trim();
    if (register) {
      fields.username = fields.username.trim();
      if (!fields.username) return setMessage("Please enter your username.");
      if (
        !/[A-Z]/.test(fields.password) ||
        !/[0-9]/.test(fields.password) ||
        !/[!@#$%^&*(),.?":{}|<>_+=-]/.test(fields.password)
      )
        return setMessage(
          "Use at least 8 characters including an uppercase letter, a number and a special character.",
        );
      if (fields.password !== fields.confirmPassword)
        return setMessage("Passwords do not match.");
    }
    setBusy(true);
    setMessage("");
    try {
      const { data } = register
        ? await auth.register({ ...fields, registerType: "customer" })
        : await auth.login({
            ...fields,
            loginType: admin ? "admin" : "customer",
          });
      if (!data.success)
        return setMessage(data.message || "Please check your details.");
      if (register)
        navigate("/login", {
          replace: true,
          state: { message: "Registration successful. Please log in." },
        });
      else navigate(admin ? "/admin/dashboard" : "/cart", { replace: true });
    } catch (error) {
      setMessage(errorText(error));
    } finally {
      setBusy(false);
    }
  }
  return (
    <main className={"view-" + page}>
      <div className={page}>
        <h2>{register ? "Register" : admin ? "Admin Login" : "User Login"}</h2>
        <form onSubmit={submit}>
          {register && (
            <>
              <Field name="username" label="Username" />
              <br />
              <br />
            </>
          )}
          <Field name="email" type="email" label="Email" />
          <br />
          <br />
          <Field
            name="phoneno"
            type="tel"
            pattern="[0-9]{10}"
            maxLength={10}
            title="Enter 10 digits"
            label="Phoneno"
          />
          <br />
          <br />
          <Field
            name="password"
            type="password"
            autoComplete={register ? "new-password" : "current-password"}
            minLength={register ? 8 : undefined}
            label={register ? "Create a new Password" : "Password"}
          />
          <br />
          <br />
          {register && (
            <>
              <Field
                name="confirmPassword"
                autoComplete="new-password"
                type="password"
                label="Confirm the Password"
              />
              <br />
              <br />
            </>
          )}
          <button disabled={busy}>
            {busy ? "Please wait…" : register ? "Register" : "Login"}
          </button>
          <p role="status">{message || location.state?.message}</p>
          {register ? (
            <p>
              Already registered? <Link to="/login">Login</Link>
            </p>
          ) : (
            !admin && (
              <p>
                New User? <Link to="/register">Register</Link>
              </p>
            )
          )}
        </form>
      </div>
    </main>
  );
}
