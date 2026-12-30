export default function CategoryTag({ category }) {
  const isCounterfeit = category === 'COUNTERFEIT';
  return (
    <span className={`case-tag ${isCounterfeit ? 'text-alert border-alert/30' : 'text-seal-dark border-seal/30'}`}>
      {isCounterfeit ? 'Counterfeit' : 'Copycat'}
    </span>
  );
}
