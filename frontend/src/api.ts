export type Role = 'CANDIDATE' | 'ADMIN';

export type User = {
  id: number;
  email: string;
  fullName: string;
  role: Role;
  credits: number;
  createdAt: string;
};

export type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  user: User;
};

export type AnalysisSummary = {
  id: number;
  fileName: string;
  candidateName: string | null;
  predictedField: string | null;
  candidateLevel: string | null;
  resumeScore: number;
  noOfPages: number;
  createdAt: string;
};

export type AnalysisDetail = AnalysisSummary & {
  candidateEmail: string | null;
  mobileNumber: string | null;
  skills: string[];
  recommendedSkills: string[];
  recommendedCourses: Array<{ name: string; url: string }>;
  scoreBreakdown: Array<{ section: string; matched: boolean; points: number }>;
};

export type CreditPackage = {
  id: number;
  name: string;
  credits: number;
  priceCents: number;
  currency: string;
};

export type Purchase = {
  id: number;
  packageId: number;
  credits: number;
  amountCents: number;
  currency: string;
  status: string;
  createdAt: string;
};

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

export class ApiError extends Error {
  code: string;
  status: number;

  constructor(status: number, code: string, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}

export class NetworkError extends Error {
  constructor(message: string) {
    super(message);
  }
}

export async function api<T>(path: string, options: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(options.headers);
  if (!(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }
  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  } catch (error) {
    throw new NetworkError(`Cannot reach backend at ${API_BASE_URL}. Check that Spring Boot is running and CORS allows this frontend origin.`);
  }
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    const error = body?.error;
    throw new ApiError(response.status, error?.code ?? 'REQUEST_FAILED', error?.message ?? 'Request failed');
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

export function formatMoney(cents: number, currency: string) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency }).format(cents / 100);
}
