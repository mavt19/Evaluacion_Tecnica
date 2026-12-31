import { memo } from 'react';
import type { Product } from '../model/product';

interface ProductTableProps {
  products: Product[];
  onView: (product: Product) => void;
  onEdit: (product: Product) => void;
  onDelete: (product: Product) => void;
}

export const ProductTable = memo(function ProductTable({
  products,
  onView,
  onEdit,
  onDelete,
}: ProductTableProps) {
  return (
    <div className="table-container">
      <table aria-label="Productos">
        <thead>
          <tr>
            <th>Código</th>
            <th>Nombre</th>
            <th>Categoría</th>
            <th>Precio</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {products.map((product) => (
            <tr key={product.id}>
              <td>{product.code}</td>
              <td>{product.name}</td>
              <td>{product.category}</td>
              <td>S/ {product.price.toFixed(2)}</td>
              <td>{product.state ? 'Activo' : 'Inactivo'}</td>
              <td>
                <div className="actions">
                  <button
                    type="button"
                    aria-label={`Ver ${product.name}`}
                    onClick={() => onView(product)}
                  >
                    Ver
                  </button>
                  <button
                    type="button"
                    aria-label={`Editar ${product.name}`}
                    onClick={() => onEdit(product)}
                  >
                    Editar
                  </button>
                  <button
                    type="button"
                    aria-label={`Eliminar ${product.name}`}
                    onClick={() => onDelete(product)}
                  >
                    Eliminar
                  </button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
});

