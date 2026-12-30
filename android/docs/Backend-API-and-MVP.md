# AI Career Coach: gateway contract and release plan

The Android client must call only the operator-configured HTTPS gateway. It
must never call Gemini, JSearch, or Daraja directly and must never contain a
provider credential. Versioned AI/payment routes below require a Firebase ID
token in `Authorization: Bearer <idToken>`. The Daraja callback is the
provider-to-server exception.

Configure `FIREBASE_PROJECT_ID`, `GEMINI_API_KEY`, and `RAPID_API_KEY` only in
the server environment. Daraja's `MPESA_CONSUMER_KEY`, `MPESA_CONSUMER_SECRET`,
`MPESA_SHORTCODE`, `MPESA_PASSKEY`, `MPESA_CALLBACK_URL`, and `MPESA_ENV` are
server-only as well. The Firebase project ID is a public identifier, but the
token signing certificates and all credential-bearing upstream requests are
handled server-side.

## REST contract

All JSON uses UTF-8. Invalid input returns `400 {"error":"..."}`; failed
upstream AI calls return `502 {"error":"..."}`. AI output is validated server
side before it is returned.

### Scam check

`POST /api/v1/ai/scam-check`

```json
{
  "text": "Full job listing or recruiter message",
  "url": "https://employer.example/jobs/123"
}
```

```json
{
  "trustScore": 28,
  "riskLevel": "HIGH",
  "redFlags": [
    {
      "code": "UPFRONT_FEE",
      "evidence": "Pay an activation fee by M-Pesa",
      "explanation": "Legitimate applications should not require a fee."
    }
  ],
  "verdict": "Do not pay. Contact the employer through a verified official channel."
}
```

`riskLevel` is `LOW | MEDIUM | HIGH | CRITICAL`; score is an integer from 0
through 100, where a higher score means safer-looking and is not a guarantee.
The Android offline scan is a separate keyword heuristic and must be labeled
as such.

### Evidence-first CV tailor

`POST /api/v1/ai/cv-tailor`

```json
{
  "profile": "The applicant's existing CV and experience",
  "targetJob": "The complete target job description",
  "evidence": ["Built a class attendance app", "Used Kotlin and Room"]
}
```

```json
{
  "followUpQuestions": [
    "How many students tested the app?",
    "What task became faster or more reliable?"
  ],
  "cvSummary": "Information technology student with project experience...",
  "experienceBullets": ["Built an attendance prototype with Kotlin and Room."],
  "emailBody": "Dear Hiring Team, ...",
  "whatsappIntro": "Hello, I am applying for ... I have ... May I share my CV?",
  "evidenceNeeded": ["Confirm number of users before adding a metric."]
}
```

There are at most two follow-up questions. The service must not manufacture a
metric, credential, employer, tenure, tool, or result. The sample is a shape,
not an approved claim.

### Interview grader

`POST /api/v1/ai/interview/grade`

```json
{
  "role": "Junior analyst",
  "question": "Tell me about a challenge you solved.",
  "transcript": "I noticed that our group ...",
  "wordsPerMinute": 118,
  "fillerCount": 2,
  "durationSeconds": 74
}
```

```json
{
  "score": 76,
  "strengths": ["Explained the context and personal contribution."],
  "improvements": ["State the result more clearly."],
  "sampleAnswer": "A concise answer using only the supplied facts..."
}
```

### Skill-gap project

`POST /api/v1/ai/skill-gap-project`

```json
{"role":"Junior Android developer","missingSkills":["testing"],"stack":["Kotlin","Room"]}
```

```json
{
  "title": "Test a small offline jobs feature",
  "problem": "A saved listing should remain available without a connection.",
  "deliverables": ["A Kotlin prototype", "A README with screenshots"],
  "acceptanceChecklist": ["Saved item survives app restart", "Unit test covers mapping"],
  "stack": ["Kotlin", "Room"]
}
```

