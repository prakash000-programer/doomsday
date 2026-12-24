import { useEffect, useRef, useState } from 'react';

const secondsUntil = (deadline) => Math.max(0, Math.ceil((deadline - Date.now()) / 1000));

/**
 * Counts down to a fixed deadline and calls `onExpire` once.
 * It reads the clock on every tick, so it stays correct when the browser slows a background tab.
 */
export default function AssessmentTimer({ deadline, onExpire }) {
  const [secondsLeft, setSecondsLeft] = useState(() => secondsUntil(deadline));
  const expired = secondsLeft === 0;
  // Always points to the newest onExpire, so the submission contains the latest answers.
  const onExpireRef = useRef(onExpire);
  useEffect(() => {
    onExpireRef.current = onExpire;
  });

  useEffect(() => {
    if (expired) {
      onExpireRef.current();
      return undefined;
    }
    const interval = setInterval(() => setSecondsLeft(secondsUntil(deadline)), 500);
    return () => clearInterval(interval);
  }, [deadline, expired]);

  const minutes = Math.floor(secondsLeft / 60);
  const seconds = String(secondsLeft % 60).padStart(2, '0');
  const isLow = secondsLeft <= 60;

  return (
    <div className={`timer${isLow ? ' timer--low' : ''}`}>
      <span className="timer__label">Time left</span>
      <span className="timer__value" role="timer">{minutes}:{seconds}</span>
      {/* Screen readers hear one warning instead of a message every second. */}
      <span className="visually-hidden" role="status">{isLow && !expired ? 'Less than one minute left' : ''}</span>
    </div>
  );
}
