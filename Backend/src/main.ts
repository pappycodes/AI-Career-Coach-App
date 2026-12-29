import 'dotenv/config';
import express from 'express';
import cors from 'cors';
import { JobController } from './jobs/job.controller';
import { PathfinderController } from './pathfinder/pathfinder.controller';
import { CareerService } from './career/career.service';
import { MpesaService } from './payments/mpesa.service';
import {
  FirebaseAuthConfigurationError,
  verifyFirebaseIdToken,
} from './auth/firebase-id-token';

// 1. Setup the Server
const app = express();
app.use(cors());              // Allow Frontend to talk to us
app.use(express.json({ limit: '128kb' }));
const PORT = 3000;

// 2. Initialize our Logic (Controllers)
const jobController = new JobController();
const pathfinderController = new PathfinderController();
const careerService = new CareerService();
const mpesaService = new MpesaService();

async function requireFirebaseUser(req: express.Request, res: express.Response, next: express.NextFunction) {
  const authorization = req.header('authorization') || '';
  const match = /^Bearer ([^\s]+)$/.exec(authorization);
  if (!match) return res.status(401).json({ error: 'A Firebase ID token is required' });
  try {
    res.locals.userId = await verifyFirebaseIdToken(match[1]);
    return next();
  } catch (error) {
    console.error('Firebase authentication failed:', error);
    if (error instanceof FirebaseAuthConfigurationError) {
      return res.status(503).json({ error: 'Authentication service is not configured' });
    }
    return res.status(401).json({ error: 'Authentication failed' });
  }
}

// ---------------------------------------------------------
// SECTION A: JOB ROUTES
// ---------------------------------------------------------

// Route: Get all jobs (with search)
app.get('/jobs', async (req, res) => {
  const keyword = req.query.keyword as string || ""; 
  const jobs = await jobController.findJobs(keyword);
  res.json(jobs);
});

// ---------------------------------------------------------
// SECTION B: PATHFINDER ROUTES (AI & Database)
// ---------------------------------------------------------

// Route: AI Career Advice (The "dumb" or "smart" text analysis)
app.post('/pathfinder',async (req, res) => {
  const { interest } = req.body;
  const result = await pathfinderController.recommend(interest || "");
  res.json(result);
});

// Route: Get List of Counties (for the Dropdown)
app.get('/locations/counties', (req, res) => {
  res.json(pathfinderController.getCounties());
});

// Route: Get Types (University vs College) based on County
app.get('/locations/types', (req, res) => {
  const county = req.query.county as string;
  res.json(pathfinderController.getTypes(county));
});

// Route: Get Institutions based on County + Type
app.get('/locations/institutions', (req, res) => {
  const { county, type } = req.query;
  res.json(pathfinderController.getInstitutions(county as string, type as string));
});

// Route: Get Courses based on Institution
app.get('/locations/courses', (req, res) => {
  const { county, type, institution } = req.query;
  res.json(pathfinderController.getCourses(county as string, type as string, institution as string));
});

// ---------------------------------------------------------
// SECTION C: START SERVER
// ---------------------------------------------------------

// Route: Simple Health Check
app.get('/', (req, res) => {
  res.send('🚀 AI Career Coach Backend is Running!');
});

app.post('/api/v1/ai/scam-check', requireFirebaseUser, async (req, res) => {
  const { text, url } = req.body ?? {};
  if (typeof text !== 'string' || text.trim().length < 20 || text.length > 20_000) {
    return res.status(400).json({ error: 'text must contain 20–20000 characters' });
  }
  if (url !== undefined && (typeof url !== 'string' || url.length > 2048)) {
    return res.status(400).json({ error: 'url must be a valid URL string' });
  }
  try {
    const result = await careerService.checkScam({ text: text.trim(), url });
    return res.json(result);
  } catch (error) {
    console.error('Scam check failed:', error);
    return res.status(502).json({ error: 'Scam analysis is temporarily unavailable' });
  }
});

