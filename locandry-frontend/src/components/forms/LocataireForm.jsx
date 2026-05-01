import React, { useState, useEffect } from 'react';
import { FiMail, FiUser, FiPhone, FiMapPin } from 'react-icons/fi';
import './LocataireForm.css';

function LocataireForm({ initialData, onSubmit, onCancel, isLoading }) {
  const [formData, setFormData] = useState({
    nom: '', prenom: '', email: '', telephone: '', adresse: ''
  });

  useEffect(() => {
    if (initialData) {
      setFormData({
        nom:       initialData.nom       || '',
        prenom:    initialData.prenom    || '',
        email:     initialData.email     || '',
        telephone: initialData.telephone || '',
        adresse:   initialData.adresse   || '',
      });
    }
  }, [initialData]);

  const handleChange = (e) => setFormData({ ...formData, [e.target.name]: e.target.value });

  const handleSubmit = (e) => { e.preventDefault(); onSubmit(formData); };

  return (
    <form onSubmit={handleSubmit}>
      <div className="form-row">
        <div className="form-group">
          <label>Nom *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiUser size={15} /></span>
            <input className="form-control" type="text" name="nom"
              value={formData.nom} onChange={handleChange} required placeholder="Nom" />
          </div>
        </div>
        <div className="form-group">
          <label>Prénom *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiUser size={15} /></span>
            <input className="form-control" type="text" name="prenom"
              value={formData.prenom} onChange={handleChange} required placeholder="Prénom" />
          </div>
        </div>
      </div>

      <div className="form-group">
        <label>Email</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiMail size={15} /></span>
          <input className="form-control" type="email" name="email"
            value={formData.email} onChange={handleChange} placeholder="email@exemple.com" />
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
        <label>Adresse</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiMapPin size={15} /></span>
          <input className="form-control" type="text" name="adresse"
            value={formData.adresse} onChange={handleChange} placeholder="Adresse" />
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

export default LocataireForm;