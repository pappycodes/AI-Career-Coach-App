import axios from 'axios';

const CREDIT_PACKS: Record<string, { amount: number; credits: number; description: string }> = {
  cv_pack: { amount: 40, credits: 1, description: 'Tailored CV pack' },
  interview_pack: { amount: 100, credits: 3, description: 'Three-role interview pack' },
};

interface PendingCheckout {
  userId: string;
  checkoutRequestId: string;
  merchantRequestId: string;
  phone: string;
  amount: number;
  packId: string;
  createdAt: number;
}

const pending = new Map<string, PendingCheckout>();
const byIdempotencyKey = new Map<string, string>();
const checkoutStatuses = new Map<string, {
  status: 'PENDING' | 'SUCCEEDED' | 'FAILED';
  packId: string;
  userId: string;
  receipt?: string | null;
}>();

function darajaBaseUrl(): string {
  return process.env.MPESA_ENV === 'production'
    ? 'https://api.safaricom.co.ke'
    : 'https://sandbox.safaricom.co.ke';
}

function requiredEnv(name: string): string {
  const value = process.env[name];
  if (!value) throw new Error(`Payment service is not configured: ${name}`);
  return value;
}

function normalizePhone(phone: string): string {
  const digits = phone.replace(/[\s+-]/g, '');
  const normalized = digits.startsWith('0') ? `254${digits.slice(1)}` : digits;
  if (!/^254[17]\d{8}$/.test(normalized)) throw new Error('Enter a valid Kenyan mobile number');
  return normalized;
}

function darajaTimestamp(): string {
  const nairobiTime = new Date(Date.now() + 3 * 60 * 60 * 1_000);
  const twoDigits = (value: number) => value.toString().padStart(2, '0');
  return [
    nairobiTime.getUTCFullYear(),
    twoDigits(nairobiTime.getUTCMonth() + 1),
    twoDigits(nairobiTime.getUTCDate()),
    twoDigits(nairobiTime.getUTCHours()),
    twoDigits(nairobiTime.getUTCMinutes()),
    twoDigits(nairobiTime.getUTCSeconds()),
  ].join('');
}

export class MpesaService {
  async startCheckout(input: {
    userId: string;
    phone: string;
    packId: string;
    idempotencyKey: string;
  }) {
    const pack = CREDIT_PACKS[input.packId];
    if (!pack) throw new Error('Unknown credit pack');
    if (!/^[\w-]{12,100}$/.test(input.idempotencyKey)) {
      throw new Error('A valid idempotency key is required');
    }
    const phone = normalizePhone(input.phone);
    const idempotencyKey = `${input.userId}:${input.idempotencyKey}`;
    const existingId = byIdempotencyKey.get(idempotencyKey);
    if (existingId) {
      const existing = pending.get(existingId);
      if (existing) {
        if (existing.userId !== input.userId || existing.phone !== phone || existing.packId !== input.packId) {
          throw new Error('Idempotency key was already used for a different request');
        }
        return {
          checkoutRequestId: existing.checkoutRequestId,
          merchantRequestId: existing.merchantRequestId,
          customerMessage: 'Approve the STK prompt on your phone.',
          status: 'PENDING' as const,
        };
      }
      const completed = checkoutStatuses.get(existingId);
      if (completed) throw new Error('This idempotency key already has a completed checkout');
    }

    const key = Buffer.from(
      `${requiredEnv('MPESA_CONSUMER_KEY')}:${requiredEnv('MPESA_CONSUMER_SECRET')}`,
    ).toString('base64');
    const tokenResponse = await axios.get(`${darajaBaseUrl()}/oauth/v1/generate?grant_type=client_credentials`, {
      headers: { Authorization: `Basic ${key}` },
      timeout: 10_000,
    });
    const timestamp = darajaTimestamp();
    const shortcode = requiredEnv('MPESA_SHORTCODE');
    const password = Buffer.from(
      `${shortcode}${requiredEnv('MPESA_PASSKEY')}${timestamp}`,
    ).toString('base64');

    const response = await axios.post(
      `${darajaBaseUrl()}/mpesa/stkpush/v1/processrequest`,
      {
        BusinessShortCode: shortcode,
        Password: password,
        Timestamp: timestamp,
        TransactionType: process.env.MPESA_TRANSACTION_TYPE || 'CustomerPayBillOnline',
        Amount: pack.amount,
        PartyA: phone,
        PartyB: shortcode,
        PhoneNumber: phone,
        CallBackURL: requiredEnv('MPESA_CALLBACK_URL'),
        AccountReference: `AICAREER-${input.packId}`,
        TransactionDesc: pack.description,
      },
      {
        headers: { Authorization: `Bearer ${tokenResponse.data.access_token}` },
        timeout: 15_000,
      },
    );

    const checkoutRequestId = response.data.CheckoutRequestID as string;
    const merchantRequestId = response.data.MerchantRequestID as string;
    if (!checkoutRequestId || !merchantRequestId) throw new Error('Daraja did not return checkout identifiers');
    pending.set(checkoutRequestId, {
      userId: input.userId,
      checkoutRequestId,
      merchantRequestId,
      phone,
      amount: pack.amount,
      packId: input.packId,
      createdAt: Date.now(),
    });
    byIdempotencyKey.set(idempotencyKey, checkoutRequestId);
    checkoutStatuses.set(checkoutRequestId, {
      status: 'PENDING',
      packId: input.packId,
      userId: input.userId,
    });
    return {
      checkoutRequestId,
      merchantRequestId,
      customerMessage: response.data.CustomerMessage || 'Approve the STK prompt on your phone.',
      status: 'PENDING' as const,
    };
  }

  acceptCallback(payload: any) {
    const callback = payload?.Body?.stkCallback;
    const checkoutRequestId = callback?.CheckoutRequestID;
    const transaction = pending.get(checkoutRequestId);
    if (!transaction) return { accepted: false, reason: 'unknown_checkout' };

    const resultCode = Number(callback?.ResultCode);
    if (resultCode === 0) {
      const metadata = callback?.CallbackMetadata?.Item;
      const amount = Number(metadata?.find((item: any) => item.Name === 'Amount')?.Value);
      const phone = String(metadata?.find((item: any) => item.Name === 'PhoneNumber')?.Value || '');
      if (amount !== transaction.amount || phone !== transaction.phone) {
        return { accepted: false, reason: 'callback_mismatch' };
      }
      return {
        accepted: true,
        status: 'PENDING',
        message: 'Callback matched; server-side settlement verification is still required.',
      };
    }

    pending.delete(checkoutRequestId);
    checkoutStatuses.set(checkoutRequestId, {
      status: 'FAILED',
      packId: transaction.packId,
      userId: transaction.userId,
    });
    return { accepted: true, status: 'FAILED', resultCode };
  }

  getStatus(checkoutRequestId: string, userId: string) {
    const status = checkoutStatuses.get(checkoutRequestId);
    if (!status || status.userId !== userId) return null;
    const { userId: _userId, ...publicStatus } = status;
    return publicStatus;
  }
}
