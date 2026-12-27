import { Link } from "react-router-dom";

import {
    isLoggedIn,
    isCustomer,
    isAdmin
} from "../services/AuthService";

import LogoutButton from "./LogoutButton";


export default function Navbar({ variant = "home" }) {

    const links = (

        <>

            <Link to="/">
                Home
            </Link>


            {(!isLoggedIn() || isCustomer()) && (

                <Link to="/cart">
                    Cart
                </Link>

            )}


            {isAdmin() && (

                <Link to="/admin/dashboard">
                    Dashboard
                </Link>

            )}


            {isLoggedIn() ? (

                <LogoutButton />

            ) : (

                <Link to="/login-option">
                    Login
                </Link>

            )}

        </>

    );


    if (variant === "cart") {

        return (

            <header className="header">

                <h1>
                    Online Shopping Cart
                </h1>

                <nav>

                    {links}

                </nav>

            </header>

        );
    }


    return (

        <div className={
            variant === "home" ? "header" : "navbar"
        }>

            <div className="logo">

                Online Shopping

            </div>

            <div className="nav">

                {links}

            </div>

        </div>

    );
}