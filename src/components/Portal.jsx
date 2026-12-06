import { useState } from "react";
import { api } from "../services/api.js";

function Portal() {
  const [role, setRole] = useState("");
  const [session, setSession] = useState(null);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [otpRequested, setOtpRequested] = useState(false);
  const [students, setStudents] = useState([]);
  const [profile, setProfile] = useState(null);

  async function run(action) {
    setError("");
    setNotice("");
    setBusy(true);
    try {
      await action();
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setBusy(false);
    }
  }

  function signOut() {
    setSession(null);
    setProfile(null);
    setStudents([]);
    setRole("");
    setOtpRequested(false);
  }

  async function authenticate(tokenResponse) {
    setSession(tokenResponse);
    if (tokenResponse.role === "ADMIN") {
      setStudents(await api.listStudents(tokenResponse.token));
    } else {
      setProfile(await api.myProgress(tokenResponse.token));
    }
  }

  async function requestCode(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const result = await api.requestStudentCode({ email: form.get("email") });
    setOtpRequested(true);
    setNotice(result.message);
  }

  async function verifyCode(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const result = await api.verifyStudentCode({
      email: form.get("email"),
      code: form.get("code"),
    });
    await authenticate(result);
  }

  async function adminLogin(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await authenticate(await api.adminLogin({
      email: form.get("email"),
      password: form.get("password"),
    }));
  }

  async function registerStudent(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await api.registerStudent(session.token, {
      name: form.get("name"),
      email: form.get("email"),
      studentNumber: form.get("studentNumber"),
      program: form.get("program"),
      studyYear: Number(form.get("studyYear")),
    });
    event.currentTarget.reset();
    setStudents(await api.listStudents(session.token));
    setNotice("Student registered. They can now request an email sign-in code.");
  }

  async function updateProgress(event, student) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    await api.updateProgress(session.token, student.id, {
      averageMarks: Number(form.get("averageMarks")),
      attendancePercent: Number(form.get("attendancePercent")),
    });
    setStudents(await api.listStudents(session.token));
    setNotice(`Progress updated for ${student.name}.`);
  }

  if (session?.role === "ADMIN") {
    return (
      <div className="portal-panel">
        <PortalHeading title="Administrator portal" onSignOut={signOut} />
        <form className="portal-form portal-form--wide" onSubmit={(event) => run(() => registerStudent(event))}>
          <h3>Register a student</h3>
          <div className="portal-form-grid">
            <label>Student name<input name="name" autoComplete="name" required maxLength="120" /></label>
            <label>Student email<input name="email" type="email" autoComplete="email" required maxLength="254" /></label>
            <label>Student ID<input name="studentNumber" required maxLength="40" /></label>
            <label>Program<input name="program" required maxLength="120" /></label>
            <label>Study year<input name="studyYear" type="number" min="1" max="10" required /></label>
          </div>
          <button className="button button--primary" disabled={busy}>{busy ? "Registering…" : "Register student"}</button>
        </form>

        <div className="student-list">
          <h3>Students and progress</h3>
          {students.length === 0 ? <p>No students registered yet.</p> : students.map((student) => (
            <article className="student-row" key={student.id}>
              <div className="student-row__identity">
                <strong>{student.name}</strong>
                <span>{student.email} · {student.studentNumber} · {student.program}</span>
                <span className={`risk-badge risk-badge--${student.riskLevel.toLowerCase()}`}>{student.riskLevel.replace("_", " ")}</span>
              </div>
              <form className="progress-form" onSubmit={(event) => run(() => updateProgress(event, student))}>
                <label>Average marks
                  <input name="averageMarks" type="number" min="0" max="100" step="0.01" defaultValue={student.averageMarks} required />
                </label>
                <label>Attendance %
                  <input name="attendancePercent" type="number" min="0" max="100" step="0.01" defaultValue={student.attendancePercent} required />
                </label>
                <button className="button button--small" disabled={busy}>Save</button>
              </form>
            </article>
          ))}
        </div>
      </div>
    );
  }

  if (session?.role === "STUDENT" && profile) {
    return (
      <StudentDashboard
        token={session.token}
        profile={profile}
        onSignOut={signOut}
        run={run}
        busy={busy}
        error={error}
        notice={notice}
        setNotice={setNotice}
      />
    );
  }

  return (
    <div className="portal-panel">
      {role ? (
        <>
          <button className="portal-back" type="button" onClick={() => { setRole(""); setOtpRequested(false); setError(""); setNotice(""); }}>
            ← Choose portal
          </button>
          <h3>{role === "admin" ? "Administrator sign in" : "Student sign in"}</h3>
          {role === "admin" ? (
            <form className="portal-form" onSubmit={(event) => run(() => adminLogin(event))}>
              <label>Admin email<input name="email" type="email" autoComplete="username" required /></label>
              <label>Password<input name="password" type="password" autoComplete="current-password" required /></label>
              <button className="button button--primary" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
            </form>
          ) : !otpRequested ? (
            <form className="portal-form" onSubmit={(event) => run(() => requestCode(event))}>
              <label>School email<input name="email" type="email" autoComplete="email" required /></label>
              <p className="portal-help">Use the email your administrator registered.</p>
              <button className="button button--primary" disabled={busy}>{busy ? "Sending…" : "Email me a sign-in code"}</button>
            </form>
          ) : (
            <form className="portal-form" onSubmit={(event) => run(() => verifyCode(event))}>
              <label>School email<input name="email" type="email" autoComplete="email" required /></label>
              <label>6-digit code<input name="code" inputMode="numeric" pattern="[0-9]{6}" maxLength="6" autoComplete="one-time-code" required /></label>
              <p className="portal-help">The code expires in 10 minutes.</p>
              <button className="button button--primary" disabled={busy}>{busy ? "Verifying…" : "Verify and continue"}</button>
            </form>
          )}
        </>
      ) : (
        <>
          <p className="eyebrow"><span /> Secure access</p>
          <h3>Choose your portal</h3>
          <p className="portal-help">Students sign in with a one-time email code. Administrators use their secure account.</p>
          <div className="portal-choice-grid">
            <button type="button" onClick={() => setRole("student")}>
              <strong>Student</strong><span>View your own progress and ask study questions</span>
            </button>
            <button type="button" onClick={() => setRole("admin")}>
              <strong>Administrator</strong><span>Register students and update their progress</span>
            </button>
          </div>
        </>
      )}
      {error && <p className="portal-alert portal-alert--error" role="alert">{error}</p>}
      {notice && <p className="portal-alert" role="status">{notice}</p>}
    </div>
  );
}

