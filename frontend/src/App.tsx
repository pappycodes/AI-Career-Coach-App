import { useState } from 'react';
import Dashboard from './pages/Dashboard';
import Pathfinder from './pages/Pathfinder';

type Page = 'home' | 'dashboard' | 'pathfinder';

export default function App() {
  const [currentPage, setCurrentPage] = useState<Page>('home');

  const navigateTo = (page: Page) => {
    window.scrollTo(0, 0);
    setCurrentPage(page);
  };

  return (
    <div className="app-shell">
      <header className="site-header">
        <button className="wordmark" onClick={() => navigateTo('home')} aria-label="Forma home">
          <span className="wordmark-mark">f.</span>
          <span>forma<span className="wordmark-period">.</span></span>
        </button>
        <nav className="site-nav" aria-label="Main navigation">
          <button className={currentPage === 'home' ? 'nav-link is-active' : 'nav-link'} onClick={() => navigateTo('home')}>Overview</button>
          <button className={currentPage === 'dashboard' ? 'nav-link is-active' : 'nav-link'} onClick={() => navigateTo('dashboard')}>Find work</button>
          <button className={currentPage === 'pathfinder' ? 'nav-link is-active' : 'nav-link'} onClick={() => navigateTo('pathfinder')}>Study in Kenya</button>
        </nav>
        <span className="header-note"><span className="status-dot" /> Made for your next step</span>
      </header>

      <main>
        {currentPage === 'home' && (
          <div className="home-page page-width">
            <section className="hero">
              <div className="hero-copy">
                <p className="eyebrow"><span className="eyebrow-line" /> A career guide for Kenya</p>
                <h1>Make your next move <em>mean something.</em></h1>
                <p className="hero-intro">Find work that fits, or discover a course that takes you somewhere new. A little more clarity for whatever comes next.</p>
                <div className="hero-actions">
                  <button className="button button-primary" onClick={() => navigateTo('dashboard')}>Explore opportunities <span aria-hidden="true">↗</span></button>
                  <button className="button button-text" onClick={() => navigateTo('pathfinder')}>Find a course <span aria-hidden="true">→</span></button>
                </div>
                <p className="hero-footnote">Thoughtful guidance. Local opportunities. Your call.</p>
              </div>
              <div className="hero-art" aria-label="Illustration of a path leading toward new opportunities" role="img">
                <div className="art-topline"><span>YOUR WAY FORWARD</span><span>01 — 03</span></div>
                <div className="art-orbit orbit-outer" />
                <div className="art-orbit orbit-inner" />
                <div className="art-sun" />
                <div className="art-path" />
                <div className="art-marker"><span>START<br />WHERE YOU ARE</span><i /></div>
                <div className="art-caption"><span className="caption-number">01</span><span>Good work begins with<br />a direction, not a perfect plan.</span></div>
                <span className="art-coordinate">NAIROBI · 1°17′S</span>
              </div>
            </section>

            <section className="feature-section" aria-labelledby="features-heading">
              <div className="section-heading">
                <div><p className="eyebrow">A useful place to begin</p><h2 id="features-heading">Choose your next step.</h2></div>
                <p>Two paths, one place to make a plan that feels like yours.</p>
              </div>
              <div className="feature-grid">
                <button className="feature-card" onClick={() => navigateTo('dashboard')}>
                  <span className="feature-number">01 / WORK</span>
                  <span className="feature-icon icon-briefcase" aria-hidden="true">↗</span>
                  <span className="feature-title">Find your kind of work</span>
                  <span className="feature-description">Browse roles and take a closer look at what’s out there.</span>
                  <span className="feature-link">Explore jobs <span aria-hidden="true">→</span></span>
                </button>
                <button className="feature-card" onClick={() => navigateTo('pathfinder')}>
                  <span className="feature-number">02 / LEARNING</span>
                  <span className="feature-icon icon-book" aria-hidden="true">↗</span>
                  <span className="feature-title">Find a course worth taking</span>
                  <span className="feature-description">Explore Kenyan institutions and get ideas shaped around you.</span>
                  <span className="feature-link">Explore courses <span aria-hidden="true">→</span></span>
                </button>
                <div className="feature-note">
                  <span className="note-mark">“</span>
                  <p>You don’t need to have it all figured out. You just need a place to start.</p>
                  <span className="note-byline">A NOTE TO YOUR FUTURE SELF</span>
                </div>
              </div>
            </section>

            <section className="numbers-strip" aria-label="Education database coverage">
              <div className="numbers-intro"><span className="eyebrow">Rooted here</span><p>Useful information, with Kenya in mind.</p></div>
              <div className="number-item"><strong>47</strong><span>counties</span></div>
              <div className="number-item"><strong>1,000<span>+</span></strong><span>courses to explore</span></div>
              <div className="number-item"><strong>01</strong><span>next step: yours</span></div>
            </section>
          </div>
        )}
        {currentPage === 'pathfinder' && <Pathfinder />}
        {currentPage === 'dashboard' && <Dashboard />}
      </main>

      <footer className="site-footer">
        <button className="footer-wordmark" onClick={() => navigateTo('home')}>forma<span>.</span></button>
        <span>Career and learning, with Kenya in mind.</span>
        <span>© 2026 Forma</span>
      </footer>
    </div>
  );
}