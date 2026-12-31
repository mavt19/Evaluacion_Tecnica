import { CATEGORIES, type ProductFilters } from '../model/product';

interface ProductFiltersBarProps {
  filters: ProductFilters;
  onChange: (changes: Partial<ProductFilters>) => void;
}

export function ProductFiltersBar({ filters, onChange }: ProductFiltersBarProps) {
  return (
    <div className="filters" role="search">
      <label>
        Buscar por nombre
        <input
          type="search"
          value={filters.q}
          onChange={(event) => onChange({ q: event.target.value })}
        />
      </label>
      <label>
        Categoría
        <select
          value={filters.category}
          onChange={(event) => onChange({ category: event.target.value })}
        >
          <option value="">Todas</option>
          {CATEGORIES.map((category) => (
            <option key={category}>{category}</option>
          ))}
        </select>
      </label>
      <label>
        Estado
        <select value={filters.state} onChange={(event) => onChange({ state: event.target.value })}>
          <option value="">Todos</option>
          <option value="true">Activo</option>
          <option value="false">Inactivo</option>
        </select>
      </label>
      <button type="button" onClick={() => onChange({ q: '', category: '', state: '' })}>
        Limpiar filtros
      </button>
    </div>
  );
}