app.post('/api/v1/ai/cv-tailor', requireFirebaseUser, async (req, res) => {
  const { profile, targetJob, evidence } = req.body ?? {};
  if (
    typeof profile !== 'string' || profile.length < 10 || profile.length > 20_000 ||
    typeof targetJob !== 'string' || targetJob.length < 10 || targetJob.length > 20_000 ||
    !Array.isArray(evidence) || evidence.length > 20 ||
    evidence.some((item: unknown) => typeof item !== 'string' || item.length > 1_000)
  ) {
    return res.status(400).json({ error: 'profile, targetJob, and evidence are required within limits' });
  }
  try {
    return res.json(await careerService.tailorCv({ profile, targetJob, evidence }));
  } catch (error) {
    console.error('CV tailoring failed:', error);
    return res.status(502).json({ error: 'CV tailoring is temporarily unavailable' });
  }
});

app.post('/api/v1/ai/interview/grade', requireFirebaseUser, async (req, res) => {
  const { role, question, transcript, wordsPerMinute, fillerCount, durationSeconds } = req.body ?? {};
  if (
    typeof role !== 'string' || role.length > 200 ||
    typeof question !== 'string' || question.length > 1_000 ||
    typeof transcript !== 'string' || transcript.length < 10 || transcript.length > 20_000 ||
    !Number.isFinite(wordsPerMinute) || !Number.isFinite(fillerCount) ||
    !Number.isFinite(durationSeconds)
  ) {
    return res.status(400).json({ error: 'Invalid interview grading request' });
  }
  try {
    return res.json(await careerService.gradeInterview({
      role, question, transcript, wordsPerMinute, fillerCount, durationSeconds,
    }));
  } catch (error) {
    console.error('Interview grading failed:', error);
    return res.status(502).json({ error: 'Interview grading is temporarily unavailable' });
  }
});

app.post('/api/v1/ai/skill-gap-project', requireFirebaseUser, async (req, res) => {
  const { role, missingSkills, stack } = req.body ?? {};
  if (
    typeof role !== 'string' || role.length > 200 ||
    !Array.isArray(missingSkills) || !Array.isArray(stack) ||
    [...missingSkills, ...stack].some((item: unknown) => typeof item !== 'string' || item.length > 100)
  ) {
    return res.status(400).json({ error: 'Invalid skill-gap project request' });
  }
  try {
    return res.json(await careerService.suggestProject({ role, missingSkills, stack }));
  } catch (error) {
    console.error('Skill-gap project generation failed:', error);
    return res.status(502).json({ error: 'Project generation is temporarily unavailable' });
  }
});

app.post('/api/v1/payments/mpesa/stk-push', requireFirebaseUser, async (req, res) => {
  const { phone, packId, idempotencyKey } = req.body ?? {};
  if (
    typeof phone !== 'string' || typeof packId !== 'string' ||
    typeof idempotencyKey !== 'string'
  ) {
    return res.status(400).json({ error: 'phone, packId, and idempotencyKey are required' });
  }
  try {
    return res.status(202).json(await mpesaService.startCheckout({
      userId: res.locals.userId,
      phone,
      packId,
      idempotencyKey,
    }));
  } catch (error) {
    const message = error instanceof Error ? error.message : 'Payment request failed';
    const badRequest = message.startsWith('Enter a valid') ||
      message.startsWith('Unknown') || message.startsWith('A valid');
    console.error('M-Pesa checkout failed:', message);
    return res.status(badRequest ? 400 : 502).json({
      error: badRequest ? message : 'Payment service is temporarily unavailable',
    });
  }
});

app.get('/api/v1/payments/mpesa/:checkoutRequestId', requireFirebaseUser, (req, res) => {
  const checkoutRequestId = req.params.checkoutRequestId;
  if (typeof checkoutRequestId !== 'string') {
    return res.status(400).json({ error: 'Invalid checkout request ID' });
  }
  const status = mpesaService.getStatus(checkoutRequestId, res.locals.userId);
  if (!status) return res.status(404).json({ error: 'Checkout not found' });
  return res.json(status);
});

app.post('/api/v1/payments/mpesa/callback', (req, res) => {
  const result = mpesaService.acceptCallback(req.body);
  if (!result.accepted) return res.status(400).json({ error: result.reason });
  return res.json({ received: true });
});

app.listen(PORT, () => {
  console.log(`Server is running on http://localhost:${PORT}`);
});