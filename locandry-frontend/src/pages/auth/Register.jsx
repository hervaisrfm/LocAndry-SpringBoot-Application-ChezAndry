import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { register } from '../../services/authService';
import { FiMail, FiLock, FiUser, FiPhone, FiLogIn } from 'react-icons/fi';
import './Register.css';

function Register() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    email: '', motDePasse: '', nom: '', prenom: '', telephone: ''
  });
  const [error, setError]     = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => setFormData({ ...formData, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true); setError(''); setSuccess('');
    try {
      await register(formData);
      setSuccess('Compte créé ! Redirection vers la connexion…');
      setTimeout(() => navigate('/login'), 2000);
    } catch (err) {
      setError(err.response?.data?.message || 'Erreur lors de l\'inscription');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-container">
      <motion.div
        className="auth-card auth-card-wide"
        initial={{ opacity: 0, y: 24, scale: 0.97 }}
        animate={{ opacity: 1, y: 0,  scale: 1 }}
        transition={{ duration: 0.42, ease: [0.22, 1, 0.36, 1] }}
      >
        <div className="auth-header">
          <span className="auth-logo">LocAndry</span>
          <p className="auth-subtitle">Créer un compte</p>
        </div>

        <form onSubmit={handleSubmit}>
          {error   && <div className="msg-error">{error}</div>}
          {success && <div className="msg-success">{success}</div>}

          <div className="form-row">
            <div className="form-group">
              <label>Nom *</label>
              <div className="input-wrapper">
                <span className="input-icon"><FiUser size={15} /></span>
                <input className="form-control" type="text" name="nom"
                  value={formData.nom} onChange={handleChange} required placeholder="Votre nom" />
              </div>
            </div>
            <div className="form-group">
              <label>Prénom *</label>
              <div className="input-wrapper">
                <span className="input-icon"><FiUser size={15} /></span>
                <input className="form-control" type="text" name="prenom"
                  value={formData.prenom} onChange={handleChange} required placeholder="Votre prénom" />
              </div>
            </div>
          </div>

          <div className="form-group">
            <label>Email *</label>
            <div className="input-wrapper">
              <span className="input-icon"><FiMail size={15} /></span>
              <input className="form-control" type="email" name="email"
                value={formData.email} onChange={handleChange} required placeholder="exemple@email.com" />
            </div>
          </div>

          <div className="form-group">
            <label>Téléphone</label>
            <div className="input-wrapper">
              <span className="input-icon"><FiPhone size={15} /></span>
              <input className="form-control" type="tel" name="telephone"
                value={formData.telephone} onChange={handleChange} placeholder="0321234567" />
            </div>
          </div>

          <div className="form-group">
            <label>Mot de passe *</label>
            <div className="input-wrapper">
              <span className="input-icon"><FiLock size={15} /></span>
              <input className="form-control" type="password" name="motDePasse"
                value={formData.motDePasse} onChange={handleChange}
                required placeholder="••••••••" minLength={6} />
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
            <span>{loading ? 'Inscription…' : 'S\'inscrire'}</span>
          </motion.button>
        </form>

        <div className="auth-footer">
          Déjà un compte ? <a href="/login">Se connecter</a>
        </div>
      </motion.div>
    </div>
  );
}

export default Register;