import { NextRequest, NextResponse } from "next/server";
import crypto from "crypto";
import fs from "fs";
import path from "path";

export interface LeaderboardEntry {
  accountId: string;
  name: string;
  avatarUrl: string;
  totalSeconds: number;
  updatedAt: number;
}

export const runtime = "nodejs";
export const dynamic = "force-dynamic";

const MAX_ENTRIES = 20;
const GITHUB_REPO = process.env.GITHUB_LEADERBOARD_REPO || "Fadiba21/Studios";
const GITHUB_BRANCH = process.env.GITHUB_LEADERBOARD_BRANCH || "main";
const GITHUB_DATA_DIR = ".studios-data/leaderboard";

function normalizeAccountKey(raw: string): string {
  const cleaned = raw.trim();
  if (!cleaned) return "";
  // Defensive guard: never store plaintext emails in a public GitHub repository
  if (cleaned.includes("@")) {
    return crypto.createHash("sha256").update(cleaned.toLowerCase()).digest("hex");
  }
  return cleaned.slice(0, 128);
}

function getSessionInfo(now = new Date()) {
  // Anchor monthly session to Asia/Jakarta (WIB, UTC+7) so resets happen cleanly on the 1st at 00:00 WIB
  const wibMs = now.getTime() + 7 * 60 * 60 * 1000;
  const wib = new Date(wibMs);
  const year = wib.getUTCFullYear();
  const month = wib.getUTCMonth(); // 0-indexed
  const monthKey = `${year}-${String(month + 1).padStart(2, "0")}`;

  const monthNames = [
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
  ];
  const shortMonths = [
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
  ];

  const lastDay = new Date(Date.UTC(year, month + 1, 0)).getUTCDate();
  const currentDay = wib.getUTCDate();
  const daysLeft = Math.max(0, lastDay - currentDay + 1);
  const nextMonthIndex = (month + 1) % 12;
  const nextYear = month === 11 ? year + 1 : year;

  return {
    monthKey,
    sessionLabel: `${monthNames[month]} ${year}`,
    rangeLabel: `${shortMonths[month]} 1 – ${shortMonths[month]} ${lastDay}, ${year}`,
    resetDateLabel: `Resets ${shortMonths[nextMonthIndex]} 1, ${nextYear}`,
    daysLeft,
  };
}

// In-memory store keyed by monthKey (auto-resets when monthKey rolls over on Day 1)
const memoryStore = new Map<string, Map<string, LeaderboardEntry>>();

function getStorePath(monthKey: string) {
  return path.join("/tmp", `studios_leaderboard_${monthKey}.json`);
}

function loadLocalMap(monthKey: string): Map<string, LeaderboardEntry> {
  const existing = memoryStore.get(monthKey);
  if (existing) return existing;

  const map = new Map<string, LeaderboardEntry>();
  try {
    const file = getStorePath(monthKey);
    if (fs.existsSync(file)) {
      const parsed = JSON.parse(fs.readFileSync(file, "utf-8")) as LeaderboardEntry[];
      if (Array.isArray(parsed)) {
        for (const item of parsed) {
          if (item && item.accountId) map.set(item.accountId, item);
        }
      }
    }
  } catch {
    // Ignore ephemeral filesystem read errors
  }
  memoryStore.set(monthKey, map);
  return map;
}

function persistLocalMap(monthKey: string, map: Map<string, LeaderboardEntry>) {
  try {
    const arr = Array.from(map.values())
      .sort((a, b) => b.totalSeconds - a.totalSeconds)
      .slice(0, 100);
    fs.writeFileSync(getStorePath(monthKey), JSON.stringify(arr), "utf-8");
  } catch {
    // Ignore ephemeral filesystem write errors
  }
}

function githubApiUrl(monthKey: string): string {
  return `https://api.github.com/repos/${GITHUB_REPO}/contents/${GITHUB_DATA_DIR}/${monthKey}.json`;
}

function githubHeaders(token: string) {
  return {
    Authorization: `Bearer ${token}`,
    Accept: "application/vnd.github+json",
    "X-GitHub-Api-Version": "2022-11-28",
    "Content-Type": "application/json",
    "User-Agent": "Studios-Leaderboard-API",
  };
}

