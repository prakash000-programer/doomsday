import { Link, useSearchParams } from 'react-router-dom';
import SkillGapRow from '../components/SkillGapRow.jsx';
import StatusMessage from '../components/StatusMessage.jsx';
import { useAssociate } from '../context/AssociateContext.jsx';
import { useApi } from '../hooks/useApi.js';
import { getSkillGaps, getWeakTopics } from '../services/skillGapApi.js';
import { formatPercent, RECOMMENDATIONS } from '../utils/labels.js';

export default function SkillGapPage() {
  const { associate, accounts } = useAssociate();
  const [searchParams, setSearchParams] = useSearchParams();
  const requestedId = Number(searchParams.get('accountId'));
  const account = accounts.find((item) => item.id === requestedId) ?? accounts[0];

  if (!account) {
    return <StatusMessage>There are no client accounts yet. Add one in account configuration.</StatusMessage>;
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Skill gap</h1>
          <p className="lead">The levels a client account asks for, next to the levels {associate.name} has.</p>
        </div>
        <label className="field">
          <span>Client account</span>
          <select value={account.id} onChange={(event) => setSearchParams({ accountId: event.target.value })}>
            {accounts.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
          </select>
        </label>
      </div>
      <SkillGapReport associateId={associate.id} accountId={account.id} />
    </>
  );
}

function SkillGapReport({ associateId, accountId }) {
  const { data, error, loading, reload } = useApi(
    () => Promise.all([getSkillGaps(associateId, accountId), getWeakTopics(associateId, accountId)]),
    [associateId, accountId],
  );

  if (error) return <StatusMessage error={error} onRetry={reload} />;
  if (!data) return <StatusMessage>Comparing skills…</StatusMessage>;

  const [report, weak] = data;
  if (report.totalSkills === 0) {
    return <StatusMessage>{report.accountName} has no required skills yet.</StatusMessage>;
  }

  return (
    <div aria-busy={loading}>
      <p className="gap-summary">
        {report.associateName} meets {report.skillsMet} of {report.totalSkills} skills for {report.accountName}
      </p>
      <ul className="legend" aria-label="Key">
        <li><span className="bubble bubble--small bubble--filled" aria-hidden="true" /> Level reached</li>
        <li><span className="bubble bubble--small bubble--missing" aria-hidden="true" /> Still needed</li>
        <li><span className="bubble bubble--small bubble--unused" aria-hidden="true" /> Not required</li>
      </ul>
      <div className="table-wrap">
        <table className="table table--gaps">
          <thead>
            <tr>
              <th scope="col">Skill</th>
              <th scope="col">Levels</th>
              <th scope="col">Has</th>
              <th scope="col">Needs</th>
              <th scope="col" className="numeric">Gap</th>
              <th scope="col">Next step</th>
            </tr>
          </thead>
          <tbody>
            {report.skillGaps.map((gap) => <SkillGapRow key={gap.skillName} gap={gap} />)}
          </tbody>
        </table>
      </div>

      <h2 className="section-title">Weak topics for this account</h2>
      <WeakTopics weak={weak} />
    </div>
  );
}

function WeakTopics({ weak }) {
  // null means "not tested yet", which is different from "tested and nothing is weak".
  if (weak.assessmentResultId === null) {
    return (
      <p className="muted">
        No assessment taken yet in the technologies this account needs. <Link to="/">Choose an assessment</Link>
      </p>
    );
  }
  if (weak.weakTopics.length === 0) {
    return <p className="muted">No weak topics in the latest assessments.</p>;
  }
  return (
    <ul className="weak-list">
      {weak.weakTopics.map((topic) => (
        <li key={`${topic.technology}-${topic.topic}`}>
          <span>
            <strong>{topic.topic}</strong> <span className="muted">{topic.technology}</span>
          </span>
          <Link
            to={`/results/${topic.assessmentResultId}`}
            aria-label={`${formatPercent(topic.scorePercentage)}, open the result for ${topic.topic}`}
          >
            {formatPercent(topic.scorePercentage)}
          </Link>
          <span className="tag tag--weak">{RECOMMENDATIONS[topic.recommendation].label}</span>
        </li>
      ))}
    </ul>
  );
}
