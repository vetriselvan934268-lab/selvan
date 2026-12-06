import { useState } from "react";

const features = [
  {
    number: "01",
    title: "A clearer view of progress",
    description:
      "Keep academics, attendance, and important updates together in one calm, easy-to-follow space.",
    icon: "↗",
  },
  {
    number: "02",
    title: "Support that arrives sooner",
    description:
      "Spot changes in learning patterns early and help students find the right next step.",
    icon: "✳",
  },
  {
    number: "03",
    title: "Learning, on every screen",
    description:
      "Give students and educators a simple way to stay in sync, whether they are on campus or at home.",
    icon: "⌘",
  },
];

function Brand() {
  return (
    <a className="brand" href="#home" aria-label="EduShild home">
      <span className="brand__mark" aria-hidden="true">
        <svg viewBox="0 0 36 36" fill="none">
          <path
            d="M18 3.5 31 8v9.2c0 8-5.3 13-13 15.3C10.3 30.2 5 25.2 5 17.2V8l13-4.5Z"
            fill="currentColor"
            opacity=".15"
          />
          <path
            d="M18 4.5 30 8.7v8.4c0 7.3-4.8 11.9-12 14.1C10.8 29 6 24.4 6 17.1V8.7l12-4.2Z"
            stroke="currentColor"
            strokeWidth="2"
          />
          <path
            d="m11.5 17.7 4.1 4.1 9-9"
            stroke="currentColor"
            strokeWidth="2.4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </svg>
      </span>
      <span className="brand__name">EduShild<span>.</span></span>
    </a>
  );
}

