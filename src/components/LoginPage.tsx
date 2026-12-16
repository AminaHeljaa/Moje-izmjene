import React, { useState } from 'react';
import { useDriveDesk } from '../store/DriveDeskContext';

export const LoginPage: React.FC = () => {
  const { login } = useDriveDesk();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [rememberMe, setRememberMe] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'error' | 'info'; message: string } | null>(null);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const result = login(username, password, rememberMe);
    if (!result.ok) {
      setFeedback({ type: 'error', message: result.error || 'Neuspješna prijava.' });
    } else {
      setFeedback(null);
    }
  };

  const handleForgotPassword = () => {
    setFeedback({
      type: 'info',
      message: 'Za resetovanje lozinke kontaktirajte administratora sistema.',
    });
  };

  const fillDemo = (user: string, pass: string) => {
    setUsername(user);
    setPassword(pass);
    setFeedback(null);
  };

  return (
    <div className="login-root">
      <div className="login-left-pane">
        <img src="/images/login.jpeg" alt="DriveDesk Autoškola" />
      </div>

      <div className="login-right-pane">
        <div className="login-card">
          <div className="login-icon-badge" aria-hidden="true">
            <svg width="26" height="26" viewBox="0 0 24 24" fill="white">
              <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.27-3.82c.14-.4.52-.68.96-.68h9.54c.44 0 .82.28.96.68L19 11H5z" />
            </svg>
          </div>

          <h1 className="login-title">Prijava na sistem</h1>
          <p className="login-subtitle">Dobrodošli nazad! Unesite vaše podatke za pristup.</p>

          {feedback && (
            <div className={`login-alert ${feedback.type === 'error' ? 'login-alert-error' : 'login-alert-info'}`}>
              {feedback.message}
            </div>
          )}

          <form className="login-form" onSubmit={handleSubmit}>
            <div className="login-input-group">
              <label className="login-field-label" htmlFor="usernameField">
                Korisničko ime ili E-mail
              </label>
              <div className="login-input-box">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="#9CA3AF">
                  <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z" />
                </svg>
                <input
                  id="usernameField"
                  type="text"
                  placeholder="Unesite korisničko ime ili e-mail"
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  autoFocus
                />
              </div>
            </div>

            <div className="login-input-group">
              <label className="login-field-label" htmlFor="passwordField">
                Lozinka
              </label>
              <div className="login-input-box">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="#9CA3AF">
                  <path d="M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z" />
                </svg>
                <input
                  id="passwordField"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="••••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
                <button
                  type="button"
                  className="eye-icon-btn"
                  onClick={() => setShowPassword((v) => !v)}
                  title={showPassword ? 'Sakrij lozinku' : 'Prikaži lozinku'}
                >
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                    <path d="M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z" />
                  </svg>
                </button>
              </div>
            </div>

            <div className="login-options-row">
              <label className="login-checkbox-label">
                <input
                  type="checkbox"
                  checked={rememberMe}
                  onChange={(e) => setRememberMe(e.target.checked)}
                />
                <span>Zapamti me</span>
              </label>
              <button type="button" className="forgot-link-btn" onClick={handleForgotPassword}>
                Zaboravili ste lozinku?
              </button>
            </div>

            <button type="submit" className="login-button">
              Prijavi se
            </button>
          </form>

          <div className="login-demo-box">
            <div className="login-demo-title">Brza prijava (demo računi iz baze):</div>
            <div className="login-demo-accounts">
              <button type="button" className="login-demo-btn" onClick={() => fillDemo('admin', 'admin123')}>
                Administrator (admin)
              </button>
              <button
                type="button"
                className="login-demo-btn"
                onClick={() => fillDemo('amila.cehajic', 'amila123')}
              >
                Instruktor (amila.cehajic)
              </button>
              <button
                type="button"
                className="login-demo-btn"
                onClick={() => fillDemo('demo.instruktor', 'demo123')}
              >
                Instruktor (demo.instruktor)
              </button>
            </div>
          </div>

          <div className="login-footer-box">
            <span className="login-footer-help">Potrebna vam je pomoć? Kontaktirajte administratora</span>
            <span className="login-footer-copy">© 2026 DriveDesk. Sva prava zadržana.</span>
          </div>
        </div>
      </div>
    </div>
  );
};
