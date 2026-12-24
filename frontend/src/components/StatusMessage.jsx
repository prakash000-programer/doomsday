/** One look for loading, empty and error states. */
export default function StatusMessage({ children, error, onRetry }) {
  if (error) {
    return (
      <div className="status status--error" role="alert">
        <p>{error.message}</p>
        {onRetry && <button type="button" className="button button--quiet" onClick={onRetry}>Try again</button>}
      </div>
    );
  }
  return <div className="status" role="status">{children}</div>;
}
