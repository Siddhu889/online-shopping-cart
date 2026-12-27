import { useParams } from "react-router-dom";

import ProductForm from "../../components/ProductForm";

import useData from "../../services/useData";

function UpdateProduct() {

  // Read product ID from URL
  const { id } = useParams();

  // Fetch product by ID
  const request = useData("/products/" + id);

  if (request.loading) {

    return <p>Loading product...</p>;

  }

  if (request.error) {

    return (

      <p className="admin-error">

        {request.error}

      </p>

    );

  }

  if (!request.data) {

    return <p>Product not found.</p>;

  }

  return (

    <div>

      <div className="admin-page-heading">

        <h1>Product Management</h1>

      </div>

      <ProductForm
        key={id}
        product={request.data}
      />

    </div>

  );
}

export default UpdateProduct;