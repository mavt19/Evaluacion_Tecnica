interface PaginationProps {
  page: number;
  size: number;
  totalPages: number;
  totalElements: number;
  onChange: (changes: { page?: number; size?: number }) => void;
}

export function Pagination({ page, size, totalPages, totalElements, onChange }: PaginationProps) {
  return (
    <nav className="pagination" aria-label="Paginación">
      <label>
        Por página
        <select value={size} onChange={(event) => onChange({ size: Number(event.target.value) })}>
          <option>5</option>
          <option>10</option>
          <option>20</option>
        </select>
      </label>
      <span>
        Página {page} de {totalPages} ({totalElements} en total)
      </span>
      <div className="actions">
        <button type="button" disabled={page === 1} onClick={() => onChange({ page: page - 1 })}>
          Anterior
        </button>
        <button
          type="button"
          disabled={page >= totalPages}
          onClick={() => onChange({ page: page + 1 })}
        >
          Siguiente
        </button>
      </div>
    </nav>
  );
}

