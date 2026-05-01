import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { login } from '../../services/authService';
import { FiMail, FiLock, FiLogIn } from 'react-icons/fi';
import './Login.css';

function Login() {
  const navigate = useNavigate();
  const [email, setEmail]           = useState('');
  const [motDePasse, setMotDePasse] = useState('');
  const [error, setError]           = useState('');
  const [loading, setLoading]       = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await login(email, motDePasse);
      navigate('/dashboard');
    } catch {
      setError('Email ou mot de passe incorrect');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <motion.div
        className="auth-card"
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0,  scale: 1 }}
        transition={{ duration: 0.42, ease: [0.22, 1, 0.36, 1] }}
      >
        {/* Header */}
        <div className="auth-header">
          <span className="auth-logo">LocAndry</span>
          <p className="auth-subtitle">Gestion locative — connexion</p>
        </div>

        <form onSubmit={handleSubmit}>
          {error && <div className="msg-error">{error}</div>}

          <div className="form-group">
            <label>Email</label>
            <div className="input-wrapper">
              <span className="input-icon"><FiMail size={15} /></span>
              <input className="form-control" type="email" value={email}
                onChange={(e) => setEmail(e.target.value)} required placeholder="exemple@email.com" />
            </div>
          </div>

          <div className="form-group">
            <label>Mot de passe</label>
            <div className="input-wrapper">
              <span className="input-icon"><FiLock size={15} /></span>
              <input className="form-control" type="password" value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)} required placeholder="••••••••" />
            </div>
          </div>

          <motion.button
            type="submit"
            className="btn btn-primary"
            disabled={loading}
            style={{ width: '100%', justifyContent: 'center', padding: '11px', marginTop: 4 }}
            whileHover={{ scale: 1.015 }}
            whileTap={{ scale: 0.98 }}
          >
            <FiLogIn size={16} />
            <span>{loading ? 'Connexion…' : 'Se connecter'}</span>
          </motion.button>
        </form>

        <div className="auth-footer">
          Pas encore de compte ? <a href="/register">S'inscrire</a>
        </div>
      </motion.div>
    </div>
  );
}

export default Login;