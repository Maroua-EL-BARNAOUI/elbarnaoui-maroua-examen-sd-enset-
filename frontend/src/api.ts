import { accessToken } from './auth';

const gateway = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');

export class ApiError extends Error {
  constructor(public readonly status: number, message: string) {
    super(message);
    this.name = 'ApiError';
  }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  try {
    const token = await accessToken();
    if (token) headers.set('Authorization', 'Bearer ' + token);
  } catch {
    throw new ApiError(401, 'Votre session a expiré. Reconnectez-vous.');
  }
  headers.set('Accept', 'application/json, application/problem+json');
  if (options.body) {
    headers.set('Content-Type', 'application/json');
  }
  let response: Response;
  try {
    response = await fetch(gateway + path, { ...options, headers });
  } catch {
    throw new ApiError(0, 'La passerelle est indisponible. Vérifiez que les services sont démarrés.');
  }
  if (!response.ok) {
    const problem = await response.json().catch(() => null) as { detail?: string; message?: string } | null;
    throw new ApiError(response.status, problem?.detail || problem?.message ||
      'La requête a échoué (HTTP ' + response.status + ').');
  }
  return response.status === 204 ? undefined as T : response.json() as Promise<T>;
}

export function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : 'Une erreur inattendue est survenue.';
}

export async function waitForProjection(check: () => Promise<boolean>): Promise<void> {
  for (let attempt = 0; attempt < 12; attempt++) {
    try {
      if (await check()) {
        return;
      }
    } catch (error) {
      if (!(error instanceof ApiError) || error.status !== 404) {
        throw error;
      }
    }
    await new Promise(resolve => setTimeout(resolve, 300));
  }
  throw new Error('La commande a été acceptée. Utilisez Actualiser après la mise à jour de la projection.');
}

export type PersonType = 'PHYSIQUE' | 'MORALE';

export type BeneficiaryDraft = {
  nom: string;
  prenom: string;
  rib: string;
  typePersonne: PersonType;
};
export type Beneficiary = BeneficiaryDraft & { id: string };

export type TransferType = 'NORMAL' | 'INSTANTANE';
export type TransferStatus = 'PENDING' | 'EXECUTED' | 'REJECTED' | 'CANCELED';
export type TransferAction = 'execute' | 'reject' | 'cancel';
export type Transfer = {
  id: string;
  beneficiaryId: string;
  ribSource: string;
  montant: number;
  description: string | null;
  date: string;
  type: TransferType;
  etat: TransferStatus;
};
export type TransferDraft = {
  beneficiaryId: string;
  ribSource: string;
  montant: string;
  description: string;
  type: TransferType;
};
export type BankEvent = { sequence: number; timestamp: string; type: string; data: unknown };

const beneficiaryApi = '/api/beneficiaries';
const transferApi = '/api/transfers';

export const banking = {
  beneficiaries: () => api<Beneficiary[]>(beneficiaryApi + '/queries/all'),
  beneficiary: (id: string) => api<Beneficiary>(beneficiaryApi + '/queries/' + id),
  createBeneficiary: (draft: BeneficiaryDraft) => api<{ id: string }>(beneficiaryApi + '/commands/create', {
    method: 'POST', body: JSON.stringify(draft),
  }),
  updateBeneficiary: (id: string, draft: BeneficiaryDraft) => api<void>(beneficiaryApi + '/commands/' + id, {
    method: 'PUT', body: JSON.stringify(draft),
  }),
  deleteBeneficiary: (id: string) => api<void>(beneficiaryApi + '/commands/' + id, { method: 'DELETE' }),
  transfers: () => api<Transfer[]>(transferApi + '/queries/all'),
  transfer: (id: string) => api<Transfer>(transferApi + '/queries/' + id),
  createTransfer: (draft: TransferDraft) => api<{ id: string }>(transferApi + '/commands/create', {
    method: 'POST', body: JSON.stringify(draft),
  }),
  actOnTransfer: (id: string, action: TransferAction) =>
    api<void>(transferApi + '/commands/' + id + '/' + action, { method: 'PUT' }),
  transferEvents: (id: string) => api<BankEvent[]>(transferApi + '/queries/' + id + '/events'),
};
