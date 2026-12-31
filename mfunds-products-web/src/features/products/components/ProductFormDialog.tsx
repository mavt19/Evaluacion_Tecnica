import type { ReactNode } from 'react';
import { useForm } from 'react-hook-form';
import { Dialog } from '../../../shared/components/Dialog';
import { ErrorMessage } from '../../../shared/components/ErrorMessage';
import { useSaveProduct } from '../hooks/useProducts';
import { CATEGORIES, type Product, type ProductInput } from '../model/product';

interface ProductFormDialogProps {
  product?: Product;
  onClose: () => void;
  onSaved: () => void;
}

export function ProductFormDialog({ product, onClose, onSaved }: ProductFormDialogProps) {
  const { mutate, error, isPending } = useSaveProduct(product?.id);
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<ProductInput>({
    defaultValues: {
      code: product?.code,
      name: product?.name,
      description: product?.description,
      price: product?.price,
      category: product?.category,
      state: product?.state ?? true,
    },
  });

  const save = (input: ProductInput) => mutate(input, { onSuccess: onSaved });

  return (
    <Dialog title={product ? 'Editar producto' : 'Nuevo producto'} onClose={onClose}>
      <form className="form" noValidate onSubmit={handleSubmit(save)}>
        <Field label="Código" error={errors.code?.message}>
          <input
            maxLength={10}
            aria-invalid={Boolean(errors.code)}
            {...register('code', { required: 'El código es obligatorio' })}
          />
        </Field>
        <Field label="Nombre" error={errors.name?.message}>
          <input
            maxLength={100}
            aria-invalid={Boolean(errors.name)}
            {...register('name', { required: 'El nombre es obligatorio' })}
          />
        </Field>
        <Field label="Descripción">
          <textarea maxLength={200} {...register('description')} />
        </Field>
        <Field label="Precio" error={errors.price?.message}>
          <input
            type="number"
            step="0.01"
            aria-invalid={Boolean(errors.price)}
            {...register('price', {
              valueAsNumber: true,
              required: 'El precio es obligatorio',
              min: { value: 0, message: 'El precio debe ser mayor o igual a 0' },
            })}
          />
        </Field>
        <Field label="Categoría" error={errors.category?.message}>
          <select
            aria-invalid={Boolean(errors.category)}
            {...register('category', { required: 'La categoría es obligatoria' })}
          >
            <option value="">Selecciona una categoría</option>
            {CATEGORIES.map((category) => (
              <option key={category}>{category}</option>
            ))}
          </select>
        </Field>
        <label>
          <input type="checkbox" {...register('state')} /> Producto activo
        </label>

        {error && <ErrorMessage message={error.message} />}

        <div className="actions">
          <button type="button" onClick={onClose}>
            Cancelar
          </button>
          <button type="submit" className="primary" disabled={isPending}>
            {isPending ? 'Guardando…' : 'Guardar'}
          </button>
        </div>
      </form>
    </Dialog>
  );
}

interface FieldProps {
  label: string;
  error?: string;
  children: ReactNode;
}

function Field({ label, error, children }: FieldProps) {
  return (
    <div>
      <label>
        {label}
        {children}
      </label>
      {error && (
        <span className="field-error" role="alert">
          {error}
        </span>
      )}
    </div>
  );
}

