import { Dialog } from '../../../shared/components/Dialog';
import { ErrorMessage } from '../../../shared/components/ErrorMessage';
import { useProduct } from '../hooks/useProducts';

interface ProductDetailDialogProps {
  id: number;
  onClose: () => void;
}

const formatDate = (date: string) => new Date(date).toLocaleString('es-PE');

export function ProductDetailDialog({ id, onClose }: ProductDetailDialogProps) {
  const { data: product, error, isPending, refetch } = useProduct(id);

  return (
    <Dialog title="Detalle del producto" onClose={onClose}>
      {isPending && <p role="status">Cargando detalle…</p>}
      {error && <ErrorMessage message={error.message} onRetry={refetch} />}
      {product && (
        <dl className="detail">
          <dt>Código</dt>
          <dd>{product.code}</dd>
          <dt>Nombre</dt>
          <dd>{product.name}</dd>
          <dt>Descripción</dt>
          <dd>{product.description || 'Sin descripción'}</dd>
          <dt>Precio</dt>
          <dd>S/ {product.price.toFixed(2)}</dd>
          <dt>Categoría</dt>
          <dd>{product.category}</dd>
          <dt>Estado</dt>
          <dd>{product.state ? 'Activo' : 'Inactivo'}</dd>
          <dt>Fecha de registro</dt>
          <dd>{formatDate(product.reg_date)}</dd>
          <dt>Última modificación</dt>
          <dd>{product.mod_date ? formatDate(product.mod_date) : 'Sin modificaciones'}</dd>
        </dl>
      )}
      <div className="actions">
        <button type="button" onClick={onClose}>
          Cerrar
        </button>
      </div>
    </Dialog>
  );
}

