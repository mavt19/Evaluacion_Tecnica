import { Dialog } from '../../../shared/components/Dialog';
import { ErrorMessage } from '../../../shared/components/ErrorMessage';
import { useDeleteProduct } from '../hooks/useProducts';
import type { Product } from '../model/product';

interface DeleteProductDialogProps {
  product: Product;
  onClose: () => void;
  onDeleted: () => void;
}

export function DeleteProductDialog({ product, onClose, onDeleted }: DeleteProductDialogProps) {
  const { mutate, error, isPending } = useDeleteProduct();

  return (
    <Dialog title="Eliminar producto" onClose={onClose}>
      <p>¿Seguro que deseas eliminar {product.name}?</p>
      {error && <ErrorMessage message={error.message} />}
      <div className="actions">
        <button type="button" onClick={onClose}>
          Cancelar
        </button>
        <button
          type="button"
          className="primary"
          disabled={isPending}
          onClick={() => mutate(product.id, { onSuccess: onDeleted })}
        >
          {error ? 'Reintentar' : 'Eliminar'}
        </button>
      </div>
    </Dialog>
  );
}

