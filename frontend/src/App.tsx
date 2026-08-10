import { createContext, FormEvent, ReactNode, useContext, useEffect, useMemo, useState } from 'react';
import { Link, Navigate, Route, Routes, useLocation, useNavigate, useParams } from 'react-router-dom';
import { BarChart3, CreditCard, FileText, History, LayoutDashboard, LogOut, Shield, Upload, UserRound } from 'lucide-react';
import { AnalysisDetail, AnalysisSummary, ApiError, AuthResponse, CreditPackage, NetworkError, Purchase, User, api, formatMoney } from './api';

type AuthContextValue = {
  user: User | null;
  token: string | null;
  setSession: (auth: AuthResponse) => void;
  logout: () => void;
  refreshMe: () => Promise<void>;
};

const AuthContext = createContext<AuthContextValue | null>(null);

function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('Auth context missing');
  return value;
}

export default function App() {
  const [user, setUser] = useState<User | null>(() => JSON.parse(localStorage.getItem('ra_user') || 'null'));
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('ra_access_token'));

  const setSession = (auth: AuthResponse) => {
    setUser(auth.user);
    setToken(auth.accessToken);
    localStorage.setItem('ra_user', JSON.stringify(auth.user));
    localStorage.setItem('ra_access_token', auth.accessToken);
    localStorage.setItem('ra_refresh_token', auth.refreshToken);
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('ra_user');
    localStorage.removeItem('ra_access_token');
    localStorage.removeItem('ra_refresh_token');
  };

  const refreshMe = async () => {
    if (!token) return;
    const fresh = await api<User>('/api/me', {}, token);
    setUser(fresh);
    localStorage.setItem('ra_user', JSON.stringify(fresh));
  };

  const context = useMemo(() => ({ user, token, setSession, logout, refreshMe }), [user, token]);

  return (
    <AuthContext.Provider value={context}>
      <Routes>
        <Route path="/" element={user ? <Navigate to="/dashboard" /> : <Landing />} />
        <Route path="/login" element={<AuthPage mode="login" />} />
        <Route path="/register" element={<AuthPage mode="register" />} />
        <Route path="/dashboard" element={<Protected><AppShell><Dashboard /></AppShell></Protected>} />
        <Route path="/upload" element={<Protected><AppShell><UploadPage /></AppShell></Protected>} />
        <Route path="/history" element={<Protected><AppShell><HistoryPage /></AppShell></Protected>} />
        <Route path="/analyses/:id" element={<Protected><AppShell><AnalysisDetailPage /></AppShell></Protected>} />
        <Route path="/credits" element={<Protected><AppShell><CreditsPage /></AppShell></Protected>} />
        <Route path="/admin" element={<AdminOnly><AppShell><AdminPage /></AppShell></AdminOnly>} />
      </Routes>
    </AuthContext.Provider>
  );
}

function Landing() {
  return (
    <main className="landing">
      <section className="landing-panel">
        <div>
          <p className="eyebrow">AI Resume Analyzer</p>
          <h1>Resume analysis with credits, history, and admin controls.</h1>
          <p className="lead">A clean product-grade rebuild of the legacy Python analyzer using React, Spring Boot, MySQL, and a Python AI service.</p>
          <div className="actions">
            <Link className="button primary" to="/register">Create account</Link>
            <Link className="button secondary" to="/login">Sign in</Link>
          </div>
        </div>
        <div className="metrics-strip" aria-label="Product highlights">
          <Metric label="Free credits" value="2" />
          <Metric label="Stored files" value="0" />
          <Metric label="Admin flow" value="Full" />
        </div>
      </section>
    </main>
  );
}

