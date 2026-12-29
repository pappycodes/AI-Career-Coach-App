const assert = require('node:assert/strict');
const test = require('node:test');
const { verifyFirebaseIdToken } = require('../dist/auth/firebase-id-token.js');
const { MpesaService } = require('../dist/payments/mpesa.service.js');

test('Firebase token verifier rejects malformed bearer tokens', async () => {
  await assert.rejects(
    verifyFirebaseIdToken('not-a-jwt'),
    /Invalid bearer token/,
  );
});

test('M-Pesa checkout rejects unknown pack IDs before provider calls', async () => {
  const service = new MpesaService();
  await assert.rejects(
    service.startCheckout({
      userId: 'test-user',
      phone: '0712345678',
      packId: 'client-selected-price',
      idempotencyKey: 'checkout-test-key-0001',
    }),
    /Unknown credit pack/,
  );
});

test('M-Pesa checkout rejects invalid phone numbers before provider calls', async () => {
  const service = new MpesaService();
  await assert.rejects(
    service.startCheckout({
      userId: 'test-user',
      phone: '12345',
      packId: 'cv_pack',
      idempotencyKey: 'checkout-test-key-0002',
    }),
    /valid Kenyan mobile number/,
  );
});