function ArrowIcon() {
  return (
    <svg viewBox="0 0 20 20" fill="none" aria-hidden="true">
      <path d="M4.2 10h11.6m-5-5 5 5-5 5" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function App() {
  const [menuOpen, setMenuOpen] = useState(false);

  const closeMenu = () => setMenuOpen(false);

  return (
    <main id="home">
      <header className="site-header">
        <div className="header-inner">
          <Brand />
          <button
            className="menu-toggle"
            type="button"
            aria-label={menuOpen ? "Close navigation" : "Open navigation"}
            aria-expanded={menuOpen}
            onClick={() => setMenuOpen((open) => !open)}
          >
            <span />
            <span />
          </button>
          <nav className={`main-nav${menuOpen ? " main-nav--open" : ""}`} aria-label="Main navigation">
            <a href="#why-edushild" onClick={closeMenu}>Why EduShild</a>
            <a href="#how-it-helps" onClick={closeMenu}>How it helps</a>
            <a href="#community" onClick={closeMenu}>Our community</a>
            <a className="nav-cta" href="#portals" onClick={closeMenu}>
              Explore portals <ArrowIcon />
            </a>
          </nav>
        </div>
      </header>

      <section className="hero" aria-labelledby="hero-title">
        <div className="hero__image" aria-hidden="true" />
        <div className="hero__veil" aria-hidden="true" />
        <div className="hero__content page-width">
          <div className="hero__copy">
            <p className="eyebrow eyebrow--light"><span /> A brighter way to learn</p>
            <h1 id="hero-title">Every student deserves a <em>strong start.</em></h1>
            <p className="hero__description">
              A more connected campus experience—bringing learning, progress, and the people who care together.
            </p>
            <div className="hero__actions">
              <a className="button button--primary" href="#portals">
                Discover EduShild <ArrowIcon />
              </a>
              <a className="text-link text-link--light" href="#why-edushild">
                Get to know us <span aria-hidden="true">↓</span>
              </a>
            </div>
            <div className="hero__trust">
              <div className="avatar-stack" aria-hidden="true">
                <span>ST</span><span>ED</span><span>AD</span>
              </div>
              <p>Made for students.<br /><strong>Built for the people behind them.</strong></p>
            </div>
          </div>
          <aside className="hero-note" aria-label="EduShild guiding principle">
            <span className="hero-note__icon" aria-hidden="true">✳</span>
            <div>
              <span className="hero-note__label">The EduShild promise</span>
              <p>Progress feels possible when everyone is in your corner.</p>
            </div>
          </aside>
          <span className="hero__index" aria-hidden="true">01 / 03</span>
        </div>
        <a className="scroll-cue" href="#why-edushild"><span /> Scroll to explore</a>
      </section>

      <section className="intro-section section-pad" id="why-edushild">
        <div className="page-width intro-grid">
          <div>
            <p className="eyebrow"><span /> Education, with a little more care</p>
            <h2 className="section-title">A campus is more than a place. It’s <em>people in progress.</em></h2>
          </div>
          <div className="intro-copy">
            <p>
              EduShild is designed to make the everyday parts of learning feel more connected. Students can focus on what’s next, while educators get a clearer picture of how to help.
            </p>
            <a className="text-link" href="#how-it-helps">See what that looks like <ArrowIcon /></a>
          </div>
        </div>
      </section>

      <section className="feature-section section-pad" id="how-it-helps">
        <div className="page-width">
          <div className="section-heading">
            <div>
              <p className="eyebrow"><span /> Small steps. Meaningful change.</p>
              <h2 className="section-title">The right support changes <em>everything.</em></h2>
            </div>
            <p className="section-heading__aside">A thoughtful toolkit for making campus life simpler, more visible, and more human.</p>
          </div>
          <div className="feature-grid">
            {features.map((feature) => (
              <article className="feature-card" key={feature.number}>
                <div className="feature-card__top">
                  <span className="feature-card__number">{feature.number}</span>
                  <span className="feature-card__icon" aria-hidden="true">{feature.icon}</span>
                </div>
                <h3>{feature.title}</h3>
                <p>{feature.description}</p>
                <span className="feature-card__line" />
              </article>
            ))}
          </div>
        </div>
      </section>

      <section className="community-section section-pad" id="community">
        <div className="page-width community-grid">
          <div className="community-copy">
            <p className="eyebrow eyebrow--light"><span /> Better, together</p>
            <h2 className="section-title section-title--light">One campus.<br /><em>Many possibilities.</em></h2>
            <p>When students, educators, and administrators share the same picture, good things move forward.</p>
          </div>
          <div className="community-stats">
            <div className="stat">
              <span className="stat__value">01</span>
              <span className="stat__label">connected student experience</span>
            </div>
            <div className="stat">
              <span className="stat__value">360°</span>
              <span className="stat__label">view of learning and wellbeing</span>
            </div>
            <div className="stat">
              <span className="stat__value">∞</span>
              <span className="stat__label">room to grow together</span>
            </div>
          </div>
        </div>
      </section>

      <section className="portal-section section-pad" id="portals">
        <div className="page-width portal-inner">
          <div>
            <p className="eyebrow"><span /> Your next step</p>
            <h2 className="section-title">There’s a place for <em>you here.</em></h2>
            <p className="portal-intro">Choose the experience that fits your role on campus.</p>
          </div>
          <div className="portal-links">
            <article className="portal-link">
              <span className="portal-link__icon" aria-hidden="true">↗</span>
              <span><strong>Student portal</strong><small>Learning, progress, and support</small></span>
              <span className="portal-link__status">Coming soon</span>
            </article>
            <article className="portal-link">
              <span className="portal-link__icon portal-link__icon--gold" aria-hidden="true">✳</span>
              <span><strong>Educator &amp; admin</strong><small>Tools to help every student thrive</small></span>
              <span className="portal-link__status">Coming soon</span>
            </article>
          </div>
        </div>
        <p className="page-width portal-note">Portal access is coming soon.</p>
      </section>

      <footer className="site-footer">
        <div className="page-width footer-inner">
          <Brand />
          <p>Learning, supported.</p>
          <span>© {new Date().getFullYear()} EduShild</span>
        </div>
      </footer>
    </main>
  );
}

export default App;