function AuthPage({ mode }: { mode: 'login' | 'register' }) {
  const { setSession } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    const form = new FormData(event.currentTarget);
    try {
      const path = mode === 'login' ? '/api/auth/login' : '/api/auth/register';
      const payload = mode === 'login'
        ? { email: form.get('email'), password: form.get('password') }
        : { email: form.get('email'), fullName: form.get('fullName'), password: form.get('password') };
      const auth = await api<AuthResponse>(path, { method: 'POST', body: JSON.stringify(payload) });
      setSession(auth);
      navigate('/dashboard');
    } catch (err) {
      setError(err instanceof ApiError || err instanceof NetworkError ? err.message : 'Authentication failed.');
    } finally {
      setLoading(false);
    }
  };

  const googleDemo = async () => {
    const email = window.prompt('Google demo email');
    if (!email) return;
    const fullName = window.prompt('Full name') || email.split('@')[0];
    const auth = await api<AuthResponse>('/api/auth/google', { method: 'POST', body: JSON.stringify({ email, fullName, idToken: 'demo' }) });
    setSession(auth);
    navigate('/dashboard');
  };

  return (
    <main className="auth-page">
      <form className="panel auth-card" onSubmit={submit}>
        <p className="eyebrow">{mode === 'login' ? 'Welcome back' : 'Start with 2 free credits'}</p>
        <h1>{mode === 'login' ? 'Sign in' : 'Create account'}</h1>
        {mode === 'register' && <Field label="Full name" name="fullName" autoComplete="name" />}
        <Field label="Email" name="email" type="email" autoComplete="email" />
        <Field label="Password" name="password" type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} />
        {error && <p className="error" role="alert">{error}</p>}
        <button className="button primary full" disabled={loading}>{loading ? 'Working...' : mode === 'login' ? 'Sign in' : 'Register'}</button>
        <button className="button secondary full" type="button" onClick={googleDemo}>Continue with Google</button>
        <p className="muted center">{mode === 'login' ? <Link to="/register">Create an account</Link> : <Link to="/login">Already have an account?</Link>}</p>
      </form>
    </main>
  );
}

function AppShell({ children }: { children: ReactNode }) {
  const { user, logout } = useAuth();
  const location = useLocation();
  const nav = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/upload', label: 'Upload', icon: Upload },
    { to: '/history', label: 'History', icon: History },
    { to: '/credits', label: 'Credits', icon: CreditCard },
  ];
  if (user?.role === 'ADMIN') nav.push({ to: '/admin', label: 'Admin', icon: Shield });

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <Link to="/dashboard" className="brand"><FileText size={22} /> Resume Analyzer</Link>
        <nav>
          {nav.map((item) => {
            const Icon = item.icon;
            return <Link className={location.pathname === item.to ? 'nav-item active' : 'nav-item'} to={item.to} key={item.to}><Icon size={18} /> {item.label}</Link>;
          })}
        </nav>
        <div className="sidebar-footer">
          <div className="user-pill"><UserRound size={18} /><span>{user?.fullName}</span></div>
          <button className="nav-item" onClick={logout}><LogOut size={18} /> Sign out</button>
        </div>
      </aside>
      <main className="content">{children}</main>
    </div>
  );
}

function Dashboard() {
  const { user } = useAuth();
  const [history, setHistory] = useState<AnalysisSummary[]>([]);
  useAuthedEffect(async (token) => setHistory(await api<AnalysisSummary[]>('/api/analyses', {}, token)), []);
  return (
    <Page title="Dashboard" description="Upload, review, and manage resume analysis credits.">
      <div className="grid three">
        <Metric label="Credits" value={String(user?.credits ?? 0)} />
        <Metric label="Analyses" value={String(history.length)} />
        <Metric label="Role" value={user?.role ?? '-'} />
      </div>
      <section className="panel">
        <div className="section-header">
          <h2>Recent analyses</h2>
          <Link className="button secondary" to="/upload">Analyze CV</Link>
        </div>
        <AnalysisTable rows={history.slice(0, 5)} />
      </section>
    </Page>
  );
}

function UploadPage() {
  const { token, refreshMe } = useAuth();
  const navigate = useNavigate();
  const [status, setStatus] = useState('');
  const [error, setError] = useState('');

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setStatus('Analyzing resume...');
    setError('');
    const form = new FormData(event.currentTarget);
    try {
      const result = await api<AnalysisDetail>('/api/analyses', { method: 'POST', body: form }, token ?? undefined);
      await refreshMe();
      navigate(`/analyses/${result.id}`);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Upload failed.');
    } finally {
      setStatus('');
    }
  };

  return (
    <Page title="Upload CV" description="PDF only, up to 5MB. The source file is not stored after analysis.">
      <form className="panel upload-box" onSubmit={submit}>
        <input aria-label="Resume PDF" name="file" type="file" accept="application/pdf" required />
        <button className="button primary" disabled={Boolean(status)}>{status || 'Analyze resume'}</button>
        {error && <p className="error" role="alert">{error}</p>}
      </form>
    </Page>
  );
}

