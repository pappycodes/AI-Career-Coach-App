import { useState, useEffect } from 'react';
import axios from 'axios';

interface Job {
  job_id: string;
  employer_name: string;
  employer_logo?: string;
  job_title: string;
  job_city: string;
  job_country: string;
  job_apply_link: string;
  job_description?: string;
}

export default function Dashboard() {
  const [keyword, setKeyword] = useState('');
  const [jobs, setJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState(false);

  const fetchJobs = async (searchTerm: string) => {
    setLoading(true);
    try {
      const response = await axios.get(`https://ai-career-coach-app-kbcq.onrender.com/jobs?keyword=${searchTerm}`);
      setJobs(response.data);
    } catch (error) {
      console.error('Error fetching jobs:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchJobs('Software Developer');
  }, []);

  const externalSites = [
    { name: 'BrighterMonday', url: 'https://www.brightermonday.co.ke', desc: 'Corporate roles across Kenya' },
    { name: 'Fuzu', url: 'https://www.fuzu.com/kenya', desc: 'Career coaching and learning' },
    { name: 'LinkedIn', url: 'https://www.linkedin.com/jobs', desc: 'Build your network' },
    { name: 'MyJobMag', url: 'https://www.myjobmag.co.ke', desc: 'Fresh local listings' },
  ];

  return (
    <div className="subpage">
      <header className="page-intro">
        <p className="eyebrow"><span className="eyebrow-line" /> Work, worth finding</p>
        <h1>Find a role that<br />moves you forward.</h1>
        <p>Search current openings and take a look at opportunities from across the web.</p>
      </header>

      <form className="job-search" onSubmit={(event) => { event.preventDefault(); fetchJobs(keyword); }}>
        <input
          type="search"
          placeholder="Try “nurse”, “designer”, or “software developer”"
          value={keyword}
          onChange={(event) => setKeyword(event.target.value)}
          aria-label="Search jobs by keyword"
        />
        <button type="submit" disabled={loading}>{loading ? 'Searching…' : 'Search roles'} <span aria-hidden="true">→</span></button>
      </form>

      {loading && <p className="typing-note" role="status">Looking for opportunities…</p>}
      <div className="job-grid">
        {jobs.map((job) => (
          <article key={job.job_id} className="job-card">
            <div className="job-company">
              <div className="company-logo">
                {job.employer_logo ? (
                  <img src={job.employer_logo} alt="" onError={(event) => { event.currentTarget.style.display = 'none'; }} />
                ) : job.employer_name.charAt(0)}
              </div>
              <div>
                <h2 className="company-name">{job.employer_name}</h2>
                <p className="job-location">{job.job_city}, {job.job_country}</p>
              </div>
            </div>
            <h3 className="job-title">{job.job_title}</h3>
            <p className="job-description">{job.job_description ? `${job.job_description.substring(0, 150)}...` : 'No description available.'}</p>
            <a className="apply-link" href={job.job_apply_link} target="_blank" rel="noopener noreferrer">
              View opportunity <span aria-hidden="true">↗</span>
            </a>
          </article>
        ))}
      </div>
      {!loading && jobs.length === 0 && <div className="empty-state">No roles found just yet. Try another search.</div>}

      <section className="resource-section">
        <p className="eyebrow">Keep looking</p>
        <h2>Good places to explore next.</h2>
        <div className="resource-grid">
          {externalSites.map((site) => (
            <a key={site.name} href={site.url} target="_blank" rel="noopener noreferrer" className="resource-card">
              <strong>{site.name}</strong>
              <span>{site.desc} <span aria-hidden="true">↗</span></span>
            </a>
          ))}
        </div>
      </section>
    </div>
  );
}