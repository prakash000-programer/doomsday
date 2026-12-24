import { Link, Route, Routes } from 'react-router-dom';
import AppHeader from './components/AppHeader.jsx';
import StatusMessage from './components/StatusMessage.jsx';
import { useAssociate } from './context/AssociateContext.jsx';
import AssessmentPage from './pages/AssessmentPage.jsx';
import AssessmentQuestionsPage from './pages/AssessmentQuestionsPage.jsx';
import AssessmentResultPage from './pages/AssessmentResultPage.jsx';
import QuestionBankPage from './pages/QuestionBankPage.jsx';
import SkillGapPage from './pages/SkillGapPage.jsx';

export default function App() {
  const { loading, error, reload } = useAssociate();

  return (
    <>
      <a className="skip-link" href="#main">Skip to content</a>
      <AppHeader />
      <main id="main" className="page">
        {loading && <StatusMessage>Loading PrepDeploy…</StatusMessage>}
        {error && <StatusMessage error={error} onRetry={reload} />}
        {!loading && !error && (
          <Routes>
            <Route path="/" element={<AssessmentPage />} />
            <Route path="/assessments/:assessmentId/take" element={<AssessmentQuestionsPage />} />
            <Route path="/results/:resultId" element={<AssessmentResultPage />} />
            <Route path="/skill-gap" element={<SkillGapPage />} />
            <Route path="/question-bank" element={<QuestionBankPage />} />
            <Route
              path="*"
              element={(
                <StatusMessage>
                  This page does not exist. <Link to="/">Go to assessments</Link>
                </StatusMessage>
              )}
            />
          </Routes>
        )}
      </main>
    </>
  );
}
