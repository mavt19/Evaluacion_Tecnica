interface ApiResponse<T> {
  data: T;
  notifications: { description: string }[];
}

export class ApiError extends Error {
  status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export function shouldRetry(failureCount: number, error: Error) {
  const isClientError = error instanceof ApiError && error.status < 500;
  return !isClientError && failureCount < 2;
}

function simulateLatency() {
  const delay = 300 + Math.random() * 500;
  return new Promise((resolve) => setTimeout(resolve, delay));
}

export async function request<T>(url: string, method = 'GET', body?: unknown): Promise<T> {
  if (import.meta.env.MODE === 'development') {
    await simulateLatency();
  }

  const response = await fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  }).catch(() => {
    throw new ApiError(503, 'No se pudo conectar con el servidor');
  });

  const json = (await response.json().catch(() => null)) as ApiResponse<T> | null;

  if (!response.ok || !json) {
    const detail = json?.notifications.map((item) => item.description).join('. ');
    throw new ApiError(response.status, detail || 'El servicio no está disponible');
  }

  return json.data;
}

