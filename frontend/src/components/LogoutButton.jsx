import { useState } from "react";

import { auth } from "../services/api";

import { clearLogin } from "../services/AuthService";


function LogoutButton() {

    const [loading, setLoading] = useState(false);


    async function handleLogout() {

        if (loading) {

            return;
        }

        setLoading(true);

        try {

            await auth.logout();

        } catch {

            console.warn("Logout API unavailable.");

        } finally {

            clearLogin();

            window.location.replace("/");
        }
    }


    return (

        <button
            type="button"
            onClick={handleLogout}
            disabled={loading}
            className="logout-btn"
        >

            {loading ? "Logging out..." : "Logout"}

        </button>

    );
}


export default LogoutButton;