import { useState } from "react";

import useData from "../../services/useData";

import {
  addCategory,
  updateCategory,
  deleteCategory
} from "../../services/AdminService";

import {
  errorText
} from "../../services/api";

function ManageCategories() {

  const request = useData("/categories");

  const categories = request.data || [];

  const [categoryName, setCategoryName] =
    useState("");

  const [description, setDescription] =
    useState("");

  const [editingId, setEditingId] =
    useState(null);

  const [searchId, setSearchId] =
    useState("");

  const [message, setMessage] =
    useState("");

  const [busy, setBusy] =
    useState(false);

  // Clear form fields
  function clearForm() {

    setCategoryName("");

    setDescription("");

    setEditingId(null);

  }

  // Display selected category inside form
  function handleEdit(category) {

    setEditingId(category.categoryId);

    setCategoryName(category.categoryName);

    setDescription(category.description || "");

    setMessage("");

    window.scrollTo(0, 0);

  }

  // Add or update category
  async function handleSubmit(event) {

    event.preventDefault();

    if (busy) {
      return;
    }

    if (
      !categoryName.trim() ||
      !description.trim()
    ) {

      setMessage("Please fill all fields.");

      return;

    }

    const categoryData = {

      categoryName: categoryName.trim(),

      description: description.trim()

    };

    setBusy(true);

    try {

      let response;

      if (editingId !== null) {

        response = await updateCategory(
          editingId,
          categoryData
        );

      } else {

        response = await addCategory(
          categoryData
        );

      }

      setMessage(response.data.message);

      clearForm();

      setSearchId("");

      request.reload();

    } catch (error) {

      setMessage(errorText(error));

    } finally {

      setBusy(false);

    }

  }

  // Delete category
  async function handleDelete(id) {

    if (busy) {
      return;
    }

    const confirmed = window.confirm(
      "Are you sure you want to delete this category?"
    );

    if (!confirmed) {
      return;
    }

    setBusy(true);

    try {

      const response = await deleteCategory(id);

      setMessage(response.data.message);

      if (editingId === id) {
        clearForm();
      }

      request.reload();

    } catch (error) {

      setMessage(errorText(error));

    } finally {

      setBusy(false);

    }

  }

  // Find category by ID
  const filteredCategories =
    searchId === ""

      ? categories

      : categories.filter((category) =>

          category.categoryId === Number(searchId)

        );

  return (

    <div>

      <div className="admin-page-heading">

        <h1>Category Management</h1>

      </div>

      {/* Category Form */}

      <div className="admin-section">

        <h2>

          {editingId !== null
            ? "Edit Category"
            : "Add New Category"}

        </h2>

        <form
          className="admin-form"
          onSubmit={handleSubmit}
        >

          <div className="form-group">

            <label htmlFor="categoryName">
              Category Name
            </label>

            <input
              id="categoryName"
              type="text"
              value={categoryName}
              onChange={(e) =>
                setCategoryName(e.target.value)
              }
              placeholder="Enter category name"
              maxLength={100}
              required
            />

          </div>

          <div className="form-group">

            <label htmlFor="description">
              Category Description
            </label>

            <textarea
              id="description"
              rows={4}
              value={description}
              onChange={(e) =>
                setDescription(e.target.value)
              }
              placeholder="Enter category description"
              maxLength={500}
              required
            />

          </div>

          <div className="admin-actions">

            <button
              className="admin-button"
              type="submit"
              disabled={busy}
            >

              {editingId !== null
                ? "Update Category"
                : "Add Category"}

            </button>

            <button
              type="button"
              className="cancel-button"
              onClick={clearForm}
              disabled={busy}
            >
              Clear
            </button>

          </div>

        </form>

        <p className="admin-message" role="status">
          {message}
        </p>

      </div>

      {/* Find Category */}

      <div className="admin-section">

        <h2>Find Category by ID</h2>

        <div className="admin-search">

          <input
            type="number"
            min="1"
            placeholder="Enter category ID"
            value={searchId}
            onChange={(e) =>
              setSearchId(e.target.value)
            }
          />

          <button
            className="admin-button"
            onClick={() => setSearchId("")}
          >
            Show All
          </button>

        </div>

      </div>

      {/* Display Categories */}

      <div className="admin-section">

        <h2>All Categories</h2>

        {request.loading && (
          <p>Loading categories...</p>
        )}

        {request.error && (
          <p className="admin-error">
            {request.error}
          </p>
        )}

        {!request.loading && !request.error && (

          <div className="table-container">

            <table>

              <thead>

                <tr>
                  <th>Category ID</th>
                  <th>Category Name</th>
                  <th>Description</th>
                  <th>Actions</th>
                </tr>

              </thead>

              <tbody>

                {filteredCategories.length > 0 ? (

                  filteredCategories.map((category) => (

                    <tr key={category.categoryId}>

                      <td>{category.categoryId}</td>

                      <td>{category.categoryName}</td>

                      <td>{category.description}</td>

                      <td>

                        <div className="admin-actions">

                          <button
                            className="admin-button"
                            disabled={busy}
                            onClick={() =>
                              handleEdit(category)
                            }
                          >
                            Edit
                          </button>

                          <button
                            className="delete-button"
                            disabled={busy}
                            onClick={() =>
                              handleDelete(
                                category.categoryId
                              )
                            }
                          >
                            Delete
                          </button>

                        </div>

                      </td>

                    </tr>

                  ))

                ) : (

                  <tr>

                    <td colSpan="4">
                      No categories found.
                    </td>

                  </tr>

                )}

              </tbody>

            </table>

          </div>

        )}

      </div>

    </div>

  );
}

export default ManageCategories;