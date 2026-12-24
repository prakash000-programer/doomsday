import { GAP_CATEGORIES, SKILL_LEVELS } from '../utils/labels.js';

const LEVELS = [1, 2, 3, 4, 5];

function bubbleClass(level, currentLevel, requiredLevel) {
  if (level <= currentLevel) return 'bubble bubble--filled';
  if (level <= requiredLevel) return 'bubble bubble--missing';
  return 'bubble bubble--unused';
}

/** Five bubbles, one per level: filled = has it, outlined in amber = still needed. */
export default function SkillGapRow({ gap }) {
  const category = GAP_CATEGORIES[gap.category];

  return (
    <tr>
      <th scope="row">{gap.skillName}</th>
      <td className="levels" data-label="Levels">
        <span className="visually-hidden">
          Has level {gap.currentLevel}, needs level {gap.requiredLevel}
        </span>
        <span className="levels__bubbles" aria-hidden="true">
          {LEVELS.map((level) => (
            <span key={level} className={bubbleClass(level, gap.currentLevel, gap.requiredLevel)}>{level}</span>
          ))}
        </span>
      </td>
      <td data-label="Has">{SKILL_LEVELS[gap.currentLevel]}</td>
      <td data-label="Needs">{SKILL_LEVELS[gap.requiredLevel]}</td>
      <td data-label="Gap" className="numeric">{gap.skillGap}</td>
      <td data-label="Next step"><span className={`tag tag--${category.tone}`}>{category.label}</span></td>
    </tr>
  );
}
