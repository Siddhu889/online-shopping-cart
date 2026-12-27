import api from "./api";

// Product Management

export function addProduct(product) {
  return api.post("/products", product);
}

export function updateProduct(id, product) {
  return api.put("/products/" + id, product);
}

export function deleteProduct(id) {
  return api.delete("/products/" + id);
}

// Category Management

export function addCategory(category) {
  return api.post("/categories", category);
}

export function updateCategory(id, category) {
  return api.put("/categories/" + id, category);
}

export function deleteCategory(id) {
  return api.delete("/categories/" + id);
}

// Customer Management

export function changeCustomerStatus(id) {
  return api.patch("/customers/" + id + "/status");
}

export function deleteCustomer(id) {
  return api.delete("/customers/" + id);
}

// Order Management

export function updateOrderStatus(id, status) {
  return api.put("/orders/" + id + "/status", {
    orderStatus: status
  });
}