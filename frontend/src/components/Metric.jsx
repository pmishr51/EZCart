export default function Metric({ label, value }) {
  return (
    <div>
      <b>{value}</b>
      <span>{label}</span>
    </div>
  );
}