function sanitizeEntries(raw: unknown): LeaderboardEntry[] {
  if (!Array.isArray(raw)) return [];
  const clean: LeaderboardEntry[] = [];
  for (const item of raw) {
    if (!item || typeof item !== "object") continue;
    const obj = item as Partial<LeaderboardEntry>;
    const accountId = normalizeAccountKey(String(obj.accountId ?? ""));
    if (!accountId || accountId.startsWith("__diag_")) continue;
    const name = String(obj.name ?? "").trim().slice(0, 60);
    const avatarUrl = String(obj.avatarUrl ?? "").trim().slice(0, 512);
    const totalSeconds = Math.max(0, Math.min(2_678_400, Math.floor(Number(obj.totalSeconds ?? 0))));
    const updatedAt = Number(obj.updatedAt ?? Date.now()) || Date.now();
    if (name && totalSeconds > 0) {
      clean.push({ accountId, name, avatarUrl, totalSeconds, updatedAt });
    }
  }
  return clean;
}

async function githubGetEntries(
  monthKey: string,
): Promise<{ entries: LeaderboardEntry[]; sha: string | null; status: number } | null> {
  const token = process.env.GITHUB_LEADERBOARD_TOKEN?.trim();
  if (!token) return null;
  try {
    const res = await fetch(`${githubApiUrl(monthKey)}?ref=${encodeURIComponent(GITHUB_BRANCH)}`, {
      headers: githubHeaders(token),
      cache: "no-store",
    });
    if (res.status === 404) {
      return { entries: [], sha: null, status: 404 };
    }
    if (!res.ok) {
      console.error("[leaderboard] github GET failed:", res.status);
      return null;
    }
    const data = (await res.json()) as { content?: string; sha?: string };
    if (!data.content) return { entries: [], sha: data.sha ?? null, status: res.status };
    const decoded = Buffer.from(data.content.replace(/\n/g, ""), "base64").toString("utf-8");
    return {
      entries: sanitizeEntries(JSON.parse(decoded)),
      sha: data.sha ?? null,
      status: res.status,
    };
  } catch (err) {
    console.error("[leaderboard] github GET error:", err instanceof Error ? err.message : "unknown");
    return null;
  }
}

async function githubSaveEntries(
  monthKey: string,
  entries: LeaderboardEntry[],
  sha: string | null,
): Promise<{ result: "ok" | "conflict" | "error"; status: number }> {
  const token = process.env.GITHUB_LEADERBOARD_TOKEN?.trim();
  if (!token) return { result: "error", status: 0 };
  try {
    const payload: Record<string, unknown> = {
      message: `chore(leaderboard): sync ${monthKey}`,
      content: Buffer.from(JSON.stringify(entries, null, 2), "utf-8").toString("base64"),
      branch: GITHUB_BRANCH,
    };
    if (sha) payload.sha = sha;
    const res = await fetch(githubApiUrl(monthKey), {
      method: "PUT",
      headers: githubHeaders(token),
      body: JSON.stringify(payload),
    });
    if (res.ok) return { result: "ok", status: res.status };
    if (res.status === 409) return { result: "conflict", status: 409 };
    const errText = await res.text().catch(() => "");
    console.error("[leaderboard] github PUT failed:", res.status, errText.slice(0, 200));
    return { result: "error", status: res.status };
  } catch (err) {
    console.error("[leaderboard] github PUT error:", err instanceof Error ? err.message : "unknown");
    return { result: "error", status: -1 };
  }
}

async function kvGetEntries(monthKey: string): Promise<LeaderboardEntry[] | null> {
  const url = process.env.KV_REST_API_URL || process.env.UPSTASH_REDIS_REST_URL;
  const token = process.env.KV_REST_API_TOKEN || process.env.UPSTASH_REDIS_REST_TOKEN;
  if (!url || !token) return null;
  try {
    const res = await fetch(`${url}/get/studios:lb:${monthKey}`, {
      headers: { Authorization: `Bearer ${token}` },
      cache: "no-store",
    });
    if (!res.ok) return null;
    const data = (await res.json()) as { result?: string | null };
    if (!data.result) return [];
    return sanitizeEntries(JSON.parse(data.result));
  } catch {
    return null;
  }
}

