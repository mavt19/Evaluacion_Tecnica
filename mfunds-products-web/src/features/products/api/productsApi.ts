import { request } from '../../../shared/api/httpClient';
import type { Product, ProductFilters, ProductInput, ProductPage } from '../model/product';

const URL = '/api/products';

export const productsApi = {
  list: ({ page, size, q, category, state }: ProductFilters) => {
    const params = new URLSearchParams({ page: `${page}`, size: `${size}`, q, category, state });
    return request<ProductPage>(`${URL}?${params}`);
  },
  getById: (id: number) => request<Product>(`${URL}/${id}`),
  create: (input: ProductInput) => request<Product>(URL, 'POST', input),
  update: (id: number, input: ProductInput) => request<Product>(`${URL}/${id}`, 'PUT', input),
  remove: (id: number) => request<object>(`${URL}/${id}`, 'DELETE'),
};

