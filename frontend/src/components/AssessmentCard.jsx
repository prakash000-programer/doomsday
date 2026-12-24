import { Link } from 'react-router-dom';
import { formatPercent, plural } from '../utils/labels.js';

/** One available assessment. `lastResult` is the newest attempt of the current associate. */
export default function AssessmentCard({ assessment, lastResult }) {
  const ready = assessment.questionCount > 0;

  return (
    <article className="assessment-card">
      <div className="assessment-card__body">
        <h2>{assessment.title}</h2>
        {assessment.description && <p>{assessment.description}</p>}
        {ready && <p className="assessment-card__topics">Topics: {assessment.topics.join(', ')}</p>}
      </div>
      <dl className="assessment-card__facts">
        <div><dt>Questions</dt><dd>{assessment.questionCount}</dd></div>
        <div><dt>Marks</dt><dd>{assessment.totalMarks}</dd></div>
        <div><dt>Minutes</dt><dd>{assessment.durationMinutes}</dd></div>
      </dl>
      <div className="assessment-card__action">
        {ready ? (
          <Link
            className="button"
            to={`/assessments/${assessment.assessmentId}/take`}
            aria-label={`${lastResult ? 'Retake' : 'Start'} ${assessment.title}, ${plural(assessment.durationMinutes, 'minute')}`}
          >
            {lastResult ? 'Retake' : 'Start'}
          </Link>
        ) : (
          <Link className="button button--quiet" to={`/question-bank?assessmentId=${assessment.assessmentId}`}>
            Add questions
          </Link>
        )}
        {lastResult && (
          <Link to={`/results/${lastResult.assessmentResultId}`}>
            Last score {formatPercent(lastResult.scorePercentage)}
          </Link>
        )}
      </div>
    </article>
  );
}
