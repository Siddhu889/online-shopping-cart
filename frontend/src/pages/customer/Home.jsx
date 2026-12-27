import { Link } from "react-router-dom";
import Navbar from "../../components/Navbar";
import Footer from "../../components/Footer";
import "../../styles/Home.css";
const cards = [
  [
    "/electronics",
    "electronics (1).png",
    "Electronics",
    "Electronics Products",
    "electronics-page",
  ],
  [
    "/fashion",
    "fashion.png",
    "Clothing",
    "Explore Clothing Products",
    "fashion-page",
  ],
  [
    "/home-appliances",
    "home appliances.png",
    "Home Appliances",
    "Explore accessories",
    "home-page",
  ],
];
export default function Home() {
  return (
    <div className="shopping-home">
      <Navbar />
      <div className="main">
        <h1>Welcome to Online Shopping Cart</h1>
        <p>Find the products you need at the best prices!!!.</p>
        <Link to="/fashion" className="shop-now">
          Shop Now
        </Link>
      </div>
      <br />
      <div className="category-section">
        <h2>Shop By Category</h2>
        <br />
        <div className="category-container">
          {cards.map(([path, file, title, description, css]) => (
            <div className="category-card" key={path}>
              <Link to={path} className={css}>
                <img src={"/Images/logo/" + file} alt={title} width="400" />
                <h3>{title}</h3>
                <p>{description}</p>
              </Link>
            </div>
          ))}
        </div>
      </div>
      <Footer />
    </div>
  );
}
