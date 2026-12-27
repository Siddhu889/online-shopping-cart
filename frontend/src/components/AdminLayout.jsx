import { useState } from "react";

import {
  Outlet,
  Navigate,
  useNavigate
} from "react-router-dom";

import AdminNavbar from "./AdminNavbar";

import {
  auth,
  errorText
} from "../services/api";

import useData from "../services/useData";

import "../styles/admin.css";

function AdminLayout() {

  const navigate = useNavigate();

  const [busy, setBusy] = useState(false);

  const [error, setError] = useState("");

  // Check whether the admin session is valid
  const dashboard = useData("/admin/dashboard");

  // Admin logout
  async function handleLogout() {

    if (busy) {
      return;
    }

    setBusy(true);

    setError("");

    try {

      await auth.logout();

      navigate("/login-option", {
        replace: true
      });

    } catch (e) {

      setError(errorText(e));

    } finally {

      setBusy(false);

    }
  }

  // Wait for backend response
  if (dashboard.loading) {

    return (
      <p>Loading admin panel...</p>
    );
  }

  // Redirect if session has expired
  if (dashboard.login) {

    return (
      <Navigate to="/admin/login" replace />
    );
  }

  // Display request error
  if (dashboard.error) {

    return (

      <div className="admin-access-error">

        <p>
          {dashboard.error}
        </p>

        <button onClick={dashboard.reload}>
          Retry
        </button>

        <button
          onClick={() => navigate("/admin/login")}
        >
          Admin Login
        </button>

      </div>

    );
  }

  return (

    <div className="admin-panel">

      {/* Admin Header */}

      <header className="header">

        <div className="logo">

          <h2>Online Shopping Cart</h2>

        </div>

        <div className="admin-info">

          <span>Welcome, Admin</span>

          <button
            className="logout-button"
            onClick={handleLogout}
            disabled={busy}
          >

            {busy ? "Logging out..." : "Logout"}

          </button>

        </div>

      </header>

      <div className="dashboard-container">

        {/* Reusable Sidebar */}

        <AdminNavbar
          onLogout={handleLogout}
          busy={busy}
        />

        {/* Dynamic Admin Pages */}

        <main className="main">

          {error && (

            <p className="admin-error">
              {error}
            </p>

          )}

          <Outlet
            context={{
              dashboardData: dashboard.data,
              refreshDashboard: dashboard.reload
            }}
          />

        </main>

      </div>

      {/* Common Admin Footer */}

      <footer className="footer">

        <p>@ 2026 Online Shopping Cart.</p>

      </footer>

    </div>

  );
}

export default AdminLayout;