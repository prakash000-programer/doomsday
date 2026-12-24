import { useNavigate } from 'react-router-dom';

function LoginPage() {
  const navigate = useNavigate();

  function handleSubmit(event) {
    event.preventDefault();
    navigate('/associate');
  }

  return (
    <main className="login-page">
      <section className="login-card" aria-labelledby="login-title">
        <div className="login-brand">
          <span className="brand-mark" aria-hidden="true">P</span>
          <span>PrepDeploy</span>
        </div>
        <h1 id="login-title">Welcome back</h1>
        <p className="page-intro">Sign in to continue to your dashboard.</p>

        <form className="login-form" onSubmit={handleSubmit}>
          <label htmlFor="email">Email address</label>
          <input id="email" name="email" type="email" placeholder="name@company.com" />

          <label htmlFor="password">Password</label>
          <input id="password" name="password" type="password" placeholder="Enter your password" />

          <button type="submit" className="primary-button">Sign in</button>
        </form>
      </section>
    </main>
  );
}

export default LoginPage;