async function kvSaveEntries(monthKey: string, entries: LeaderboardEntry[]): Promise<boolean> {
  const url = process.env.KV_REST_API_URL || process.env.UPSTASH_REDIS_REST_URL;
  const token = process.env.KV_REST_API_TOKEN || process.env.UPSTASH_REDIS_REST_TOKEN;
  if (!url || !token) return false;
  try {
    // TTL = 40 days so old monthly sessions expire cleanly after month rollover
    const res = await fetch(`${url}/set/studios:lb:${monthKey}?EX=3456000`, {
      method: "POST",
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify(JSON.stringify(entries)),
    });
    return res.ok;
  } catch {
    return false;
  }
}

function corsHeaders() {
  return {
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type",
    "Cache-Control": "no-store, max-age=0",
  };
}

export async function OPTIONS() {
  return new NextResponse(null, { status: 204, headers: corsHeaders() });
}

export async function GET() {
  const session = getSessionInfo();
  const ghResult = await githubGetEntries(session.monthKey);
  const kvEntries = await kvGetEntries(session.monthKey);
  const localEntries = sanitizeEntries(Array.from(loadLocalMap(session.monthKey).values()));

  // Merge available sources keeping highest totalSeconds per accountId so warm-instance
  // fallbacks are never hidden while a GitHub token permission issue is being fixed.
  const merged = new Map<string, LeaderboardEntry>();
  for (const list of [localEntries, kvEntries ?? [], ghResult?.entries ?? []]) {
    for (const item of list) {
      if (!item || !item.accountId || item.accountId.startsWith("__diag_")) continue;
      const prev = merged.get(item.accountId);
      if (!prev || item.totalSeconds > prev.totalSeconds || item.updatedAt > prev.updatedAt) {
        merged.set(item.accountId, {
          ...item,
          totalSeconds: prev ? Math.max(prev.totalSeconds, item.totalSeconds) : item.totalSeconds,
          avatarUrl: item.avatarUrl || prev?.avatarUrl || "",
        });
      }
    }
  }

  let storage = "local";
  if (ghResult && ghResult.entries.length > 0) {
    storage = "github";
  } else if (kvEntries && kvEntries.length > 0) {
    storage = "kv";
  } else if (ghResult !== null) {
    storage = "github";
  }

  const allEntries = Array.from(merged.values());
  const sorted = allEntries
    .filter((e) => e && e.totalSeconds > 0 && e.name)
    .sort((a, b) => b.totalSeconds - a.totalSeconds)
    .slice(0, MAX_ENTRIES);

  return NextResponse.json(
    {
      ...session,
      storage,
      totalParticipants: allEntries.length,
      entries: sorted,
    },
    { headers: corsHeaders() },
  );
}

