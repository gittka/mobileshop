import { ApiResponse } from './types';

/**
 * Backend base (API Gateway). Every request goes through the gateway prefix
 * `http://localhost:8080/api/v1/...`.
 */
export const API_BASE = 'http://localhost:8080';

export function apiUrl(path: string): string {
  const p = path.startsWith('http')
    ? path
    : path.startsWith('/api/')
      ? path
      : `/api/${path.replace(/^\//, '')}`;
  return `${API_BASE}${p}`;
}

export class ApiEnvelopeError extends Error {
  constructor(public readonly code?: string, message?: string) {
    super(message || 'Une erreur est survenue.');
    this.name = 'ApiEnvelopeError';
  }
}

/**
 * Unwrap an `ApiResponse<T>` envelope into its `data`. Rejects when the
 * envelope reports `success === false`, carrying the backend `message`.
 */
export function unwrap<T>(envelope: ApiResponse<T>): T {
  if (!envelope || envelope.success === false) {
    throw new ApiEnvelopeError(envelope?.errorCode, envelope?.message || 'Erreur inconnue');
  }
  return envelope.data;
}

/** Human-readable error text for UI toasts. */
export function errText(err: unknown, fallback = "Une erreur est survenue."): string {
  if (err instanceof ApiEnvelopeError) return err.message;
  const anyErr = err as { error?: { message?: string; errorCode?: string }; message?: string; status?: number };
  if (anyErr?.error?.message) return anyErr.error.message;
  if (anyErr?.message && anyErr.status && anyErr.status >= 400) {
    if (anyErr.status === 401) return 'Session expirée. Veuillez vous reconnecter.';
    if (anyErr.status === 403) return 'Vous n’êtes pas autorisé à effectuer cette action.';
    if (anyErr.status === 404) return 'Ressource introuvable.';
  }
  return fallback;
}

const xafCache = new Map<string, Intl.NumberFormat>();

function xfFormatter(currency: string): Intl.NumberFormat {
  let f = xafCache.get(currency);
  if (!f) {
    f = new Intl.NumberFormat('fr-FR', {
      style: 'currency',
      currency,
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    });
    xafCache.set(currency, f);
  }
  return f;
}

/** French currency formatting in XAF. */
export function formatXAF(amount: number | null | undefined, currency?: string): string {
  if (amount === null || amount === undefined || Number.isNaN(amount)) return '—';
  const cur = currency && currency !== 'XAF' ? currency : 'XAF';
  return xfFormatter(cur).format(amount);
}
