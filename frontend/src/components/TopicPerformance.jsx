import { formatPercent, RECOMMENDATIONS } from '../utils/labels.js';

/** Topic-wise scores against the 60% and 75% limits. Weak topics are listed first. */
export default function TopicPerformance({ topicResults }) {
  const topics = [...topicResults].sort((a, b) => a.scorePercentage - b.scorePercentage);

  return (
    <div className="topics">
      <div className="topics__scale" aria-hidden="true">
        <span style={{ left: '60%' }}>60</span>
        <span style={{ left: '75%' }}>75</span>
      </div>
      <ul className="topics__list">
        {topics.map((topic) => {
          const recommendation = RECOMMENDATIONS[topic.recommendation];
          return (
            <li key={`${topic.technology}-${topic.topic}`} className={`topic topic--${recommendation.tone}`}>
              <div className="topic__name">
                <strong>{topic.topic}</strong>
                <span className="muted">{topic.technology}</span>
              </div>
              <div className="topic__track" aria-hidden="true">
                <div className="topic__bar" style={{ width: `${topic.scorePercentage}%` }} />
              </div>
              <div className="topic__score">
                <strong>{formatPercent(topic.scorePercentage)}</strong>
                <span className="muted">{topic.marksObtained} of {topic.totalMarks}</span>
              </div>
              <div className="topic__advice">
                <span className={`tag tag--${recommendation.tone}`}>
                  {topic.weakTopic && <span className="tag__weak">Weak topic</span>}
                  {recommendation.label}
                </span>
              </div>
            </li>
          );
        })}
      </ul>
    </div>
  );
}
