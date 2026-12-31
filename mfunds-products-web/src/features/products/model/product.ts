export interface Product {
  id: number;
  code: string;
  name: string;
  description: string | null;
  price: number;
  category: string;
  reg_date: string;
  mod_date: string | null;
  state: boolean;
}

export type ProductInput = Omit<Product, 'id' | 'reg_date' | 'mod_date'>;

export interface ProductPage {
  content: Product[];
  page: number;
  size: number;
  total_elements: number;
  total_pages: number;
}

export interface ProductFilters {
  page: number;
  size: number;
  q: string;
  category: string;
  state: string;
}

export const CATEGORIES = ['Cuenta', 'Crédito', 'Tarjeta', 'Fondo Mutuo'];

