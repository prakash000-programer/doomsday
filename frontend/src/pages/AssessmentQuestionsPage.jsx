import { useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import AnswerSheet from '../components/AnswerSheet.jsx';
import AssessmentTimer from '../components/AssessmentTimer.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import QuestionCard from '../components/QuestionCard.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import { useAssociate } from '../context/AssociateContext.jsx';
import { useApi } from '../hooks/useApi.js';
import { getAssessment, getAssessmentQuestions, submitAssessment } from '../services/assessmentApi.js';
import { clearAttempt, loadAttempt, saveAttempt } from '../utils/attemptStorage.js';
import { plural } from '../utils/labels.js';

export default function AssessmentQuestionsPage() {
  const { assessmentId } = useParams();
  const { data, error, reload } = useApi(
    () => Promise.all([getAssessment(assessmentId), getAssessmentQuestions(assessmentId)]),
    [assessmentId],
  );

  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!data) return <StatusMessage>Loading questions…</StatusMessage>;

  const [assessment, questions] = data;
  if (questions.length === 0) {
    return (
      <StatusMessage>
        {assessment.title} has no questions yet. <Link to="/">Back to assessments</Link>
      </StatusMessage>
    );
  }
  return <Attempt key={assessment.assessmentId} assessment={assessment} questions={questions} />;
}

/** One running attempt. Mounted only after the questions are loaded, so the clock starts fairly. */
function Attempt({ assessment, questions }) {
  const { associate } = useAssociate();
  const navigate = useNavigate();
  const [attempt, setAttempt] = useState(
    () => loadAttempt(associate.id, assessment.assessmentId, assessment.durationMinutes),
  );
  const [currentIndex, setCurrentIndex] = useState(0);
  const [confirming, setConfirming] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState(null);
  // A ref changes at once (state waits for a render), so a double click cannot submit twice.
  const submitStarted = useRef(false);

  const question = questions[currentIndex];
  const unansweredCount = questions.filter((item) => !attempt.answers[item.questionId]).length;

  function selectAnswer(option) {
    const answers = { ...attempt.answers, [question.questionId]: option };
    if (!option) delete answers[question.questionId];
    const next = { ...attempt, answers };
    setAttempt(next);
    saveAttempt(associate.id, assessment.assessmentId, next);
  }

  async function submit() {
    if (submitStarted.current) return;
    submitStarted.current = true;
    setSubmitting(true);
    setSubmitError(null);
    // Unanswered questions are left out. The backend gives them 0 marks.
    const answers = questions
      .filter((item) => attempt.answers[item.questionId])
      .map((item) => ({ questionId: item.questionId, selectedAnswer: attempt.answers[item.questionId] }));
    try {
      const result = await submitAssessment(assessment.assessmentId, associate.id, answers);
      clearAttempt(associate.id, assessment.assessmentId);
      navigate(`/results/${result.assessmentResultId}`, { replace: true });
    } catch (failure) {
      // The answers stay on screen and in storage, so nothing is lost.
      submitStarted.current = false;
      setSubmitting(false);
      setConfirming(false);
      setSubmitError(failure);
    }
  }

  return (
    <>
      <div className="attempt-bar">
        <h1>{assessment.title}</h1>
        <AssessmentTimer deadline={attempt.deadline} onExpire={submit} />
      </div>

      {submitError && (
        <div className="status status--error" role="alert">
          <p>Your answers were not submitted. {submitError.message}</p>
          <button type="button" className="button button--quiet" onClick={submit}>Submit again</button>
        </div>
      )}

      <div className="attempt">
        <div className="attempt__question">
          <QuestionCard
            key={question.questionId}
            question={question}
            number={currentIndex + 1}
            total={questions.length}
            selectedAnswer={attempt.answers[question.questionId]}
            onSelect={selectAnswer}
          />
          <div className="attempt__steps">
            <button
              type="button"
              className="button button--quiet"
              disabled={currentIndex === 0}
              onClick={() => setCurrentIndex(currentIndex - 1)}
            >
              Previous
            </button>
            <button
              type="button"
              className="button button--quiet"
              disabled={currentIndex === questions.length - 1}
              onClick={() => setCurrentIndex(currentIndex + 1)}
            >
              Next
            </button>
          </div>
        </div>

        <AnswerSheet
          questions={questions}
          answers={attempt.answers}
          currentIndex={currentIndex}
          onOpen={setCurrentIndex}
        >
          <button type="button" className="button button--wide" disabled={submitting} onClick={() => setConfirming(true)}>
            {submitting ? 'Submitting…' : 'Submit assessment'}
          </button>
        </AnswerSheet>
      </div>

      {confirming && (
        <ConfirmDialog
          title="Submit assessment?"
          confirmLabel="Submit assessment"
          cancelLabel="Keep working"
          busy={submitting}
          onConfirm={submit}
          onCancel={() => setConfirming(false)}
        >
          <p>
            {unansweredCount === 0
              ? 'You answered every question. You cannot change answers after submitting.'
              : `${plural(unansweredCount, 'question')} not answered. Unanswered questions score 0, and you cannot change answers after submitting.`}
          </p>
        </ConfirmDialog>
      )}
    </>
  );
}
