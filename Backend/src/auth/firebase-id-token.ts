import axios from 'axios';
import { createVerify } from 'crypto';

interface FirebaseTokenClaims {
  aud?: string;
  auth_time?: number;
  exp?: number;
  iat?: number;
  iss?: string;
  sub?: string;
  user_id?: string;
}

interface CertificateCache {
  expiresAt: number;
  keys: Record<string, string>;
}

export class FirebaseAuthConfigurationError extends Error {}

let certificateCache: CertificateCache | undefined;

function decodeSegment<T>(segment: string): T {
  return JSON.parse(Buffer.from(segment, 'base64url').toString('utf8')) as T;
}

async function getCertificates(): Promise<Record<string, string>> {
  if (certificateCache && certificateCache.expiresAt > Date.now()) return certificateCache.keys;
  const response = await axios.get<Record<string, string>>(
    'https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com',
    { timeout: 5_000 },
  );
  const cacheControl = String(response.headers['cache-control'] || '');
  const maxAge = Number(cacheControl.match(/max-age=(\d+)/)?.[1] || 300);
  certificateCache = {
    keys: response.data,
    expiresAt: Date.now() + Math.max(30, maxAge) * 1_000,
  };
  return certificateCache.keys;
}

export async function verifyFirebaseIdToken(token: string): Promise<string> {
  const segments = token.split('.');
  if (segments.length !== 3) throw new Error('Invalid bearer token');
  const header = decodeSegment<{ alg?: string; kid?: string }>(segments[0]);
  const claims = decodeSegment<FirebaseTokenClaims>(segments[1]);
  const projectId = process.env.FIREBASE_PROJECT_ID;
  if (!projectId) throw new FirebaseAuthConfigurationError('Firebase authentication is not configured');
  if (header.alg !== 'RS256' || !header.kid) throw new Error('Unsupported bearer token');

  const nowSeconds = Math.floor(Date.now() / 1_000);
  const subject = claims.sub || claims.user_id;
  if (
    claims.aud !== projectId ||
    claims.iss !== `https://securetoken.google.com/${projectId}` ||
    !subject ||
    subject.length > 128 ||
    !claims.exp || claims.exp <= nowSeconds ||
    !claims.iat || claims.iat > nowSeconds + 60 ||
    !claims.auth_time || claims.auth_time > nowSeconds + 60
  ) {
    throw new Error('Invalid or expired Firebase ID token');
  }

  const certificate = (await getCertificates())[header.kid];
  if (!certificate) {
    certificateCache = undefined;
    throw new Error('Unknown Firebase signing key');
  }
  const verifier = createVerify('RSA-SHA256');
  verifier.update(`${segments[0]}.${segments[1]}`);
  verifier.end();
  if (!verifier.verify(certificate, Buffer.from(segments[2], 'base64url'))) {
    throw new Error('Invalid Firebase token signature');
  }
  return subject;
}
