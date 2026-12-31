import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { productsApi } from '../api/productsApi';
import type { Product } from '../model/product';
import { ProductsPage } from './ProductsPage';

vi.mock('../api/productsApi');
const api = vi.mocked(productsApi);

const product: Product = {
  id: 1,
  code: 'ACC0001',
  name: 'Cuenta Digital',
  description: null,
  price: 10,
  category: 'Cuenta',
  reg_date: '2025-12-01T15:00:00Z',
  mod_date: null,
  state: true,
};

function renderPage() {
  const queryClient = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  render(
    <QueryClientProvider client={queryClient}>
      <ProductsPage />
    </QueryClientProvider>,
  );
  return userEvent.setup();
}

describe('ProductsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    api.list.mockImplementation(async ({ page, size }) => ({
      content: [product],
      page,
      size,
      total_elements: 6,
      total_pages: 2,
    }));
  });

  it('muestra la carga, el listado y cambia de página', async () => {
    const user = renderPage();
    expect(screen.getByText('Cargando productos…')).toBeInTheDocument();
    expect(await screen.findByText('Cuenta Digital')).toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: 'Siguiente' }));

    expect(await screen.findByText('Página 2 de 2 (6 en total)')).toBeInTheDocument();
  });

  it('busca una sola vez cuando se termina de escribir', async () => {
    const user = renderPage();
    await user.type(screen.getByLabelText('Buscar por nombre'), 'sueldo');

    await waitFor(() =>
      expect(api.list).toHaveBeenLastCalledWith(expect.objectContaining({ q: 'sueldo' })),
    );
    expect(api.list).toHaveBeenCalledTimes(2);
  });

  it('filtra por categoría y estado, y muestra el estado vacío', async () => {
    const user = renderPage();
    await screen.findByText('Cuenta Digital');
    api.list.mockResolvedValue({
      content: [],
      page: 1,
      size: 5,
      total_elements: 0,
      total_pages: 0,
    });

    await user.selectOptions(screen.getByLabelText('Categoría'), 'Tarjeta');
    await user.selectOptions(screen.getByLabelText('Estado'), 'Inactivo');

    expect(await screen.findByText('No se encontraron productos.')).toBeInTheDocument();
    expect(api.list).toHaveBeenLastCalledWith(
      expect.objectContaining({ category: 'Tarjeta', state: 'false' }),
    );
  });

  it('muestra el error y permite reintentar', async () => {
    api.list.mockRejectedValueOnce(new Error('Servicio caído'));
    const user = renderPage();
    expect(await screen.findByRole('alert')).toHaveTextContent('Servicio caído');

    await user.click(screen.getByRole('button', { name: 'Reintentar' }));

    expect(await screen.findByText('Cuenta Digital')).toBeInTheDocument();
  });

  it('muestra el detalle con sus fechas', async () => {
    api.getById.mockResolvedValue(product);
    const user = renderPage();
    await user.click(await screen.findByRole('button', { name: 'Ver Cuenta Digital' }));

    expect(await screen.findByText(/1\/12\/2025/)).toBeInTheDocument();
    expect(screen.getByText('Sin modificaciones')).toBeInTheDocument();
  });

  it('valida el formulario antes de crear', async () => {
    const user = renderPage();
    await user.click(screen.getByRole('button', { name: 'Nuevo producto' }));
    await user.type(screen.getByLabelText('Precio'), '-1');
    await user.click(screen.getByRole('button', { name: 'Guardar' }));

    expect(await screen.findByText('El código es obligatorio')).toBeInTheDocument();
    expect(screen.getByText('El nombre es obligatorio')).toBeInTheDocument();
    expect(screen.getByText('El precio debe ser mayor o igual a 0')).toBeInTheDocument();
    expect(api.create).not.toHaveBeenCalled();
  });

  it('crea un producto y avisa', async () => {
    api.create.mockResolvedValue(product);
    const user = renderPage();
    await user.click(screen.getByRole('button', { name: 'Nuevo producto' }));
    const form = screen.getByRole('dialog');
    await user.type(screen.getByLabelText('Código'), 'NEW1');
    await user.type(screen.getByLabelText('Nombre'), 'Cuenta Joven');
    await user.type(screen.getByLabelText('Precio'), '15.5');
    await user.selectOptions(form.querySelector('select')!, 'Cuenta');
    await user.click(screen.getByRole('button', { name: 'Guardar' }));

    expect(await screen.findByText('Producto guardado')).toBeInTheDocument();
    expect(api.create).toHaveBeenCalledWith({
      code: 'NEW1',
      name: 'Cuenta Joven',
      description: '',
      price: 15.5,
      category: 'Cuenta',
      state: true,
    });
  });

  it('edita un producto con sus datos cargados', async () => {
    api.update.mockResolvedValue(product);
    const user = renderPage();
    await user.click(await screen.findByRole('button', { name: 'Editar Cuenta Digital' }));
    const name = screen.getByLabelText('Nombre');
    expect(name).toHaveValue('Cuenta Digital');

    await user.clear(name);
    await user.type(name, 'Cuenta Plus');
    await user.click(screen.getByRole('button', { name: 'Guardar' }));

    expect(await screen.findByText('Producto guardado')).toBeInTheDocument();
    expect(api.update).toHaveBeenCalledWith(
      1,
      expect.objectContaining({ code: 'ACC0001', name: 'Cuenta Plus', category: 'Cuenta' }),
    );
  });

  it('elimina tras un error y vuelve a la página anterior si queda vacía', async () => {
    api.remove.mockRejectedValueOnce(new Error('Servicio caído')).mockResolvedValueOnce({});
    const user = renderPage();
    await user.click(await screen.findByRole('button', { name: 'Siguiente' }));
    await screen.findByText('Página 2 de 2 (6 en total)');

    await user.click(screen.getByRole('button', { name: 'Eliminar Cuenta Digital' }));
    await user.click(screen.getByRole('button', { name: 'Eliminar' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Servicio caído');
    await user.click(screen.getByRole('button', { name: 'Reintentar' }));

    expect(await screen.findByText('Producto eliminado')).toBeInTheDocument();
    expect(await screen.findByText('Página 1 de 2 (6 en total)')).toBeInTheDocument();
  });
});

