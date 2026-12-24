import { formatDate, formatPercent, plural } from '../utils/labels.js';

/** Total score of one attempt. */
export default function AssessmentResult({ result }) {
  const weakCount = result.topicResults.filter((topic) => topic.weakTopic).length;
  const incorrect = result.answeredQuestions - result.correctAnswers;
  const unanswered = result.totalQuestions - result.answeredQuestions;

  return (
    <section className="result" aria-label="Total score">
      <p className="result__marks">
        <span className="result__obtained">{result.marksObtained}</span>
        <span className="result__total">out of {plural(result.totalMarks, 'mark')}</span>
      </p>
      <div className="result__summary">
        <p className="result__headline">
          {formatPercent(result.scorePercentage)}
          {weakCount === 0 ? ', with no weak topics' : `, with ${plural(weakCount, 'weak topic')}`}
        </p>
        <ul className="result__breakdown">
          <li>{result.correctAnswers} correct</li>
          <li>{incorrect} incorrect</li>
          <li>{unanswered} not answered</li>
        </ul>
        <p className="muted">Submitted {formatDate(result.submittedAt)}</p>
      </div>
    </section>
  );
}
