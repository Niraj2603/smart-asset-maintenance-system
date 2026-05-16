export default function StatusBadge({ value, type = 'health' }) {
  const className = `badge ${type}-${String(value).toLowerCase().replaceAll('_', '-')}`;
  return <span className={className}>{value}</span>;
}
