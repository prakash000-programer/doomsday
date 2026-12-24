import React from 'react';

export default function QuestionNavigator({
  questions,
  currentIndex,
  answersMap,
  onSelect,
  disabled,
}) {
  return (
    <nav className="mi-question-nav" aria-label="Question navigation">
      <h3 className="mi-question-nav__title">Questions</h3>
      <div className="mi-question-nav__grid">
        {questions.map((item, index) => {
          const answerText = answersMap[item.questionId] || '';
          const isAnswered = answerText.trim().length > 0;
          const isCurrent = index === currentIndex;

          const classes = [
            'mi-question-nav__btn',
            isCurrent ? 'mi-question-nav__btn--current' : '',
            isAnswered ? 'mi-question-nav__btn--answered' : '',
          ]
            .filter(Boolean)
            .join(' ');

          return (
            <button
              key={item.questionId}
              type="button"
              className={classes}
              onClick={() => onSelect(index)}
              disabled={disabled}
              aria-current={isCurrent ? 'step' : undefined}
              aria-label={`Question ${index + 1}${isAnswered ? ', answered' : ', unanswered'}`}
            >
              {index + 1}
            </button>
          );
        })}
      </div>
      <div className="mi-question-nav__legend">
        <span><i className="mi-dot mi-dot--current" /> Current</span>
        <span><i className="mi-dot mi-dot--answered" /> Answered</span>
        <span><i className="mi-dot" /> Pending</span>
      </div>
    </nav>
  );
}