function HistoryPage() {
  const [rows, setRows] = useState<AnalysisSummary[]>([]);
  useAuthedEffect(async (token) => setRows(await api<AnalysisSummary[]>('/api/analyses', {}, token)), []);
  return <Page title="Analysis History" description="Previous results saved as metadata and structured analysis only."><section className="panel"><AnalysisTable rows={rows} /></section></Page>;
}

function AnalysisDetailPage() {
  const { id } = useParams();
  const [analysis, setAnalysis] = useState<AnalysisDetail | null>(null);
  useAuthedEffect(async (token) => setAnalysis(await api<AnalysisDetail>(`/api/analyses/${id}`, {}, token)), [id]);
  if (!analysis) return <Page title="Analysis" description="Loading result..." />;
  return (
    <Page title={analysis.fileName} description={`${analysis.predictedField ?? 'NA'} • Score ${analysis.resumeScore}`}>
      <div className="grid three">
        <Metric label="Candidate" value={analysis.candidateName ?? 'Unknown'} />
        <Metric label="Level" value={analysis.candidateLevel ?? 'NA'} />
        <Metric label="Pages" value={String(analysis.noOfPages)} />
      </div>
      <section className="panel"><h2>Skills</h2><TagList items={analysis.skills} /></section>
      <section className="panel"><h2>Recommended skills</h2><TagList items={analysis.recommendedSkills} /></section>
      <section className="panel"><h2>Courses</h2>{analysis.recommendedCourses.length ? analysis.recommendedCourses.map((c) => <p key={c.url}><a href={c.url} target="_blank" rel="noreferrer">{c.name}</a></p>) : <p className="muted">No courses available.</p>}</section>
    </Page>
  );
}

function CreditsPage() {
  const { token, refreshMe } = useAuth();
  const [packages, setPackages] = useState<CreditPackage[]>([]);
  const [message, setMessage] = useState('');
  useAuthedEffect(async () => setPackages(await api<CreditPackage[]>('/api/credit-packages')), []);

  const purchase = async (packageId: number) => {
    await api<Purchase>('/api/purchases', { method: 'POST', body: JSON.stringify({ packageId }) }, token ?? undefined);
    await refreshMe();
    setMessage('Credits added successfully.');
  };

  return (
    <Page title="Credits" description="Mock purchases complete instantly in this portfolio build.">
      {message && <p className="success">{message}</p>}
      <div className="grid three">{packages.map((pack) => <section className="panel package" key={pack.id}><h2>{pack.name}</h2><p className="price">{pack.credits} credits</p><p className="muted">{formatMoney(pack.priceCents, pack.currency)}</p><button className="button primary full" onClick={() => purchase(pack.id)}>Buy credits</button></section>)}</div>
    </Page>
  );
}

