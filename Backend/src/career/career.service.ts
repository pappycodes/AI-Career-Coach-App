import { GoogleGenerativeAI } from '@google/generative-ai';

export type RiskLevel = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface ScamCheckResult {
  trustScore: number;
  riskLevel: RiskLevel;
  redFlags: Array<{ code: string; evidence: string; explanation: string }>;
  verdict: string;
}

export interface TailoredApplicationPack {
  followUpQuestions: string[];
  cvSummary: string;
  experienceBullets: string[];
  emailBody: string;
  whatsappIntro: string;
  evidenceNeeded: string[];
}

function requireString(value: unknown, field: string): asserts value is string {
  if (typeof value !== 'string') throw new Error(`AI response omitted ${field}`);
}

function requireStringArray(value: unknown, field: string): asserts value is string[] {
  if (!Array.isArray(value) || value.some((entry) => typeof entry !== 'string')) {
    throw new Error(`AI response returned invalid ${field}`);
  }
}

const SCAM_SYSTEM_PROMPT = `You are a cautious Kenyan job-listing verification assistant.
Assess only the supplied listing text and URL. Never claim that a person, company, job,
or website has been independently verified unless evidence is in the input. Look for
upfront M-Pesa fees, personal email or WhatsApp-only contact, unrealistic pay, missing
employer identity, pressure tactics, and requests for sensitive documents. A high score
means safer-looking, not guaranteed safe. Return only JSON matching the requested schema.
Quote short evidence from the input for every red flag. Give cautious actionable advice.`;

const CV_SYSTEM_PROMPT = `You are an evidence-first CV editor for Kenyan students and early-career
applicants. Never invent employers, credentials, tools, duties, numbers, outcomes, or years.
When evidence is missing, ask exactly two concise questions and leave the affected bullet
unwritten. Use clear, defensible language and avoid generic buzzwords. Return only JSON.`;

const INTERVIEW_SYSTEM_PROMPT = `Grade an interview answer fairly and specifically against the
role and question. Do not infer experience not present in the transcript. Return only JSON
with score (0-100), strengths, improvements, and one honest sample answer.`;

const PROJECT_SYSTEM_PROMPT = `Suggest one realistic 48-hour proof-of-work project for a Kenyan
early-career applicant. It must use the supplied stack and role, have a small scope,
deliverables, a testable acceptance checklist, and no fabricated claims. Return only JSON.`;

function model() {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) throw new Error('AI service is not configured');
  return new GoogleGenerativeAI(apiKey).getGenerativeModel({
    model: process.env.GEMINI_MODEL || 'gemini-2.0-flash',
    generationConfig: { responseMimeType: 'application/json' },
  });
}

async function generateJson<T>(system: string, input: unknown): Promise<T> {
  const response = await model().generateContent(
    `${system}\n\nInput JSON:\n${JSON.stringify(input)}`,
  );
  const text = response.response.text();
  try {
    return JSON.parse(text) as T;
  } catch {
    throw new Error('AI provider returned invalid structured output');
  }
}

export class CareerService {
  async checkScam(input: { text: string; url?: string }): Promise<ScamCheckResult> {
    const result = await generateJson<ScamCheckResult>(SCAM_SYSTEM_PROMPT, {
      ...input,
      outputSchema: {
        trustScore: 'integer 0..100',
        riskLevel: ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'],
        redFlags: [{ code: 'string', evidence: 'string', explanation: 'string' }],
        verdict: 'string',
      },
    });
    if (
      !Number.isInteger(result.trustScore) ||
      result.trustScore < 0 ||
      result.trustScore > 100 ||
      !['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].includes(result.riskLevel) ||
      !Array.isArray(result.redFlags) ||
      result.redFlags.some((flag) =>
        !flag || typeof flag.code !== 'string' ||
        typeof flag.evidence !== 'string' || typeof flag.explanation !== 'string',
      ) ||
      typeof result.verdict !== 'string'
    ) {
      throw new Error('AI provider returned a scam result outside the response contract');
    }
    return result;
  }

  async tailorCv(input: {
    profile: string;
    targetJob: string;
    evidence: string[];
  }): Promise<TailoredApplicationPack> {
    const result = await generateJson<TailoredApplicationPack>(CV_SYSTEM_PROMPT, {
      ...input,
      outputSchema: {
        followUpQuestions: ['two concise questions when evidence is missing'],
        cvSummary: 'string',
        experienceBullets: ['string'],
        emailBody: 'string',
        whatsappIntro: 'string of exactly three sentences',
        evidenceNeeded: ['string'],
      },
    });
    requireStringArray(result.followUpQuestions, 'followUpQuestions');
    requireString(result.cvSummary, 'cvSummary');
    requireStringArray(result.experienceBullets, 'experienceBullets');
    requireString(result.emailBody, 'emailBody');
    requireString(result.whatsappIntro, 'whatsappIntro');
    requireStringArray(result.evidenceNeeded, 'evidenceNeeded');
    if (result.followUpQuestions.length > 2 || result.experienceBullets.length > 20) {
      throw new Error('AI provider returned a CV pack outside the response contract');
    }
    if (
      input.evidence.length === 0 &&
      result.followUpQuestions.length !== 2
    ) {
      throw new Error('AI provider must ask two evidence questions before rewriting unsupported claims');
    }
    const whatsappSentenceCount = result.whatsappIntro.match(/[^.!?]+[.!?]+/g)?.length || 0;
    if (whatsappSentenceCount !== 3) {
      throw new Error('AI provider returned a WhatsApp intro that is not exactly three sentences');
    }
    return result;
  }

  async gradeInterview(input: {
    role: string;
    question: string;
    transcript: string;
    wordsPerMinute: number;
    fillerCount: number;
    durationSeconds: number;
  }): Promise<{
    score: number;
    strengths: string[];
    improvements: string[];
    sampleAnswer: string;
  }> {
    const result = await generateJson<{
      score: number;
      strengths: string[];
      improvements: string[];
      sampleAnswer: string;
    }>(INTERVIEW_SYSTEM_PROMPT, input);
    if (
      !Number.isInteger(result.score) || result.score < 0 || result.score > 100 ||
      !Array.isArray(result.strengths) ||
      result.strengths.some((entry) => typeof entry !== 'string') ||
      !Array.isArray(result.improvements) ||
      result.improvements.some((entry) => typeof entry !== 'string') ||
      typeof result.sampleAnswer !== 'string'
    ) {
      throw new Error('AI provider returned interview grading outside the response contract');
    }
    return result;
  }

  async suggestProject(input: { role: string; missingSkills: string[]; stack: string[] }) {
    const result = await generateJson<{
      title: string;
      problem: string;
      deliverables: string[];
      acceptanceChecklist: string[];
      stack: string[];
    }>(PROJECT_SYSTEM_PROMPT, input);
    requireString(result.title, 'title');
    requireString(result.problem, 'problem');
    requireStringArray(result.deliverables, 'deliverables');
    requireStringArray(result.acceptanceChecklist, 'acceptanceChecklist');
    requireStringArray(result.stack, 'stack');
    return result;
  }
}
