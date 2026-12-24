import { Navigate, Route, Routes } from 'react-router-dom';
import StatusMessage from './components/StatusMessage.jsx';
import { useAssociate } from './context/AssociateContext.jsx';
import { useRole } from './context/RoleContext.jsx';
import DashboardLayout from './layouts/DashboardLayout.jsx';
import AdminDashboardPage from './pages/AdminDashboardPage.jsx';
import AssessmentPage from './pages/AssessmentPage.jsx';
import AssessmentQuestionsPage from './pages/AssessmentQuestionsPage.jsx';
import AssessmentResultPage from './pages/AssessmentResultPage.jsx';
import InterviewQuestionBankPage from './pages/InterviewQuestionBankPage.jsx';
import MockInterviewPage from './pages/MockInterviewPage.jsx';
import PlaceholderDashboardPage from './pages/PlaceholderDashboardPage.jsx';
import QuestionBankPage from './pages/QuestionBankPage.jsx';
import SkillGapPage from './pages/SkillGapPage.jsx';
import TrainerDashboardPage from './pages/TrainerDashboardPage.jsx';
import { ROLE_HOME } from './services/mockRoleService.js';

export default function App() {
  const { role } = useRole();
  const { loading, error, reload } = useAssociate();

  return (
    <DashboardLayout>
      {role === 'ASSOCIATE' ? (
        <>
          {loading && <StatusMessage>Loading PrepDeploy…</StatusMessage>}
          {error && <StatusMessage error={error} onRetry={reload} />}
          {!loading && !error && (
            <Routes>
              <Route path="/" element={<AssessmentPage />} />
              <Route path="/assessments/:assessmentId/take" element={<AssessmentQuestionsPage />} />
              <Route path="/results/:resultId" element={<AssessmentResultPage />} />
              <Route path="/skill-gap" element={<SkillGapPage />} />
              <Route path="/question-bank" element={<QuestionBankPage />} />
              <Route path="/interviews" element={<MockInterviewPage />} />
              <Route path="/interview-question-bank" element={<InterviewQuestionBankPage />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          )}
        </>
      ) : role === 'ADMIN' ? (
        <Routes>
          <Route
            path="/admin"
            element={<AdminDashboardPage />}
          />
          <Route path="/admin/accounts" element={<PlaceholderDashboardPage title="Client accounts" description="Manage client account definitions and account requirements." />} />
          <Route path="/admin/associates" element={<PlaceholderDashboardPage title="Associates" description="Review associates and their account assignments." />} />
          <Route path="/admin/readiness" element={<PlaceholderDashboardPage title="Readiness monitoring" description="Monitor associate readiness and account-level progress." />} />
          <Route path="*" element={<Navigate to={ROLE_HOME.ADMIN} replace />} />
        </Routes>
      ) : (
        <Routes>
          <Route
            path="/trainer"
            element={<TrainerDashboardPage />}
          />
          <Route path="/trainer/associates" element={<PlaceholderDashboardPage title="Assigned associates" description="Review the associates assigned to this trainer." />} />
          <Route path="/trainer/interviews" element={<TrainerDashboardPage />} />
          <Route path="/trainer/evaluations" element={<TrainerDashboardPage />} />
          <Route path="/trainer/feedback" element={<PlaceholderDashboardPage title="Feedback history" description="Review and continue trainer feedback history." />} />
          <Route path="/trainer/question-bank" element={<InterviewQuestionBankPage />} />
          <Route path="*" element={<Navigate to={ROLE_HOME.TRAINER} replace />} />
        </Routes>
      )}
    </DashboardLayout>
  );
}
