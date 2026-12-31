import { afterEach, describe, expect, it, vi } from 'vitest';
import { ApiError, request, shouldRetry } from './httpClient';

const mockResponse = (status: number, body: unknown) =>
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(Response.json(body, { status })));

describe('httpClient', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('devuelve el contenido de data', async () => {
    mockResponse(200, { data: { id: 1 }, notifications: [] });

    await expect(request('/api/products/1')).resolves.toEqual({ id: 1 });
  });

  it('lanza un error con el detalle de las notificaciones', async () => {
    mockResponse(409, { data: {}, notifications: [{ description: 'Código repetido' }] });

    await expect(request('/api/products', 'POST', {})).rejects.toMatchObject({
      status: 409,
      message: 'Código repetido',
    });
  });

  it('informa cuando no hay conexión', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));

    await expect(request('/api/products')).rejects.toThrow('No se pudo conectar con el servidor');
  });

  it('reintenta solo las fallas del servidor, hasta 2 veces', () => {
    expect(shouldRetry(0, new ApiError(503, ''))).toBe(true);
    expect(shouldRetry(2, new ApiError(503, ''))).toBe(false);
    expect(shouldRetry(0, new ApiError(404, ''))).toBe(false);
  });
});

