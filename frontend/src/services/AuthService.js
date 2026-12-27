
const key = "shoppingDemo.role";

export function saveLogin(role) {
    sessionStorage.setItem(key, role);
}

export function clearLogin() {
    sessionStorage.removeItem(key);
}

export function isCustomer() {
    return sessionStorage.getItem(key) === "customer";
}

export function isAdmin() {
    return sessionStorage.getItem(key) === "admin";
}

export function isLoggedIn() {
    return isCustomer() || isAdmin();
}