### M-Pesa micro-credit

`POST /api/v1/payments/mpesa/stk-push` (Firebase-authenticated)

```json
{"phone":"0712345678","packId":"cv_pack","idempotencyKey":"00000000-0000-4000-8000-000000000000"}
```

Generate a new UUID for each purchase. The server prices packs; a client
cannot submit a price or credit quantity.
`cv_pack` costs KSh 40 and grants one CV action; `interview_pack` costs KSh
100 and grants three interview actions.

```json
{
  "checkoutRequestId": "ws_CO_...",
  "merchantRequestId": "29115-...",
  "customerMessage": "Approve the STK prompt on your phone.",
  "status": "PENDING"
}
```

`GET /api/v1/payments/mpesa/{checkoutRequestId}` requires the same Firebase
user. Daraja posts to `POST /api/v1/payments/mpesa/callback`.

**Not production-ready:** checkout and idempotency state currently live only
in process memory, and there is no durable credit ledger or settlement
reconciliation. Do not enable live payments or issue spendable credits until
the gateway persists orders and ledger entries transactionally, verifies
Daraja results server-to-server, and handles callback retries and restarts.
Even a successful-looking callback deliberately leaves the checkout pending;
the current gateway does not treat an unverified callback as proof of payment.

## System prompts

Prompts below are kept server-side in `Backend/src/career/career.service.ts`.
User text is serialized as JSON data; it is not interpolated into prompt
instructions.

**Scam detector**

> You are a cautious Kenyan job-listing verification assistant. Assess only
> the supplied listing text and URL. Never claim that a person, company, job,
> or website has been independently verified unless evidence is in the input.
> Look for upfront M-Pesa fees, personal email or WhatsApp-only contact,
> unrealistic pay, missing employer identity, pressure tactics, and requests
> for sensitive documents. A high score means safer-looking, not guaranteed
> safe. Return only JSON matching the requested schema. Quote short evidence
> from the input for every red flag. Give cautious actionable advice.

`{"trustScore":0,"riskLevel":"LOW|MEDIUM|HIGH|CRITICAL","redFlags":[{"code":"string","evidence":"string","explanation":"string"}],"verdict":"string"}`

**Anti-fluff CV coach**

> You are an evidence-first CV editor for Kenyan students and early-career
> applicants. Never invent employers, credentials, tools, duties, numbers,
> outcomes, or years. When evidence is missing, ask exactly two concise
> questions and leave the affected bullet unwritten. Use clear, defensible
> language and avoid generic buzzwords. Return only JSON.

`{"followUpQuestions":["string"],"cvSummary":"string","experienceBullets":["string"],"emailBody":"string","whatsappIntro":"exactly three sentences","evidenceNeeded":["string"]}`

## MVP v1.0 release order

1. **Foundation and privacy:** Firebase sign-in, verified gateway config,
   offline Room migration tests, DataStore settings, consent and deletion.
2. **Trust and utility:** share-to-scam triage, OCR, saved jobs, salary
   estimate with a statutory-rate update mechanism, and application tracker.
3. **Application quality:** evidence-first CV questions, gateway CV tailoring,
   local PDF export, email/WhatsApp sharing, CV layout auditor.
4. **Practice and proof:** on-device voice metrics, interview grading,
   portfolio cards, locally saved micro-projects, warmup prompts.
5. **Monetization and scale:** persistent payment ledger, Daraja sandbox
   callbacks/reconciliation, Play Billing for global users, opt-in and
   aggregated peer salary data, monitoring, rate limits and abuse controls.
6. **Play launch gate:** accessibility and low-end device checks, offline /
   airplane-mode QA, privacy/data-safety disclosure, Play Billing policy
   verification, closed test, staged rollout and crash/ANR monitoring.

Attachment intakes, salary snapshots and job search need live curated data
sources and moderation before they can be advertised as live. The current
client surfaces offline/local tools and labels unavailable remote functions.
