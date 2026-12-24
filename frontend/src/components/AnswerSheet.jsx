import { useEffect, useRef } from 'react';
import { ANSWER_OPTIONS } from '../utils/labels.js';

/** Overview of all answers, drawn like an OMR sheet. Selecting a row opens that question. */
export default function AnswerSheet({ questions, answers, currentIndex, onOpen, children }) {
  const answeredCount = questions.filter((question) => answers[question.questionId]).length;

  const rowsRef = useRef(null);

  // Keep the current row visible in a long sheet. Only the list scrolls, never the page.
  useEffect(() => {
    const rows = rowsRef.current;
    const row = rows.children[currentIndex];
    rows.scrollTop = row.offsetTop - rows.offsetTop - rows.clientHeight / 2;
  }, [currentIndex]);

  return (
    <aside className="sheet" aria-label="Answer sheet">
      <p className="sheet__count"><strong>{answeredCount}</strong> of {questions.length} answered</p>
      <ol ref={rowsRef} className="sheet__rows">
        {questions.map((question, index) => {
          const answer = answers[question.questionId];
          return (
            <li key={question.questionId}>
              <button
                type="button"
                className={`sheet__row${answer ? ' sheet__row--answered' : ''}`}
                aria-current={index === currentIndex ? 'step' : undefined}
                aria-label={`Question ${index + 1}, ${answer ? `answered ${answer}` : 'not answered'}`}
                onClick={() => onOpen(index)}
              >
                <span className="sheet__number">{index + 1}</span>
                {ANSWER_OPTIONS.map((option) => (
                  <span key={option} className={`bubble bubble--small${answer === option ? ' bubble--filled' : ''}`}>
                    {option}
                  </span>
                ))}
              </button>
            </li>
          );
        })}
      </ol>
      {children}
    </aside>
  );
}