function StudentDashboard({ token, profile, onSignOut, run, busy, error, notice, setNotice }) {
  const [answer, setAnswer] = useState("");

  async function ask(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const result = await api.askQuestion(token, form.get("question"));
    setAnswer(result.answer);
    event.currentTarget.reset();
  }

  return (
    <div className="portal-panel">
      <PortalHeading title={`Welcome, ${profile.name}`} onSignOut={onSignOut} />
      <div className="student-profile">
        <div className="student-profile__details">
          <span>{profile.studentNumber}</span>
          <strong>{profile.program}</strong>
          <span>Year {profile.studyYear} · {profile.email}</span>
        </div>
        <div className="progress-metrics">
          <Metric label="Average marks" value={`${profile.averageMarks}%`} />
          <Metric label="Attendance" value={`${profile.attendancePercent}%`} />
          <Metric label="Progress status" value={profile.riskLevel.replace("_", " ")} />
        </div>
      </div>
      <div className={`risk-summary risk-summary--${profile.riskLevel.toLowerCase()}`}>
        <strong>{profile.riskLevel === "ON_TRACK" ? "You’re on track" : "A check-in may help"}</strong>
        <span>{profile.riskMessage}</span>
      </div>
      <section className="ai-section">
        <p className="eyebrow"><span /> Study support</p>
        <h3>What would you like help understanding?</h3>
        <form className="ai-form" onSubmit={(event) => run(() => ask(event))}>
          <label className="visually-hidden" htmlFor="student-question">Your study question</label>
          <textarea id="student-question" name="question" maxLength="2000" rows="4" placeholder="Ask a study question…" required />
          <p className="portal-help">For privacy, don’t include personal or sensitive information in your question.</p>
          <button className="button button--primary" disabled={busy}>{busy ? "Thinking…" : "Get an explanation"}</button>
        </form>
        {answer && <div className="ai-answer"><strong>EduShild says</strong><p>{answer}</p></div>}
      </section>
      {error && <p className="portal-alert portal-alert--error" role="alert">{error}</p>}
      {notice && <p className="portal-alert" role="status">{notice}</p>}
    </div>
  );
}

function Metric({ label, value }) {
  return <div className="progress-metric"><span>{label}</span><strong>{value}</strong></div>;
}

function PortalHeading({ title, onSignOut }) {
  return (
    <div className="portal-heading">
      <div><p className="eyebrow"><span /> EduShild portal</p><h3>{title}</h3></div>
      <button className="button button--quiet" type="button" onClick={onSignOut}>Sign out</button>
    </div>
  );
}

export default Portal;
