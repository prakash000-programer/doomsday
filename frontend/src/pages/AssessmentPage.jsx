import { Link } from 'react-router-dom';
import AssessmentCard from '../components/AssessmentCard.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import { useAssociate } from '../context/AssociateContext.jsx';
import { useApi } from '../hooks/useApi.js';
import { getAssessments, getResultsOfAssociate } from '../services/assessmentApi.js';
import { formatDate, formatPercent, plural } from '../utils/labels.js';

export default function AssessmentPage() {
  const { associate } = useAssociate();
  const { data, error, loading, reload } = useApi(
    () => Promise.all([getAssessments(), getResultsOfAssociate(associate.id)]),
    [associate.id],
  );

  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!data) return <StatusMessage>Loading assessments…</StatusMessage>;

  const [assessments, results] = data;
  // Results arrive newest first, so find() returns the latest attempt.
  const lastResultOf = (assessmentId) => results.find((result) => result.assessmentId === assessmentId);

  return (
    <div aria-busy={loading}>
      <h1>Assessments</h1>
      <p className="lead">
        Choose an assessment to find out which topics are strong and which need revision.
        The clock starts when you open it.
      </p>

      {assessments.length === 0 ? (
        <StatusMessage>
          There are no assessments yet. <Link to="/question-bank">Create one in the question bank</Link>
        </StatusMessage>
      ) : (
        <div className="assessment-list">
          {assessments.map((assessment) => (
            <AssessmentCard
              key={assessment.assessmentId}
              assessment={assessment}
              lastResult={lastResultOf(assessment.assessmentId)}
            />
          ))}
        </div>
      )}

      <h2 className="section-title">Attempts by {associate.name}</h2>
      {results.length === 0 ? (
        <p className="muted">No attempts yet. Scores appear here after the first submission.</p>
      ) : (
        <div className="table-wrap">
          <table className="table">
            <thead>
              <tr>
                <th scope="col">Assessment</th>
                <th scope="col">Submitted</th>
                <th scope="col" className="numeric">Marks</th>
                <th scope="col" className="numeric">Score</th>
                <th scope="col">Weak topics</th>
              </tr>
            </thead>
            <tbody>
              {results.map((result) => {
                const weakCount = result.topicResults.filter((topic) => topic.weakTopic).length;
                return (
                  <tr key={result.assessmentResultId}>
                    <th scope="row">
                      <Link to={`/results/${result.assessmentResultId}`}>{result.assessmentTitle}</Link>
                    </th>
                    <td data-label="Submitted">{formatDate(result.submittedAt)}</td>
                    <td data-label="Marks" className="numeric">{result.marksObtained} of {result.totalMarks}</td>
                    <td data-label="Score" className="numeric">{formatPercent(result.scorePercentage)}</td>
                    <td data-label="Weak topics">{weakCount === 0 ? 'None' : plural(weakCount, 'topic')}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
