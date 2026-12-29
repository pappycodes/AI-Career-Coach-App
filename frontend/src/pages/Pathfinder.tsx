import { useState, useEffect } from 'react';

export default function Pathfinder() {
  // --- STATE ---
  const [messages, setMessages] = useState<{sender: 'user' | 'bot', text: string}[]>([
    { sender: 'bot', text: 'Hello! I am your AI Career Coach. Tell me what you love doing, and I will recommend a course in Kenya!' }
  ]);
  const [input, setInput] = useState('');
  const [isTyping, setIsTyping] = useState(false);

  // Database State
  const [counties, setCounties] = useState<string[]>([]);
  const [selectedCounty, setSelectedCounty] = useState('');
  const [types, setTypes] = useState<string[]>([]);
  const [selectedType, setSelectedType] = useState('');
  const [institutions, setInstitutions] = useState<string[]>([]);
  const [selectedInstitution, setSelectedInstitution] = useState('');
  const [courses, setCourses] = useState<Record<string, string[]> | null>(null);

  // --- LOGIC ---
  const sendMessage = async () => {
    if (!input.trim()) return;
    const userMsg = input;
    setMessages(prev => [...prev, { sender: 'user', text: userMsg }]);
    setInput('');
    setIsTyping(true);

    try {
      const response = await fetch('https://ai-career-coach-app-kbcq.onrender.com/pathfinder', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ interest: userMsg })
      });
      const data = await response.json();
      setMessages(prev => [...prev, { sender: 'bot', text: data.recommended_course }]);
    } catch {
      setMessages(prev => [...prev, { sender: 'bot', text: "Connection error. Try again." }]);
    } finally {
      setIsTyping(false);
    }
  };

  useEffect(() => {
    fetch('https://ai-career-coach-app-kbcq.onrender.com/locations/counties').then(res => res.json()).then(setCounties);
  }, []);

  const handleCountyChange = (val: string) => {
    setSelectedCounty(val); setSelectedType(''); setInstitutions([]); setCourses(null);
    fetch(`https://ai-career-coach-app-kbcq.onrender.com/locations/types?county=${val}`).then(res => res.json()).then(setTypes);
  };
  const handleTypeChange = (val: string) => {
    setSelectedType(val); setSelectedInstitution(''); setCourses(null);
    fetch(`https://ai-career-coach-app-kbcq.onrender.com/locations/institutions?county=${selectedCounty}&type=${val}`).then(res => res.json()).then(setInstitutions);
  };
  const handleInstitutionChange = (val: string) => {
    setSelectedInstitution(val);
    fetch(`https://ai-career-coach-app-kbcq.onrender.com/locations/courses?county=${selectedCounty}&type=${selectedType}&institution=${val}`).then(res => res.json()).then(setCourses);
  };

  return (
    <div className="subpage">
      <header className="page-intro">
        <p className="eyebrow"><span className="eyebrow-line" /> Learning, close to home</p>
        <h1>Find a course that<br />opens a new door.</h1>
        <p>Talk through what interests you, or explore courses and institutions across Kenya.</p>
      </header>

      <div className="education-layout">
        <section className="panel" aria-labelledby="coach-title">
          <div className="panel-heading">
            <div><p className="panel-kicker">A THOUGHTFUL PLACE TO START</p><h2 id="coach-title">Talk it through</h2></div>
            <span className="panel-index">01 / 02</span>
          </div>
          <div className="chat-messages" aria-live="polite">
            {messages.map((msg, index) => (
              <div key={index} className={`chat-bubble ${msg.sender}`}>{msg.text}</div>
            ))}
            {isTyping && <div className="typing-note" role="status">Thinking through some options…</div>}
          </div>
          <form className="chat-input-row" onSubmit={(event) => { event.preventDefault(); sendMessage(); }}>
            <input
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder="What are you interested in?"
              aria-label="Tell us what you are interested in"
            />
            <button type="submit" aria-label="Send message">→</button>
          </form>
        </section>

        <section className="panel" aria-labelledby="finder-title">
          <div className="panel-heading">
            <div><p className="panel-kicker">EXPLORE THE DIRECTORY</p><h2 id="finder-title">Browse institutions</h2></div>
            <span className="panel-index">02 / 02</span>
          </div>
          <div className="finder-form">
            <div className="field-group">
              <label htmlFor="county">County</label>
              <select id="county" value={selectedCounty} onChange={(e) => handleCountyChange(e.target.value)}>
                <option value="">Choose a county</option>
                {counties.map(c => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
            {selectedCounty && (
              <div className="field-group">
                <label htmlFor="institution-type">Institution type</label>
                <select id="institution-type" value={selectedType} onChange={(e) => handleTypeChange(e.target.value)}>
                  <option value="">Choose a type</option>
                  {types.map(t => <option key={t} value={t}>{t}</option>)}
                </select>
              </div>
            )}
            {selectedType && (
              <div className="field-group">
                <label htmlFor="institution">Institution</label>
                <select id="institution" value={selectedInstitution} onChange={(e) => handleInstitutionChange(e.target.value)}>
                  <option value="">Choose an institution</option>
                  {institutions.map(i => <option key={i} value={i}>{i}</option>)}
                </select>
              </div>
            )}
          </div>
          {courses && (
            <div className="course-results">
              {Object.keys(courses).map(level => (
                <div key={level}>
                  <h3>{level}s</h3>
                  <ul>{courses[level].map((course: string) => <li key={course}>{course}</li>)}</ul>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}