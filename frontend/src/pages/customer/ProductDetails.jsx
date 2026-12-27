import { useParams } from "react-router-dom";
import { Layout, Result } from "../../components/Shared";
import ProductCard from "../../components/ProductCard";
import useData from "../../services/useData";
import { categories } from "./CategoryPage";
import "../../styles/details.css";
export default function ProductDetails() {
  const { id } = useParams();
  const request = useData("/products/" + id);
  const product = request.data;
  const back =
    categories.find((c) => c.id === product?.categoryId)?.path || "/";
  return (
    <Layout view="details">
      <Result request={request}>
        {product && <ProductCard product={product} details back={back} />}
      </Result>
    </Layout>
  );
}
