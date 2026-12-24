import { Link, useParams } from 'react-router-dom';
import AssessmentResult from '../components/AssessmentResult.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import TopicPerformance from '../components/TopicPerformance.jsx';
import { useApi } from '../hooks/useApi.js';
import { getResult } from '../services/assessmentApi.js';

export default function AssessmentResultPage() {
  const { resultId } = useParams();
  const { data: result, error, reload } = useApi(() => getResult(resultId), [resultId]);

  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!result) return <StatusMessage>Loading result…</StatusMessage>;

  return (
    <>
      <h1>{result.assessmentTitle} result</h1>
      <AssessmentResult result={result} />

      <h2 className="section-title">Score by topic</h2>
      <p className="muted">
        Below 60% a topic is weak and needs revision. From 60% to 75%, practise more questions.
        Above 75%, move on to advanced exercises.
      </p>
      <TopicPerformance topicResults={result.topicResults} />

      <div className="page-actions">
        <Link className="button" to="/skill-gap">See skill gap</Link>
        <Link className="button button--quiet" to={`/assessments/${result.assessmentId}/take`}>Retake</Link>
        <Link className="button button--quiet" to="/">All assessments</Link>
      </div>
    </>
  );
}
