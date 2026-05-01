import React, { useState, useEffect } from 'react';
import { FiHash, FiUsers, FiAlignLeft, FiHome } from 'react-icons/fi';
import { FaMoneyBillWave } from 'react-icons/fa';
import './LogementForm.css';

function LogementForm({ initialData, onSubmit, onCancel, isLoading }) {
  const [formData, setFormData] = useState({
    numero: '', type: 'Simple', loyerBase: '', capaciteMax: '1', description: '', statut: 'Libre'
  });

  useEffect(() => {
    if (initialData) setFormData({
      numero:      initialData.numero      || '',
      type:        initialData.type        || 'Simple',
      loyerBase:   initialData.loyerBase   || '',
      capaciteMax: initialData.capaciteMax || '1',
      description: initialData.description || '',
      statut:      initialData.statut      || 'Libre',
    });
  }, [initialData]);

  const handleChange = (e) => setFormData({ ...formData, [e.target.name]: e.target.value });
  const handleSubmit = (e) => { e.preventDefault(); onSubmit(formData); };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-group">
        <label>Numéro du logement *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiHash size={15} /></span>
          <input className="form-control" type="text" name="numero"
            value={formData.numero} onChange={handleChange} required placeholder="A101, B202…" />
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Type *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiHome size={15} /></span>
            <select className="form-control" name="type" value={formData.type} onChange={handleChange} required>
              {['Simple','Intermediaire','VIP'].map(t => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
        </div>
        <div className="form-group">
          <label>Loyer de base *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FaMoneyBillWave size={15} /></span>
            <input className="form-control" type="number" name="loyerBase"
              value={formData.loyerBase} onChange={handleChange} required placeholder="150000" />
          </div>
        </div>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Capacité max (pers.) *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiUsers size={15} /></span>
            <input className="form-control" type="number" name="capaciteMax"
              value={formData.capaciteMax} onChange={handleChange} required min="1" />
          </div>
        </div>
        <div className="form-group">
          <label>Statut</label>
          <select className="form-control" name="statut" value={formData.statut} onChange={handleChange}>
            {['Libre','Occupé','En_travaux'].map(s =>
              <option key={s} value={s}>{s === 'En_travaux' ? 'En travaux' : s}</option>)}
          </select>
        </div>
      </div>

      <div className="form-group">
        <label>Description</label>
        <div className="input-wrapper">
          <span className="input-icon" style={{ top: 14, transform: 'none' }}><FiAlignLeft size={15} /></span>
          <textarea className="form-control" name="description" rows="3"
            value={formData.description} onChange={handleChange} placeholder="Description…" />
        </div>
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel}>Annuler</button>
        <button type="submit" className="btn btn-primary" disabled={isLoading}>
          {isLoading ? 'Enregistrement…' : (initialData ? 'Modifier' : 'Ajouter')}
        </button>
      </div>
    </form>
  );
}

export default LogementForm;