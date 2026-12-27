import { NavLink } from "react-router-dom";

function AdminNavbar({ onLogout, busy }) {

  return (
    <aside className="sidebar">

      <h2>Admin Panel</h2>

      <nav className="nav">

        <NavLink to="/admin/dashboard">
          Dashboard
        </NavLink>

        <NavLink to="/admin/products" end>
          Products
        </NavLink>

        <NavLink to="/admin/categories">
          Categories
        </NavLink>

        <NavLink to="/admin/products/add">
          Add Products
        </NavLink>

        <NavLink to="/admin/products/edit">
          Edit Product
        </NavLink>

        <NavLink to="/admin/users">
          Users
        </NavLink>

        <NavLink to="/admin/orders">
          Orders
        </NavLink>

        <button
          className="sidebar-logout"
          onClick={onLogout}
          disabled={busy}
        >
          Logout
        </button>

      </nav>

    </aside>
  );
}

export default AdminNavbar;