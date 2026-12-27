export default function Footer({ variant = "home" }) {
  const full = ["checkout", "payment", "confirmation"].includes(variant);
  return (
    <footer className="footer">
      <p className="footer-text">
        {variant === "home" || variant === "catalog" ? "@" : "©"} 2026 Online
        Shopping Cart{full ? ". All rights reserved." : ""}
      </p>
    </footer>
  );
}
