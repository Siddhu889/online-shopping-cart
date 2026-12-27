export default function Field({ label, name, ...props }) {
  return (
    <>
      <label htmlFor={name}>{label}:</label>
      <input id={name} name={name} required {...props} />
    </>
  );
}
