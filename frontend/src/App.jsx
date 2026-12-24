import React, { useState } from 'react';
import InterviewQuestionBankPage from './pages/InterviewQuestionBankPage';
import MockInterviewPage from './pages/MockInterviewPage';
import TrainerDashboardPage from './pages/TrainerDashboardPage';

export default function App() {
  const [view, setView] = useState('associate');

  return (
    <>
      <div className="td-view-switch" role="navigation" aria-label="Module view switcher">
        <button
          type="button"
          className={`mi-btn ${view === 'associate' ? 'mi-btn--primary' : 'mi-btn--ghost'}`}
          onClick={() => setView('associate')}
        >
          Associate Interview
        </button>
        <button
          type="button"
          className={`mi-btn ${view === 'trainer' ? 'mi-btn--primary' : 'mi-btn--ghost'}`}
          onClick={() => setView('trainer')}
        >
          Trainer Dashboard
        </button>
        <button
          type="button"
          className={`mi-btn ${view === 'questions' ? 'mi-btn--primary' : 'mi-btn--ghost'}`}
          onClick={() => setView('questions')}
        >
          Question Bank
        </button>
      </div>
      {view === 'associate' && <MockInterviewPage />}
      {view === 'trainer' && <TrainerDashboardPage />}
      {view === 'questions' && <InterviewQuestionBankPage />}
    </>
  );
}