export async function POST(req: NextRequest) {
  try {
    const body = (await req.json()) as Partial<LeaderboardEntry> & {
      monthKey?: string;
      emailHash?: string;
    };
    const session = getSessionInfo();

    const rawKey = String(body.emailHash ?? body.accountId ?? "").trim();
    const accountId = normalizeAccountKey(rawKey);
    const name = String(body.name ?? "").trim().slice(0, 60);
    const avatarUrl = String(body.avatarUrl ?? "").trim().slice(0, 512);
    const totalSeconds = Math.max(0, Math.min(2_678_400, Math.floor(Number(body.totalSeconds ?? 0))));

    if (!accountId || !name || totalSeconds <= 0) {
      return NextResponse.json(
        { ok: false, error: "Invalid leaderboard payload" },
        { status: 400, headers: corsHeaders() },
      );
    }

    // Ignore stale client packets from a previous month after the 1st-of-month reset
    if (body.monthKey && body.monthKey !== session.monthKey) {
      return NextResponse.json(
        { ok: true, resetRequired: true, monthKey: session.monthKey },
        { headers: corsHeaders() },
      );
    }

    const isDiag = accountId.startsWith("__diag_");
    let ghWriteStatus: number | undefined;

    // Prefer hidden GitHub folder persistence with optimistic concurrency retry on 409
    if (process.env.GITHUB_LEADERBOARD_TOKEN?.trim() && !isDiag) {
      for (let attempt = 0; attempt < 3; attempt++) {
        const ghState = await githubGetEntries(session.monthKey);
        if (ghState === null) {
          ghWriteStatus = -2;
          break;
        }
        const map = new Map<string, LeaderboardEntry>();
        for (const item of ghState.entries) {
          map.set(item.accountId, item);
        }
        const prev = map.get(accountId);
        const mergedSeconds = prev ? Math.max(prev.totalSeconds, totalSeconds) : totalSeconds;
        map.set(accountId, {
          accountId,
          name,
          avatarUrl: avatarUrl || prev?.avatarUrl || "",
          totalSeconds: mergedSeconds,
          updatedAt: Date.now(),
        });
        const sortedAll = Array.from(map.values())
          .sort((a, b) => b.totalSeconds - a.totalSeconds)
          .slice(0, 100);
        const save = await githubSaveEntries(session.monthKey, sortedAll, ghState.sha);
        ghWriteStatus = save.status;
        if (save.result === "ok") {
          memoryStore.set(session.monthKey, map);
          persistLocalMap(session.monthKey, map);
          const rank = sortedAll.findIndex((e) => e.accountId === accountId) + 1;
          return NextResponse.json(
            {
              ok: true,
              storage: "github",
              monthKey: session.monthKey,
              rank,
              totalSeconds: mergedSeconds,
            },
            { headers: corsHeaders() },
          );
        }
        if (save.result !== "conflict") break;
      }
    } else if (isDiag && process.env.GITHUB_LEADERBOARD_TOKEN?.trim()) {
      // Read-only probe for diagnostics without polluting GitHub
      const probe = await githubGetEntries(session.monthKey);
      ghWriteStatus = probe ? probe.status : -2;
      return NextResponse.json(
        {
          ok: true,
          storage: "diag",
          ghConfigured: true,
          ghReadStatus: ghWriteStatus,
          monthKey: session.monthKey,
        },
        { headers: corsHeaders() },
      );
    }

    const kvEntries = await kvGetEntries(session.monthKey);
    const map = new Map<string, LeaderboardEntry>();
    if (kvEntries !== null) {
      for (const item of kvEntries) {
        if (item && item.accountId && !item.accountId.startsWith("__diag_")) map.set(item.accountId, item);
      }
    } else {
      for (const [k, v] of loadLocalMap(session.monthKey).entries()) {
        if (!k.startsWith("__diag_")) map.set(k, v);
      }
    }

    const prev = map.get(accountId);
    const mergedSeconds = prev ? Math.max(prev.totalSeconds, totalSeconds) : totalSeconds;
    map.set(accountId, {
      accountId,
      name,
      avatarUrl: avatarUrl || prev?.avatarUrl || "",
      totalSeconds: mergedSeconds,
      updatedAt: Date.now(),
    });

    const sortedAll = Array.from(map.values())
      .sort((a, b) => b.totalSeconds - a.totalSeconds)
      .slice(0, 100);

    if (kvEntries !== null) {
      await kvSaveEntries(session.monthKey, sortedAll);
    }
    memoryStore.set(session.monthKey, map);
    persistLocalMap(session.monthKey, map);

    const rank = sortedAll.findIndex((e) => e.accountId === accountId) + 1;
    return NextResponse.json(
      {
        ok: true,
        storage: kvEntries !== null ? "kv" : "local",
        ...(ghWriteStatus !== undefined ? { ghWriteStatus } : {}),
        monthKey: session.monthKey,
        rank,
        totalSeconds: mergedSeconds,
      },
      { headers: corsHeaders() },
    );
  } catch {
    return NextResponse.json(
      { ok: false, error: "Malformed JSON" },
      { status: 400, headers: corsHeaders() },
    );
  }
}
