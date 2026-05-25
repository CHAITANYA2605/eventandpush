import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import { QRCodeSVG } from "qrcode.react";
import {
  Activity,
  BarChart3,
  Bell,
  Blocks,
  Building2,
  ChevronDown,
  CircleDot,
  CreditCard,
  Database,
  Eye,
  Filter,
  GitBranch,
  KeyRound,
  LayoutDashboard,
  Lock,
  Mail,
  MessageSquare,
  MousePointerClick,
  Plus,
  Search,
  Send,
  Settings,
  ShieldCheck,
  Smartphone,
  Sparkles,
  TrendingUp,
  Users,
  Workflow
} from "lucide-react";
import "./styles.css";

const apiBase = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";
const authTokenKey = "engageos_auth_token";
let authToken = localStorage.getItem(authTokenKey) || "";

function setAuthToken(token) {
  authToken = token || "";
  if (authToken) {
    localStorage.setItem(authTokenKey, authToken);
  } else {
    localStorage.removeItem(authTokenKey);
  }
}

async function api(path, options = {}) {
  const response = await fetch(`${apiBase}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(authToken ? { Authorization: `Bearer ${authToken}` } : {}),
      ...(options.headers || {})
    }
  });
  const body = await response.json().catch(() => ({}));
  if (!response.ok || body.status === "ERROR") {
    throw new Error(body.message || `Request failed: ${response.status}`);
  }
  return body.data;
}

const defaultQuery = `SELECT
  eventName,
  count() AS events,
  uniqExact(userId) AS users
FROM processed_events
WHERE appId = {{appId}}
GROUP BY eventName
ORDER BY events DESC`;

const screens = [
  { id: "home", label: "Home", icon: LayoutDashboard, group: "Analyze" },
  { id: "dashboards", label: "Dashboards", icon: BarChart3, group: "Analyze" },
  { id: "funnels", label: "Funnels", icon: GitBranch, group: "Analyze" },
  { id: "retention", label: "Retention", icon: CircleDot, group: "Analyze" },
  { id: "engagement", label: "Engagement", icon: TrendingUp, group: "Engage" },
  { id: "campaigns", label: "Campaigns", icon: Bell, group: "Engage" },
  { id: "journeys", label: "Journeys", icon: Workflow, group: "Engage" },
  { id: "segments", label: "Segments", icon: Filter, group: "Engage" },
  { id: "events", label: "Events", icon: Database, group: "Data" },
  { id: "users", label: "Users", icon: Users, group: "Data" },
  { id: "billing", label: "Billing", icon: CreditCard, group: "Data" },
  { id: "settings", label: "Settings", icon: Settings, group: "Data" }
];

function App() {
  const [loggedIn, setLoggedIn] = useState(Boolean(authToken));
  const [sessionLoading, setSessionLoading] = useState(Boolean(authToken));
  const [screen, setScreen] = useState("home");
  const [company, setCompany] = useState(null);
  const [owner, setOwner] = useState(null);
  const [apiKey, setApiKey] = useState("");
  const [subscription, setSubscription] = useState(null);
  const [members, setMembers] = useState([]);
  const [plans, setPlans] = useState([]);
  const [campaigns, setCampaigns] = useState([]);
  const [usage, setUsage] = useState(null);
  const [queryResult, setQueryResult] = useState(null);
  const [firebaseStatus, setFirebaseStatus] = useState(null);
  const [notice, setNotice] = useState("Connect events, campaigns, and analytics from your workspace.");
  const [busy, setBusy] = useState(false);

  const activeCompanyId = company?.id || "";
  const summary = useMemo(() => {
    const trialEnds = company?.trialEndsAt ? new Date(company.trialEndsAt).toLocaleDateString() : "Not started";
    return [
      { label: "Monthly tracked events", value: compact(usage?.eventsThisPeriod ?? 0), change: "+18.2%" },
      { label: "Reachable users", value: owner ? "1 active" : "0", change: "Push, email, SMS" },
      { label: "Live campaigns", value: campaigns.length, change: "Across channels" },
      { label: "Trial ends", value: trialEnds, change: subscription?.status || "No plan" }
    ];
  }, [campaigns.length, company, owner, subscription, usage]);

  useEffect(() => {
    if (!authToken) {
      setSessionLoading(false);
      return;
    }
    let cancelled = false;
    async function restoreSession() {
      try {
        const session = await api("/api/v1/auth/me");
        if (cancelled) return;
        applySession(session);
        await loadWorkspaceSnapshot(session?.company?.id, { quiet: true });
      } catch (error) {
        if (cancelled) return;
        setAuthToken("");
        setLoggedIn(false);
        setNotice("Session expired. Please sign in again.");
      } finally {
        if (!cancelled) setSessionLoading(false);
      }
    }
    restoreSession();
    return () => {
      cancelled = true;
    };
  }, []);

  async function runTask(task, successMessage) {
    setBusy(true);
    setNotice("Working...");
    try {
      const result = await task();
      setNotice(successMessage);
      return result;
    } catch (error) {
      setNotice(error.message);
    } finally {
      setBusy(false);
    }
  }

  async function createCompany(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const payload = Object.fromEntries(form.entries());
    payload.financeCompany = form.get("financeCompany") === "on";
    const data = await runTask(
      () => api("/api/v1/companies", { method: "POST", body: JSON.stringify(payload) }),
      "Workspace created with trial, owner, and default API key."
    );
    if (data) {
      setCompany(data.company);
      setOwner(data.owner);
      setApiKey(data.apiKey.key);
      setSubscription(data.subscription);
      setMembers([data.owner]);
      loadPlans();
      setScreen("home");
    }
  }

  async function loadPlans() {
    const data = await runTask(() => api("/api/v1/billing/plans"), "Plans loaded.");
    if (data) setPlans(data);
  }

  async function loadWorkspaceSnapshot(companyId, { quiet = false } = {}) {
    if (!companyId) return;
    const [companyData, memberData, usageData, campaignData] = await Promise.all([
      api(`/api/v1/companies/${companyId}`),
      api(`/api/v1/companies/${companyId}/members`),
      api(`/api/v1/billing/companies/${companyId}/usage`),
      api(`/api/v1/companies/${companyId}/campaigns`)
    ]);
    setCompany(companyData);
    setMembers(memberData);
    setUsage(usageData);
    setCampaigns(campaignData);
    if (!quiet) setNotice("Workspace data refreshed.");
  }

  async function refreshCompanyData() {
    if (!activeCompanyId) return setNotice("Login to a company workspace first.");
    await loadWorkspaceSnapshot(activeCompanyId);
  }

  async function regenerateAppId() {
    if (!activeCompanyId) return setNotice("Create a company first.");
    const data = await runTask(
      () => api(`/api/v1/companies/${activeCompanyId}/app-id/regenerate`, { method: "POST" }),
      "New mobile App ID generated. Update iOS and Android SDK config before sending more events."
    );
    if (data) setCompany(data);
  }

  async function addMember(event) {
    event.preventDefault();
    if (!activeCompanyId) return setNotice("Create a company first.");
    const form = new FormData(event.currentTarget);
    const data = await runTask(
      () => api(`/api/v1/companies/${activeCompanyId}/members`, { method: "POST", body: JSON.stringify(Object.fromEntries(form.entries())) }),
      "Member invited."
    );
    if (data) {
      setMembers((current) => [data, ...current]);
      event.currentTarget.reset();
    }
  }

  async function trackEvent(event) {
    event.preventDefault();
    if (!apiKey) return setNotice("Create a company to get an API key first.");
    const form = new FormData(event.currentTarget);
    await runTask(
      () =>
        api("/api/v1/events/track", {
          method: "POST",
          headers: { Authorization: `Bearer ${apiKey}` },
          body: JSON.stringify({
            userId: form.get("userId"),
            deviceId: "web-console",
            deviceInfo: { source: "saas-frontend" },
            events: [{ name: form.get("eventName"), properties: { channel: "console", campaign: "demo" } }]
          })
        }),
      "Event accepted and forwarded to ingestion."
    );
  }

  async function createCampaign(event) {
    event.preventDefault();
    if (!activeCompanyId) return setNotice("Create a company first.");
    const form = new FormData(event.currentTarget);
    const targetUserIds = String(form.get("targetUserIds") || "").split(",").map((id) => id.trim()).filter(Boolean);
    const data = await runTask(
      () =>
        api(`/api/v1/companies/${activeCompanyId}/campaigns`, {
          method: "POST",
          body: JSON.stringify({
            name: form.get("name"),
            title: form.get("title"),
            body: form.get("body"),
            createdByMemberId: owner?.id,
            targetUserIds,
            data: { companyId: activeCompanyId, source: "engagement-console" }
          })
        }),
      "Campaign created and handed to the push backend."
    );
    if (data) setCampaigns((current) => [data, ...current]);
  }

  async function runQuery(event) {
    event.preventDefault();
    if (!activeCompanyId) return setNotice("Create a company first.");
    const form = new FormData(event.currentTarget);
    const data = await runTask(
      () =>
        api(`/api/v1/companies/${activeCompanyId}/analytics/query`, {
          method: "POST",
          body: JSON.stringify({ sql: form.get("sql"), limit: Number(form.get("limit") || 100) })
        }),
      "ClickHouse query executed."
    );
    if (data) setQueryResult(data);
  }

  async function activatePlan(planId) {
    if (!activeCompanyId) return setNotice("Create a company first.");
    const data = await runTask(
      () => api(`/api/v1/billing/companies/${activeCompanyId}/activate?planId=${planId}`, { method: "POST" }),
      "Subscription activated."
    );
    if (data) setSubscription(data);
  }

  async function uploadFirebaseCredential(event) {
    event.preventDefault();
    if (!activeCompanyId) return setNotice("Create a company first.");
    const form = new FormData(event.currentTarget);
    const data = await runTask(
      () =>
        api(`/api/v1/companies/${activeCompanyId}/integrations/firebase`, {
          method: "POST",
          body: JSON.stringify({ serviceAccountJson: form.get("serviceAccountJson") })
        }),
      "Firebase credentials saved. Push campaigns will use this company's Firebase project."
    );
    if (data) {
      setFirebaseStatus(data.data || data);
      event.currentTarget.reset();
    }
  }

  const context = {
    activeCompanyId,
    apiKey,
    busy,
    campaigns,
    company,
    createCampaign,
    createCompany,
    addMember,
    activatePlan,
    members,
    owner,
    plans,
    queryResult,
    runQuery,
    summary,
    subscription,
    trackEvent,
    uploadFirebaseCredential,
    regenerateAppId,
    firebaseStatus,
    usage
  };

  function applySession(session) {
    if (session?.token) setAuthToken(session.token);
    if (session?.company) setCompany(session.company);
    if (session?.member) {
      setOwner(session.member);
      setMembers((current) => current.length ? current : [session.member]);
    }
  }

  async function completeLogin(session) {
    applySession(session);
    setLoggedIn(true);
    await loadWorkspaceSnapshot(session?.company?.id, { quiet: true });
    setNotice("Signed in. Workspace session restored with JWT.");
  }

  if (sessionLoading) {
    return (
      <main className="login-screen">
        <section className="login-card session-card">
          <Lock size={24} />
          <h2>Restoring session</h2>
          <p>Checking your saved JWT and loading the workspace.</p>
        </section>
      </main>
    );
  }

  if (!loggedIn) {
    return <LoginScreen onLogin={completeLogin} />;
  }

  return (
    <div className="product-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark" />
          <div>
            <strong>EngageOS</strong>
            <small>Insights and messaging</small>
          </div>
        </div>
        <button className="workspace-switch">
          <Building2 size={17} />
        <span>{company?.name || "Workspace"}</span>
          <ChevronDown size={16} />
        </button>
        <SidebarNav screen={screen} setScreen={setScreen} />
      </aside>

      <main className="workspace">
        <header className="topbar">
          <div>
            <div className="crumb">EngageOS / {screenTitle(screen)}</div>
            <h1>{screenTitle(screen)}</h1>
          </div>
          <div className="top-actions">
            <span className="environment">Test environment</span>
            <button className="secondary" disabled={!activeCompanyId || busy} onClick={refreshCompanyData}>
              <Activity size={17} /> Refresh
            </button>
            <button disabled={busy} onClick={() => setScreen("campaigns")}>
              <Plus size={17} /> New campaign
            </button>
          </div>
        </header>
        <div className="notice">
          <Sparkles size={18} />
          <span>{notice}</span>
        </div>
        <Screen screen={screen} context={context} />
      </main>
    </div>
  );
}

function LoginScreen({ onLogin }) {
  const [step, setStep] = useState("password");
  const [mode, setMode] = useState("login");
  const [method, setMethod] = useState("Google Authenticator");
  const [manualPhrase, setManualPhrase] = useState(false);
  const [error, setError] = useState("");
  const [challenge, setChallenge] = useState(null);
  const [busy, setBusy] = useState(false);

  async function submitPassword(event) {
    event.preventDefault();
    setError("");
    setBusy(true);
    const form = new FormData(event.currentTarget);
    const path = mode === "login" ? "/api/v1/auth/login" : "/api/v1/auth/signup";
    const payload = mode === "login"
      ? { email: form.get("email"), password: form.get("password") }
      : {
          companyName: form.get("companyName"),
          website: form.get("website"),
          industry: form.get("industry"),
          financeCompany: form.get("financeCompany") === "on",
          ownerName: form.get("ownerName"),
          ownerEmail: form.get("email"),
          password: form.get("password")
        };
    try {
      const data = await api(path, { method: "POST", body: JSON.stringify(payload) });
      setChallenge(data);
      setStep("twoFactor");
    } catch (authError) {
      setError(authError.message);
    } finally {
      setBusy(false);
    }
  }

  async function submitTwoFactor(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const code = String(form.get("code") || "").replace(/\s/g, "");
    if (!/^\d{6}$/.test(code)) {
      setError("Enter a 6-digit authenticator code.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const session = await api("/api/v1/auth/totp/verify", {
        method: "POST",
        body: JSON.stringify({
          challengeId: challenge.challengeId,
          code,
          twoWordPhrase: manualPhrase ? form.get("twoWordPhrase") : undefined
        })
      });
      onLogin(session);
    } catch (authError) {
      setError(authError.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="login-screen">
      <section className="login-visual">
        <div className="brand login-brand">
          <span className="brand-mark" />
          <div>
            <strong>EngageOS</strong>
            <small>Customer engagement suite</small>
          </div>
        </div>
        <h1>One command center for events, funnels, retention, and campaigns.</h1>
        <div className="login-preview">
          <div><span>Retention D7</span><strong>22%</strong></div>
          <div><span>Push CTR</span><strong>8.4%</strong></div>
          <div><span>Funnel CVR</span><strong>12.8%</strong></div>
        </div>
      </section>
      <section className="login-card">
        <Lock size={24} />
        <h2>{step === "password" ? (mode === "login" ? "Sign in" : "Create account") : "Verify authenticator"}</h2>
        <p>{step === "password" ? "Use your workspace email and password." : `Open ${method} and enter the current 6-digit code.`}</p>

        {step === "password" ? (
          <form onSubmit={submitPassword}>
            <div className="auth-tabs">
              <button type="button" className={mode === "login" ? "active" : "secondary"} onClick={() => setMode("login")}>Login</button>
              <button type="button" className={mode === "signup" ? "active" : "secondary"} onClick={() => setMode("signup")}>Create account</button>
            </div>
            {mode === "signup" && (
              <>
                <input name="companyName" placeholder="Company name" required />
                <input name="website" placeholder="Website" />
                <select name="industry" defaultValue="saas">
                  <option value="saas">SaaS / digital product</option>
                  <option value="retail">Retail / commerce</option>
                  <option value="finance">Finance / fintech</option>
                  <option value="healthcare">Healthcare</option>
                  <option value="other">Other</option>
                </select>
                <label className="check-row">
                  <input type="checkbox" name="financeCompany" />
                  <span>This is a finance company and needs isolated analytics storage</span>
                </label>
                <input name="ownerName" placeholder="Your name" required />
              </>
            )}
            <input name="email" type="email" placeholder="you@company.com" required />
            <input name="password" type="password" placeholder="Password" minLength="8" required />
            {error && <div className="login-error">{error}</div>}
            <button type="submit" disabled={busy}>{mode === "login" ? "Login" : "Create account"}</button>
          </form>
        ) : (
          <form onSubmit={submitTwoFactor}>
            {challenge?.twoFactorSetupRequired ? (
              <div className="authenticator-setup">
                <div className="qr-code" aria-label="Authenticator setup QR code">
                  {challenge?.otpauthUri ? (
                    <QRCodeSVG value={challenge.otpauthUri} size={148} level="M" includeMargin />
                  ) : (
                    <span />
                  )}
                </div>
                <div>
                  <strong>Set up authenticator</strong>
                  <select value={method} onChange={(event) => setMethod(event.target.value)}>
                    <option>Google Authenticator</option>
                    <option>Salesforce Authenticator</option>
                    <option>Microsoft Authenticator</option>
                    <option>Authy</option>
                    <option>1Password</option>
                  </select>
                  <small>Scan the QR code once with your authenticator app. Future logins will only ask for the 6-digit code.</small>
                </div>
              </div>
            ) : (
              <div className="code-only-panel">
                <ShieldCheck size={20} />
                <div>
                  <strong>Authenticator required</strong>
                  <small>Enter the 6-digit code from your authenticator app.</small>
                </div>
              </div>
            )}
            {challenge?.twoFactorSetupRequired && (
              <>
                <label className="manual-phrase-toggle">
                  <input type="checkbox" checked={manualPhrase} onChange={(event) => setManualPhrase(event.target.checked)} />
                  I cannot scan the QR code
                </label>
                {manualPhrase && (
                  <input name="twoWordPhrase" placeholder="Two-word phrase" pattern="[A-Za-z0-9]+ [A-Za-z0-9]+" required />
                )}
              </>
            )}
            <input className="otp-input" name="code" inputMode="numeric" maxLength="6" placeholder="000000" required />
            {error && <div className="login-error">{error}</div>}
            <div className="login-actions">
              <button type="button" className="secondary" onClick={() => setStep("password")}>Back</button>
              <button type="submit" disabled={busy}>Verify and login</button>
            </div>
          </form>
        )}
      </section>
    </main>
  );
}

function SidebarNav({ screen, setScreen }) {
  const groups = screens.reduce((acc, item) => {
    acc[item.group] ||= [];
    acc[item.group].push(item);
    return acc;
  }, {});
  return (
    <nav>
      {Object.entries(groups).map(([group, items]) => (
        <div className="nav-group" key={group}>
          <p>{group}</p>
          {items.map(({ id, label, icon: Icon }) => (
            <button className={screen === id ? "active" : ""} key={id} onClick={() => setScreen(id)}>
              <Icon size={17} />
              {label}
            </button>
          ))}
        </div>
      ))}
    </nav>
  );
}

function Screen({ screen, context }) {
  const map = {
    home: <HomeScreen {...context} />,
    dashboards: <DashboardsScreen {...context} />,
    funnels: <FunnelsScreen {...context} />,
    retention: <RetentionScreen {...context} />,
    engagement: <EngagementScreen {...context} />,
    campaigns: <CampaignsScreen {...context} />,
    journeys: <JourneysScreen />,
    segments: <SegmentsScreen trackEvent={context.trackEvent} busy={context.busy} />,
    events: <EventsScreen {...context} />,
    users: <UsersScreen {...context} />,
    billing: <BillingScreen {...context} />,
    settings: <SettingsScreen {...context} />
  };
  return map[screen] || map.home;
}

function HomeScreen({ summary, apiKey, company, regenerateAppId, busy }) {
  return (
    <>
      <MetricStrip summary={summary} />
      <section className="layout-grid overview-grid">
        <Panel eyebrow="Home" icon={<BarChart3 />} title="Workspace performance">
          <div className="empty-state">
            <Database size={22} />
            <strong>Analytics are powered by ClickHouse.</strong>
            <p>Send events with the mobile SDKs, then use Dashboards, Funnels, Retention, and Engagement to query live tenant data.</p>
          </div>
        </Panel>
        <Panel eyebrow="SDK setup" icon={<KeyRound />} title="Workspace keys">
          <TokenBox apiKey={apiKey} company={company} regenerateAppId={regenerateAppId} busy={busy} />
        </Panel>
      </section>
    </>
  );
}

function DashboardsScreen({ queryResult, runQuery, busy }) {
  return (
    <section className="layout-grid analytics-grid">
      <Panel eyebrow="Custom dashboards" icon={<Search />} title="ClickHouse query builder">
        <QueryBuilder runQuery={runQuery} queryResult={queryResult} busy={busy} />
      </Panel>
      <Panel eyebrow="Pinned cards" icon={<Blocks />} title="Saved analytics">
        <div className="empty-state">
          <Blocks size={22} />
          <strong>No saved cards yet.</strong>
          <p>Run a ClickHouse query and save it later as a dashboard card.</p>
        </div>
      </Panel>
    </section>
  );
}

function FunnelsScreen({ activeCompanyId }) {
  const [steps, setSteps] = useState(["", ""]);
  const [rows, setRows] = useState([]);
  const [executedSql, setExecutedSql] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function runFunnel(event) {
    event.preventDefault();
    setError("");
    const cleanSteps = steps.map((step) => step.trim()).filter(Boolean);
    if (!activeCompanyId) return setError("Create or login to a company workspace first.");
    if (cleanSteps.length < 2) return setError("Add at least two event steps.");
    setLoading(true);
    try {
      const sql = buildFunnelSql(cleanSteps);
      const data = await api(`/api/v1/companies/${activeCompanyId}/analytics/query`, {
        method: "POST",
        body: JSON.stringify({ sql, limit: cleanSteps.length })
      });
      setRows(data.rows || []);
      setExecutedSql(data.executedSql);
    } catch (queryError) {
      setError(queryError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="layout-grid analytics-grid">
      <Panel eyebrow="Funnels" icon={<GitBranch />} title="Create funnel from events">
        <form onSubmit={runFunnel} className="funnel-builder">
          {steps.map((step, index) => (
            <div className="step-input" key={index}>
              <span>{index + 1}</span>
              <input value={step} onChange={(event) => setSteps((current) => current.map((item, itemIndex) => itemIndex === index ? event.target.value : item))} placeholder={`Event step ${index + 1}`} />
              {steps.length > 2 && <button type="button" className="secondary" onClick={() => setSteps((current) => current.filter((_, itemIndex) => itemIndex !== index))}>Remove</button>}
            </div>
          ))}
          <div className="query-actions">
            <button type="button" className="secondary" onClick={() => setSteps((current) => [...current, ""])}><Plus size={17} /> Add step</button>
            <button disabled={loading}><Search size={17} /> Run funnel</button>
          </div>
          {error && <div className="login-error">{error}</div>}
        </form>
        <FunnelResult rows={rows} />
      </Panel>
      <Panel eyebrow="ClickHouse" icon={<Database />} title="Generated query">
        {executedSql ? <div className="result"><code>{executedSql}</code></div> : <p className="empty">Run a funnel to see the generated tenant-scoped ClickHouse query.</p>}
      </Panel>
    </section>
  );
}

function RetentionScreen({ activeCompanyId }) {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function runRetention(event) {
    event.preventDefault();
    setError("");
    const form = new FormData(event.currentTarget);
    if (!activeCompanyId) return setError("Create or login to a company workspace first.");
    setLoading(true);
    try {
      const sql = buildRetentionSql(form.get("cohortEvent"), form.get("returnEvent"));
      const data = await api(`/api/v1/companies/${activeCompanyId}/analytics/query`, {
        method: "POST",
        body: JSON.stringify({ sql, limit: 14 })
      });
      setRows(data.rows || []);
    } catch (queryError) {
      setError(queryError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="layout-grid analytics-grid">
      <Panel eyebrow="Retention" icon={<CircleDot />} title="User retention cohorts">
        <form onSubmit={runRetention} className="inline-form">
          <input name="cohortEvent" placeholder="Cohort event, e.g. app_opened" required />
          <input name="returnEvent" placeholder="Return event, e.g. app_opened" required />
          <button disabled={loading}><Search size={17} /> Run retention</button>
        </form>
        {error && <div className="login-error">{error}</div>}
        <Table rows={rows} columns={["cohortDate", "users", "d1", "d3", "d7", "d14"]} empty="Run a retention query to load ClickHouse cohorts." />
      </Panel>
      <Panel eyebrow="Stickiness" icon={<TrendingUp />} title="Engagement health">
        <div className="empty-state">
          <TrendingUp size={22} />
          <strong>No derived retention cards yet.</strong>
          <p>Retention health is calculated from the cohort query results above.</p>
        </div>
      </Panel>
    </section>
  );
}

function EngagementScreen({ activeCompanyId }) {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function runEngagement(event) {
    event.preventDefault();
    setError("");
    const form = new FormData(event.currentTarget);
    if (!activeCompanyId) return setError("Create or login to a company workspace first.");
    setLoading(true);
    try {
      const sql = buildEngagementSql(form.get("propertyName") || "channel");
      const data = await api(`/api/v1/companies/${activeCompanyId}/analytics/query`, {
        method: "POST",
        body: JSON.stringify({ sql, limit: 100 })
      });
      setRows(data.rows || []);
    } catch (queryError) {
      setError(queryError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="layout-grid overview-grid">
      <Panel eyebrow="Engagement" icon={<TrendingUp />} title="Channel engagement">
        <form onSubmit={runEngagement} className="inline-form">
          <input name="propertyName" placeholder="Event property to group by, e.g. channel" defaultValue="channel" />
          <button disabled={loading}><Search size={17} /> Run engagement</button>
        </form>
        {error && <div className="login-error">{error}</div>}
        <Table rows={rows} columns={["groupValue", "events", "users"]} empty="Run engagement to load ClickHouse metrics." />
      </Panel>
      <Panel eyebrow="Goals" icon={<MousePointerClick />} title="Conversion metrics">
        <div className="empty-state">
          <MousePointerClick size={22} />
          <strong>No goal query selected.</strong>
          <p>Use Funnels or Dashboards to calculate conversion metrics from real events.</p>
        </div>
      </Panel>
    </section>
  );
}

function CampaignsScreen({ createCampaign, campaigns, busy }) {
  return (
    <section className="layout-grid campaign-grid">
      <Panel eyebrow="Engage" icon={<Bell />} title="Create push campaign">
        <CampaignForm createCampaign={createCampaign} busy={busy} />
      </Panel>
      <Panel eyebrow="Campaign analytics" icon={<Activity />} title="Campaign list">
        <Table rows={campaigns} columns={["name", "title", "status", "sentAt"]} empty="No campaigns yet." />
      </Panel>
    </section>
  );
}

function JourneysScreen() {
  return (
    <section className="layout-grid mid-grid">
      <Panel eyebrow="Automation" icon={<Workflow />} title="Journey canvas">
        <div className="empty-state">
          <Workflow size={22} />
          <strong>No journey created yet.</strong>
          <p>Create a journey from segments and campaigns. Metrics will be calculated from ClickHouse once journey events are tracked.</p>
        </div>
      </Panel>
      <Panel eyebrow="Journey metrics" icon={<BarChart3 />} title="Lifecycle performance">
        <Table rows={[]} columns={["journey", "entered", "completed", "conversion"]} empty="No ClickHouse journey metrics yet." />
      </Panel>
    </section>
  );
}

function SegmentsScreen({ trackEvent, busy }) {
  return (
    <section className="layout-grid mid-grid">
      <Panel eyebrow="Audience" icon={<Filter />} title="Segment builder">
        <SegmentBuilder />
        <EventForm trackEvent={trackEvent} busy={busy} />
      </Panel>
      <Panel eyebrow="Segments" icon={<Users />} title="Audience library">
        <Table rows={[]} columns={["segment", "users", "rule"]} empty="No saved segments yet." />
      </Panel>
    </section>
  );
}

function EventsScreen({ trackEvent, busy, apiKey, activeCompanyId, company, regenerateAppId }) {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function loadEvents() {
    setError("");
    if (!activeCompanyId) return setError("Create or login to a company workspace first.");
    setLoading(true);
    try {
      const data = await api(`/api/v1/companies/${activeCompanyId}/analytics/query`, {
        method: "POST",
        body: JSON.stringify({ sql: defaultQuery, limit: 100 })
      });
      setRows(data.rows || []);
    } catch (queryError) {
      setError(queryError.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="layout-grid analytics-grid">
      <Panel eyebrow="Events" icon={<Send />} title="Send test event">
        <EventForm trackEvent={trackEvent} busy={busy} />
      </Panel>
      <Panel eyebrow="SDK" icon={<KeyRound />} title="Event collection key">
        <TokenBox apiKey={apiKey} company={company} regenerateAppId={regenerateAppId} busy={busy} />
        <button className="secondary load-events" disabled={loading} onClick={loadEvents}><Search size={17} /> Load ClickHouse events</button>
        {error && <div className="login-error">{error}</div>}
        <Table rows={rows} columns={["eventName", "events", "users"]} empty="No ClickHouse events loaded yet." />
      </Panel>
    </section>
  );
}

function UsersScreen({ addMember, members, busy }) {
  return (
    <section className="layout-grid people-grid">
      <Panel eyebrow="Access" icon={<Users />} title="Invite company users">
        <MemberForm addMember={addMember} busy={busy} />
      </Panel>
      <Panel eyebrow="Members" icon={<ShieldCheck />} title="User list">
        <Table rows={members} columns={["name", "email", "role", "active"]} empty="No members yet." />
      </Panel>
    </section>
  );
}

function BillingScreen({ plans, activatePlan, busy, subscription }) {
  return (
    <section className="layout-grid people-grid">
      <Panel eyebrow="Plan" icon={<CreditCard />} title="Trial and subscription">
        <PlanGrid plans={plans} activatePlan={activatePlan} busy={busy} />
      </Panel>
      <Panel eyebrow="Status" icon={<Activity />} title="Billing health">
        <dl className="details">
          <dt>Subscription</dt><dd>{subscription?.status || "No plan"}</dd>
          <dt>Current period</dt><dd>{subscription?.currentPeriodStartsAt || "Not started"}</dd>
          <dt>Trial end</dt><dd>{subscription?.trialEndsAt || "Not started"}</dd>
        </dl>
      </Panel>
    </section>
  );
}

function SettingsScreen({ activeCompanyId, company, subscription, usage, apiKey, uploadFirebaseCredential, firebaseStatus, regenerateAppId, busy }) {
  return (
    <section className="layout-grid analytics-grid">
      <Panel eyebrow="Security" icon={<ShieldCheck />} title="Tenant guardrails">
        <dl className="details">
          <dt>Workspace ID</dt><dd>{activeCompanyId || "Create a workspace first"}</dd>
          <dt>Mobile App ID</dt><dd>{company?.appId || "Generate after creating workspace"}</dd>
          <dt>Operational DB</dt><dd>{company?.operationalDatabase || "Shared"}</dd>
          <dt>Analytics DB</dt><dd>{company?.analyticsDatabase || "Default"}</dd>
          <dt>Isolation mode</dt><dd>{company?.dataIsolationMode || "Shared partition"}</dd>
          <dt>Company status</dt><dd>{company?.status || "Not started"}</dd>
          <dt>Subscription</dt><dd>{subscription?.status || "No plan"}</dd>
          <dt>Payment required</dt><dd>{usage?.paymentRequired ? "Yes" : "No"}</dd>
        </dl>
      </Panel>
      <Panel eyebrow="API" icon={<KeyRound />} title="Keys and integrations">
        <TokenBox apiKey={apiKey} company={company} regenerateAppId={regenerateAppId} busy={busy} />
        <form className="firebase-form" onSubmit={uploadFirebaseCredential}>
          <textarea name="serviceAccountJson" placeholder="Paste Firebase service account JSON for this company" required />
          <button><KeyRound size={17} /> Save Firebase credentials</button>
        </form>
        {firebaseStatus && (
          <dl className="details integration-status">
            <dt>Firebase project</dt><dd>{firebaseStatus.projectId}</dd>
            <dt>Client email</dt><dd>{firebaseStatus.clientEmail}</dd>
            <dt>Status</dt><dd>{firebaseStatus.active ? "Active" : "Inactive"}</dd>
          </dl>
        )}
      </Panel>
    </section>
  );
}

function MetricStrip({ summary }) {
  return (
    <section className="metric-strip">
      {summary.map((item) => (
        <article key={item.label}>
          <span>{item.label}</span>
          <strong>{item.value}</strong>
          <small>{item.change}</small>
        </article>
      ))}
    </section>
  );
}

function Panel({ eyebrow, icon, title, children }) {
  return (
    <article className="panel">
      <div className="panel-title">
        <div className="panel-icon">{React.cloneElement(icon, { size: 19 })}</div>
        <div>
          <span>{eyebrow}</span>
          <h2>{title}</h2>
        </div>
      </div>
      {children}
    </article>
  );
}

function WorkspaceForm({ createCompany }) {
  return (
    <form onSubmit={createCompany} className="compact-form">
      <input name="companyName" placeholder="Company name" required />
      <input name="website" placeholder="Website" />
      <select name="industry" defaultValue="saas">
        <option value="saas">SaaS / digital product</option>
        <option value="retail">Retail / commerce</option>
        <option value="finance">Finance / fintech</option>
        <option value="healthcare">Healthcare</option>
        <option value="other">Other</option>
      </select>
      <label className="check-row">
        <input type="checkbox" name="financeCompany" />
        <span>Finance company, isolate analytics DB</span>
      </label>
      <input name="ownerName" placeholder="Owner name" required />
      <input name="ownerEmail" placeholder="Owner email" type="email" required />
      <button><Plus size={17} /> Create workspace</button>
    </form>
  );
}

function TokenBox({ apiKey, company, regenerateAppId, busy }) {
  return (
    <div className="token-box">
      <KeyRound size={17} />
      <div>
        <span>Mobile App ID</span>
        <code>{company?.appId || "Create a workspace to generate an App ID"}</code>
        <span>Server API key</span>
        <code>{apiKey || "Create a workspace to issue a key"}</code>
      </div>
      {company && regenerateAppId && (
        <button type="button" className="secondary compact-action" disabled={busy} onClick={regenerateAppId}>
          <KeyRound size={16} /> Regenerate
        </button>
      )}
    </div>
  );
}

function ActivityChart() {
  return (
    <div className="chart-card">
      <div className="chart-head">
        <div><strong>Campaign activity</strong><span>Last 7 days</span></div>
        <button className="icon-button" aria-label="View dashboard"><Eye size={17} /></button>
      </div>
      <div className="bars">
        {[48, 63, 42, 78, 70, 88, 66, 91, 74, 83, 57, 69].map((height, index) => (
          <span key={index} style={{ height: `${height}%` }} />
        ))}
      </div>
    </div>
  );
}

function ChannelGrid() {
  return (
    <div className="channel-grid">
      {channelPerformance.map(({ channel, icon: Icon, sent, ctr, color }) => (
        <div className={`channel ${color}`} key={channel}>
          <Icon size={18} />
          <div><strong>{channel}</strong><span>{sent} sent / {ctr} CTR</span></div>
        </div>
      ))}
    </div>
  );
}

function SegmentBuilder() {
  return (
    <div className="segment-builder">
      <div><span>Define segment rules using event names and properties already present in ClickHouse.</span></div>
      <div><input placeholder="Event name" /><em>equals</em><input placeholder="Property/value rule" /></div>
      <div><input placeholder="Additional condition" /><em>and</em><input placeholder="Value" /></div>
    </div>
  );
}

function JourneyStep({ step, index }) {
  return (
    <div className="journey-step">
      <span>{index + 1}</span>
      <div><strong>{step.label}</strong><small>{step.type}</small></div>
    </div>
  );
}

function EventForm({ trackEvent, busy }) {
  return (
    <form onSubmit={trackEvent} className="inline-form">
      <input name="userId" placeholder="User ID" defaultValue="user-123" required />
      <input name="eventName" placeholder="Event name" defaultValue="product_viewed" required />
      <button disabled={busy}><Send size={17} /> Track event</button>
    </form>
  );
}

function CampaignForm({ createCampaign, busy }) {
  return (
    <form onSubmit={createCampaign}>
      <input name="name" placeholder="Campaign name" required />
      <input name="title" placeholder="Push title" required />
      <textarea name="body" placeholder="Push body" required />
      <input name="targetUserIds" placeholder="Target user IDs, comma separated. Empty broadcasts." />
      <button disabled={busy}><Bell size={17} /> Send campaign</button>
    </form>
  );
}

function MemberForm({ addMember, busy }) {
  return (
    <form onSubmit={addMember} className="inline-form">
      <input name="name" placeholder="Name" required />
      <input name="email" placeholder="Email" type="email" required />
      <select name="role" defaultValue="MARKETER">
        <option>ADMIN</option>
        <option>MARKETER</option>
        <option>DEVELOPER</option>
        <option>VIEWER</option>
      </select>
      <button disabled={busy}><Plus size={17} /> Invite</button>
    </form>
  );
}

function PlanGrid({ plans, activatePlan, busy }) {
  return (
    <div className="plan-grid">
      {(plans.length ? plans : [{ name: "Starter", monthlyPrice: 29 }, { name: "Growth", monthlyPrice: 99 }]).map((plan) => (
        <article key={plan.id || plan.name}>
          <h3>{plan.name}</h3>
          <strong>${plan.monthlyPrice}/mo</strong>
          <p>{plan.includedEvents || "100K+"} events, {plan.includedPushes || "25K+"} pushes.</p>
          <button disabled={!plan.id || busy} onClick={() => activatePlan(plan.id)}>
            <CreditCard size={17} /> Activate
          </button>
        </article>
      ))}
    </div>
  );
}

function QueryBuilder({ runQuery, queryResult, busy }) {
  return (
    <>
      <form onSubmit={runQuery}>
        <textarea name="sql" defaultValue={defaultQuery} className="sql" />
        <div className="query-actions">
          <input name="limit" type="number" defaultValue="100" min="1" max="1000" />
          <button disabled={busy}><Search size={17} /> Run query</button>
        </div>
      </form>
      {queryResult && (
        <div className="result">
          <code>{queryResult.executedSql}</code>
          <Table rows={queryResult.rows} columns={Object.keys(queryResult.rows?.[0] || {})} empty="No rows returned." />
        </div>
      )}
    </>
  );
}

function FunnelResult({ rows }) {
  if (!rows.length) {
    return <p className="empty">Run the funnel to load real ClickHouse step counts.</p>;
  }
  const first = Number(rows[0]?.users || 0);
  return (
    <div className="funnel">
      {rows.map((step, index) => {
        const users = Number(step.users || 0);
        const rate = Number(step.conversionRate ?? (first ? (users / first) * 100 : 0));
        return (
          <div className="funnel-step" key={`${step.eventName}-${index}`}>
            <div>
              <strong>{step.stepOrder}. {step.eventName}</strong>
              <span>{compact(users)} users</span>
            </div>
            <div className="funnel-track"><span style={{ width: `${Math.max(0, Math.min(rate, 100))}%` }} /></div>
            <b>{Number.isFinite(rate) ? `${rate.toFixed(2)}%` : "0%"}</b>
          </div>
        );
      })}
    </div>
  );
}

function buildFunnelSql(steps) {
  const clean = steps.map(validateEventName);
  const time = eventTimeExpression();
  const minColumns = clean.map((step, index) => `minIf(${time}, eventName = ${sqlString(step)}) AS step_${index + 1}`).join(",\n    ");
  const eventList = clean.map(sqlString).join(", ");
  const firstCondition = "step_1 IS NOT NULL";
  const selects = clean.map((step, index) => {
    const order = index + 1;
    const conditions = Array.from({ length: order }, (_, conditionIndex) => {
      if (conditionIndex === 0) return "step_1 IS NOT NULL";
      return `step_${conditionIndex + 1} IS NOT NULL AND step_${conditionIndex + 1} >= step_${conditionIndex}`;
    }).join(" AND ");
    return `SELECT ${order} AS stepOrder, ${sqlString(step)} AS eventName, countIf(${conditions}) AS users, round(countIf(${conditions}) * 100 / nullIf(any(total), 0), 2) AS conversionRate FROM user_steps CROSS JOIN first_count`;
  }).join("\nUNION ALL\n");
  return `WITH
  user_steps AS (
    SELECT
      userId,
      ${minColumns}
    FROM processed_events
    WHERE appId = {{appId}}
      AND eventName IN (${eventList})
    GROUP BY userId
  ),
  first_count AS (
    SELECT countIf(${firstCondition}) AS total FROM user_steps
  )
${selects}
ORDER BY stepOrder`;
}

function buildRetentionSql(cohortEvent, returnEvent) {
  const cohort = validateEventName(String(cohortEvent || ""));
  const returning = validateEventName(String(returnEvent || ""));
  const time = eventTimeExpression();
  return `WITH
  cohort_users AS (
    SELECT userId, toDate(min(${time})) AS cohortDate
    FROM processed_events
    WHERE appId = {{appId}}
      AND eventName = ${sqlString(cohort)}
    GROUP BY userId
  ),
  return_users AS (
    SELECT userId, toDate(${time}) AS returnDate
    FROM processed_events
    WHERE appId = {{appId}}
      AND eventName = ${sqlString(returning)}
    GROUP BY userId, returnDate
  )
SELECT
  cohortDate,
  countDistinct(c.userId) AS users,
  round(countDistinctIf(c.userId, r.returnDate = cohortDate + 1) * 100 / nullIf(users, 0), 2) AS d1,
  round(countDistinctIf(c.userId, r.returnDate = cohortDate + 3) * 100 / nullIf(users, 0), 2) AS d3,
  round(countDistinctIf(c.userId, r.returnDate = cohortDate + 7) * 100 / nullIf(users, 0), 2) AS d7,
  round(countDistinctIf(c.userId, r.returnDate = cohortDate + 14) * 100 / nullIf(users, 0), 2) AS d14
FROM cohort_users c
LEFT JOIN return_users r ON c.userId = r.userId
GROUP BY cohortDate
ORDER BY cohortDate DESC`;
}

function buildEngagementSql(propertyName) {
  const property = validatePropertyName(String(propertyName || "channel"));
  return `SELECT
  ifNull(nullIf(JSONExtractString(toString(properties), ${sqlString(property)}), ''), 'unknown') AS groupValue,
  count() AS events,
  uniqExact(userId) AS users
FROM processed_events
WHERE appId = {{appId}}
GROUP BY groupValue
ORDER BY events DESC`;
}

function eventTimeExpression() {
  return "ifNull(parseDateTimeBestEffortOrNull(processedAt), parseDateTimeBestEffortOrNull(ingestedAt))";
}

function validateEventName(value) {
  const eventName = value.trim();
  if (!/^[A-Za-z0-9_.:-]{1,120}$/.test(eventName)) {
    throw new Error("Event names can contain letters, numbers, underscore, dot, colon, or dash.");
  }
  return eventName;
}

function validatePropertyName(value) {
  const property = value.trim();
  if (!/^[A-Za-z0-9_.:-]{1,80}$/.test(property)) {
    throw new Error("Property names can contain letters, numbers, underscore, dot, colon, or dash.");
  }
  return property;
}

function sqlString(value) {
  return `'${String(value).replace(/\\/g, "\\\\").replace(/'/g, "''")}'`;
}

function MiniCard({ label, value }) {
  return <article><span>{label}</span><strong>{value}</strong></article>;
}

function Table({ rows, columns, empty }) {
  if (!rows?.length || !columns?.length) return <p className="empty">{empty}</p>;
  return (
    <div className="table-wrap">
      <table>
        <thead><tr>{columns.map((column) => <th key={column}>{column}</th>)}</tr></thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={row.id || index}>{columns.map((column) => <td key={column}>{formatCell(row[column])}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function formatCell(value) {
  if (value == null) return "";
  if (typeof value === "boolean") return value ? "Yes" : "No";
  if (typeof value === "object") return JSON.stringify(value);
  return String(value);
}

function compact(value) {
  return new Intl.NumberFormat("en", { notation: "compact" }).format(value);
}

function screenTitle(id) {
  return screens.find((item) => item.id === id)?.label || "Home";
}

createRoot(document.getElementById("root")).render(<App />);
