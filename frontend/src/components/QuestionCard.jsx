import { ANSWER_OPTIONS, DIFFICULTIES, plural } from '../utils/labels.js';

/** One MCQ with four options. It never receives the correct answer. */
export default function QuestionCard({ question, number, total, selectedAnswer, onSelect }) {
  return (
    <fieldset className="question">
      <legend className="question__text">
        <span className="question__number">Question {number} of {total}</span>
        {question.questionText}
      </legend>
      <p className="question__meta">
        {question.topic}, {DIFFICULTIES[question.difficultyLevel].toLowerCase()}, {plural(question.marks, 'mark')}
      </p>
      <div className="options">
        {ANSWER_OPTIONS.map((option) => (
          <label key={option} className="option">
            <input
              type="radio"
              name={`question-${question.questionId}`}
              value={option}
              checked={selectedAnswer === option}
              onChange={() => onSelect(option)}
            />
            <span className="bubble" aria-hidden="true">{option}</span>
            <span>{question[`option${option}`]}</span>
          </label>
        ))}
      </div>
      <button
        type="button"
        className="link-button"
        disabled={!selectedAnswer}
        onClick={() => onSelect(null)}
      >
        Clear answer
      </button>
    </fieldset>
  );
}
