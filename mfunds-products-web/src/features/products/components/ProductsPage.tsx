import { useCallback, useState } from 'react';
import { ErrorMessage } from '../../../shared/components/ErrorMessage';
import { Pagination } from '../../../shared/components/Pagination';
import { Toast } from '../../../shared/components/Toast';
import { useDebounce } from '../../../shared/hooks/useDebounce';
import { useProducts } from '../hooks/useProducts';
import type { Product, ProductFilters } from '../model/product';
import { DeleteProductDialog } from './DeleteProductDialog';
import { ProductDetailDialog } from './ProductDetailDialog';
import { ProductFiltersBar } from './ProductFiltersBar';
import { ProductFormDialog } from './ProductFormDialog';
import { ProductTable } from './ProductTable';

export function ProductsPage() {
  const [filters, setFilters] = useState<ProductFilters>({
    page: 1,
    size: 5,
    q: '',
    category: '',
    state: '',
  });
  const [isCreating, setIsCreating] = useState(false);
  const [viewing, setViewing] = useState<Product | null>(null);
  const [editing, setEditing] = useState<Product | null>(null);
  const [deleting, setDeleting] = useState<Product | null>(null);
  const [message, setMessage] = useState('');

  const q = useDebounce(filters.q, 400);
  const { data, error, isPending, refetch } = useProducts({ ...filters, q });

  const updateFilters = (changes: Partial<ProductFilters>) =>
    setFilters({ ...filters, page: 1, ...changes });

  const clearMessage = useCallback(() => setMessage(''), []);

  const handleSaved = () => {
    setIsCreating(false);
    setEditing(null);
    setMessage('Producto guardado');
  };

  const handleDeleted = () => {
    if (data?.content.length === 1 && filters.page > 1) {
      updateFilters({ page: filters.page - 1 });
    }
    setDeleting(null);
    setMessage('Producto eliminado');
  };

  return (
    <main className="page">
      <header className="header">
        <h1>Gestión de productos</h1>
        <button type="button" className="primary" onClick={() => setIsCreating(true)}>
          Nuevo producto
        </button>
      </header>

      <ProductFiltersBar filters={filters} onChange={updateFilters} />

      {isPending && <p role="status">Cargando productos…</p>}
      {error && <ErrorMessage message={error.message} onRetry={refetch} />}
      {data?.content.length === 0 && <p role="status">No se encontraron productos.</p>}
      {data && data.content.length > 0 && (
        <>
          <ProductTable
            products={data.content}
            onView={setViewing}
            onEdit={setEditing}
            onDelete={setDeleting}
          />
          <Pagination
            page={data.page}
            size={filters.size}
            totalPages={data.total_pages}
            totalElements={data.total_elements}
            onChange={updateFilters}
          />
        </>
      )}

      {isCreating && (
        <ProductFormDialog onClose={() => setIsCreating(false)} onSaved={handleSaved} />
      )}
      {editing && (
        <ProductFormDialog
          product={editing}
          onClose={() => setEditing(null)}
          onSaved={handleSaved}
        />
      )}
      {viewing && <ProductDetailDialog id={viewing.id} onClose={() => setViewing(null)} />}
      {deleting && (
        <DeleteProductDialog
          product={deleting}
          onClose={() => setDeleting(null)}
          onDeleted={handleDeleted}
        />
      )}

      <Toast message={message} onClose={clearMessage} />
    </main>
  );
}