function AdminPage() {
  const { token } = useAuth();
  const [users, setUsers] = useState<User[]>([]);
  const [analyses, setAnalyses] = useState<AnalysisSummary[]>([]);
  const [purchases, setPurchases] = useState<Purchase[]>([]);
  const [stats, setStats] = useState<any>(null);
  const [message, setMessage] = useState('');

  const load = async (authToken: string) => {
    const [u, a, p, s] = await Promise.all([
      api<User[]>('/api/admin/users', {}, authToken),
      api<AnalysisSummary[]>('/api/admin/analyses', {}, authToken),
      api<Purchase[]>('/api/admin/purchases', {}, authToken),
      api<any>('/api/admin/stats', {}, authToken),
    ]);
    setUsers(u); setAnalyses(a); setPurchases(p); setStats(s);
  };

  useAuthedEffect(async (token) => {
    await load(token);
  }, []);

  const adjust = async (userId: number) => {
    if (!token) return;
    const amount = Number(window.prompt('Credit amount, use negative number to subtract'));
    if (!Number.isFinite(amount) || amount === 0) return;
    const note = window.prompt('Adjustment note') || 'Admin adjustment';
    await api<void>(`/api/admin/users/${userId}/credits/adjust`, { method: 'POST', body: JSON.stringify({ amount, note }) }, token);
    setMessage('Credits adjusted.');
    await load(token);
  };

  const exportCsv = async () => {
    if (!token) return;
    const response = await fetch(`${import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'}/api/admin/exports/analyses.csv`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    const blob = await response.blob();
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = 'analyses.csv';
    anchor.click();
    URL.revokeObjectURL(url);
  };

  return (
    <Page title="Admin" description="Users, analysis history, purchases, credits, charts, and CSV export.">
      {message && <p className="success">{message}</p>}
      <div className="grid four">
        <Metric label="Users" value={String(stats?.users ?? 0)} />
        <Metric label="Analyses" value={String(stats?.analyses ?? 0)} />
        <Metric label="Purchases" value={String(stats?.purchases ?? 0)} />
        <Metric label="Credits" value={String(stats?.creditsInCirculation ?? 0)} />
      </div>
      <section className="panel"><div className="section-header"><h2>Users</h2><button className="button secondary" onClick={exportCsv}>Export CSV</button></div><UserTable rows={users} onAdjust={adjust} /></section>
      <section className="panel"><h2>Recent analyses</h2><AnalysisTable rows={analyses} /></section>
      <section className="panel"><h2>Purchases</h2><PurchaseTable rows={purchases} /></section>
    </Page>
  );
}

function Protected({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  return user ? <>{children}</> : <Navigate to="/login" />;
}

function AdminOnly({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  return user?.role === 'ADMIN' ? <>{children}</> : <Navigate to="/dashboard" />;
}

function Page({ title, description, children }: { title: string; description: string; children?: ReactNode }) {
  return <div className="page"><header className="page-header"><h1>{title}</h1><p>{description}</p></header>{children}</div>;
}

function Field({ label, name, type = 'text', autoComplete }: { label: string; name: string; type?: string; autoComplete?: string }) {
  return <label className="field"><span>{label}</span><input name={name} type={type} autoComplete={autoComplete} required /></label>;
}

function Metric({ label, value }: { label: string; value: string }) {
  return <section className="metric"><p>{label}</p><strong>{value}</strong></section>;
}

function AnalysisTable({ rows }: { rows: AnalysisSummary[] }) {
  if (!rows.length) return <p className="muted">No analysis results yet.</p>;
  return <div className="table-wrap"><table><thead><tr><th>File</th><th>Field</th><th>Level</th><th>Score</th><th>Date</th></tr></thead><tbody>{rows.map((row) => <tr key={row.id}><td><Link to={`/analyses/${row.id}`}>{row.fileName}</Link></td><td>{row.predictedField ?? 'NA'}</td><td>{row.candidateLevel ?? 'NA'}</td><td>{row.resumeScore}</td><td>{new Date(row.createdAt).toLocaleDateString()}</td></tr>)}</tbody></table></div>;
}

function UserTable({ rows, onAdjust }: { rows: User[]; onAdjust: (userId: number) => void }) {
  return <div className="table-wrap"><table><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Credits</th><th>Action</th></tr></thead><tbody>{rows.map((row) => <tr key={row.id}><td>{row.fullName}</td><td>{row.email}</td><td>{row.role}</td><td>{row.credits}</td><td><button className="button secondary" onClick={() => onAdjust(row.id)}>Adjust</button></td></tr>)}</tbody></table></div>;
}

function PurchaseTable({ rows }: { rows: Purchase[] }) {
  if (!rows.length) return <p className="muted">No purchases yet.</p>;
  return <div className="table-wrap"><table><thead><tr><th>ID</th><th>Credits</th><th>Amount</th><th>Status</th></tr></thead><tbody>{rows.map((row) => <tr key={row.id}><td>{row.id}</td><td>{row.credits}</td><td>{formatMoney(row.amountCents, row.currency)}</td><td>{row.status}</td></tr>)}</tbody></table></div>;
}

function TagList({ items }: { items: string[] }) {
  return <div className="tags">{items?.length ? items.map((item) => <span className="tag" key={item}>{item}</span>) : <p className="muted">No data detected.</p>}</div>;
}

function useAuthedEffect(effect: (token: string) => Promise<void>, deps: unknown[]) {
  const { token } = useAuth();
  useEffect(() => {
    if (!token) return;
    effect(token).catch(console.error);
  }, [token, ...deps]);
}
