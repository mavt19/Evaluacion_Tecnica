import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ProductsPage } from './features/products/components/ProductsPage';
import { shouldRetry } from './shared/api/httpClient';

const queryClient = new QueryClient({
  defaultOptions: { queries: { retry: shouldRetry } },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <ProductsPage />
    </QueryClientProvider>
  );
}

