import { useId } from 'react';

/** Label, control and error message. `as` can be input, select or textarea. */
export default function FormField({ label, error, as: Control = 'input', className = '', children, ...controlProps }) {
  const id = useId();
  return (
    <div className={`field ${className}`}>
      <label htmlFor={id}>{label}</label>
      <Control
        id={id}
        aria-invalid={error ? true : undefined}
        aria-describedby={error ? `${id}-error` : undefined}
        {...controlProps}
      >
        {children}
      </Control>
      {error && <p id={`${id}-error`} className="field__error">{error}</p>}
    </div>
  );
}
