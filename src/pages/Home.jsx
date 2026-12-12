import { Link } from 'react-router-dom';

const features = [
  { icon: '🔎', title: 'Find your clinic', text: 'Search clinics by name and see their timings in one place.' },
  { icon: '📱', title: 'Quick OTP login', text: 'No password to remember. Verify your mobile number and you are in.' },
  { icon: '🎟️', title: 'Book a token', text: 'Get your token number instantly, without standing in a line.' },
  { icon: '⏱️', title: 'Live wait time', text: 'See people ahead of you and your estimated waiting time.' },
  { icon: '🧑‍⚕️', title: 'Simple for doctors', text: 'Call the next patient and complete consultations in one click.' },
  { icon: '🔒', title: 'Secure by design', text: 'Role-based access with JWT keeps patients and owners separate.' },
];

const steps = [
  { title: 'Search', text: 'Pick a clinic near you.' },
  { title: 'Verify', text: 'Confirm your mobile with an OTP.' },
  { title: 'Book', text: 'Take a token with one tap.' },
  { title: 'Track', text: 'Watch your turn come closer, live.' },
];

export default function Home() {
  return (
    <>
      <section className="hero-wrap">
        <div>
          <span className="pill">✨ Smart clinic queue management</span>
          <h1 className="hero-title">
            Skip the <span className="grad-text">waiting room.</span>
          </h1>
          <p className="hero-sub">
            Book a queue token from home, track your turn live, and reach the clinic just in time.
          </p>
          <div className="row">
            <Link to="/clinics" className="btn lg">Find a Clinic →</Link>
            <Link to="/owner/register" className="btn ghost lg">Register Your Clinic</Link>
          </div>
          <div className="trust">
            <div><b>0 min</b><small>spent in crowded rooms</small></div>
            <div><b>Live</b><small>queue updates</small></div>
            <div><b>OTP</b><small>passwordless login</small></div>
          </div>
        </div>

        <div className="demo-card">
          <span className="tag">Live preview</span>
          <div className="demo-clinic">City Care Clinic</div>
          <div className="demo-token grad-text">#12</div>
          <span className="badge waiting">WAITING</span>
          <div className="demo-bar"><span /></div>
          <div className="demo-stats">
            <div><b>3</b><small>people ahead</small></div>
            <div><b>~15 min</b><small>estimated wait</small></div>
          </div>
        </div>
      </section>

      <h2 className="section-title">How it works</h2>
      <p className="section-sub">Four simple steps from your sofa to the doctor's door.</p>
      <div className="steps-row">
        {steps.map((s) => (
          <div className="card step-card" key={s.title}>
            <h3>{s.title}</h3>
            <p className="muted">{s.text}</p>
          </div>
        ))}
      </div>

      <h2 className="section-title">Everything you need</h2>
      <p className="section-sub">A simple flow for patients and a clean control room for clinic owners.</p>
      <div className="grid">
        {features.map((f) => (
          <div className="card" key={f.title}>
            <div className="feature-icon">{f.icon}</div>
            <h3>{f.title}</h3>
            <p className="muted">{f.text}</p>
          </div>
        ))}
      </div>

      <section className="cta-band">
        <h2>Run a clinic?</h2>
        <p>Register in a minute and manage your queue from any browser.</p>
        <Link to="/owner/register" className="btn lg">Register your clinic</Link>
      </section>
    </>
  );
}