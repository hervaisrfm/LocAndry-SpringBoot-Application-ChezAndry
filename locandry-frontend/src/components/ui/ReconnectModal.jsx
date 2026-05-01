import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { FiAlertCircle, FiLogIn, FiX } from 'react-icons/fi';
import { login } from '../../services/authService';
import './ReconnectModal.css';

function ReconnectModal({ isOpen, onClose, onSuccess }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      await login(email, password);
      onSuccess();
      onClose();
    } catch (err) {
      setError('Email ou mot de passe incorrect');
    } finally {
      setLoading(false);
    }
  };

  if (!isOpen) return null;

  return (
    <AnimatePresence>
      <motion.div
        className="reconnect-overlay"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
      >
        <motion.div
          className="reconnect-modal"
          initial={{ scale: 0.9, opacity: 0, y: -50 }}
          animate={{ scale: 1, opacity: 1, y: 0 }}
          exit={{ scale: 0.9, opacity: 0, y: -50 }}
          transition={{ type: 'spring', damping: 25 }}
        >
          <div className="reconnect-header">
            <FiAlertCircle className="reconnect-icon" />
            <h2>Session expirée</h2>
            <button className="reconnect-close" onClick={onClose}>
              <FiX size={20} />
            </button>
          </div>

          <div className="reconnect-body">
            <p>Votre session a expiré. Veuillez vous reconnecter pour continuer.</p>

            <form onSubmit={handleSubmit} className="reconnect-form">
              {error && <div className="reconnect-error">{error}</div>}

              <div className="form-group">
                <label>Email</label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="exemple@email.com"
                  required
                  autoFocus
                />
              </div>

              <div className="form-group">
                <label>Mot de passe</label>
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  placeholder="••••••••"
                  required
                />
              </div>

              <button type="submit" disabled={loading} className="reconnect-btn">
                <FiLogIn size={18} />
                <span>{loading ? 'Connexion...' : 'Se reconnecter'}</span>
              </button>
            </form>
          </div>
        </motion.div>
      </motion.div>
    </AnimatePresence>
  );
}

export default ReconnectModal;