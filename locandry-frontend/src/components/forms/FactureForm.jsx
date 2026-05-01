import React, { useState, useEffect } from 'react';
import { FiCalendar, FiDollarSign, FiHash, FiInfo } from 'react-icons/fi';
import './FactureForm.css';

const MOIS_NOMS = ['Janvier','Février','Mars','Avril','Mai','Juin','Juillet','Août','Septembre','Octobre','Novembre','Décembre'];
const fmtPreview = (m) => new Intl.NumberFormat('fr-MG').format(Math.round(m)) + ' Ar';

function FactureForm({ initialData, onSubmit, onCancel, isLoading }) {
  const today = new Date();
  const [formData, setFormData] = useState({
    mois:          today.getMonth() + 1,
    annee:         today.getFullYear(),
    montantTotal:  '',
    dateFacture:   today.toISOString().split('T')[0],
    numeroFacture: '',
  });
  const [montantEau, setMontantEau]   = useState(0);
  const [montantElec, setMontantElec] = useState(0);

  useEffect(() => {
    if (initialData) {
      setFormData({
        mois:          initialData.mois          || today.getMonth() + 1,
        annee:         initialData.annee         || today.getFullYear(),
        montantTotal:  initialData.montantTotal  || '',
        dateFacture:   initialData.dateFacture   || today.toISOString().split('T')[0],
        numeroFacture: initialData.numeroFacture || '',
      });
      setMontantEau(initialData.montantEau   || 0);
      setMontantElec(initialData.montantElec || 0);
    }
  }, [initialData]);

  useEffect(() => {
    if (formData.montantTotal) {
      const total = parseFloat(formData.montantTotal) || 0;
      setMontantEau(total / 3);
      setMontantElec(total * 2 / 3);
    } else {
      setMontantEau(0);
      setMontantElec(0);
    }
  }, [formData.montantTotal]);

  const handleChange = (e) => setFormData(p => ({ ...p, [e.target.name]: e.target.value }));
  const handleSubmit = (e) => { e.preventDefault(); onSubmit(formData); };

  return (
    <form onSubmit={handleSubmit}>
      {/* Info banner */}
      <div className="info-banner">
        <FiInfo size={15} />
        <span>Règle de calcul — Eau : 1/3 · Électricité : 2/3 de la facture totale</span>
      </div>

      <div className="form-row">
        <div className="form-group">
          <label>Mois *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <select className="form-control" name="mois" value={formData.mois}
              onChange={handleChange} required disabled={!!initialData}>
              {MOIS_NOMS.map((m, i) => <option key={i+1} value={i+1}>{i+1} — {m}</option>)}
            </select>
          </div>
        </div>
        <div className="form-group">
          <label>Année *</label>
          <div className="input-wrapper">
            <span className="input-icon"><FiCalendar size={15} /></span>
            <input className="form-control" type="number" name="annee"
              value={formData.annee} onChange={handleChange}
              required min="2020" max="2030" disabled={!!initialData} />
          </div>
        </div>
      </div>

      <div className="form-group">
        <label>Numéro de facture *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiHash size={15} /></span>
          <input className="form-control" type="text" name="numeroFacture"
            value={formData.numeroFacture} onChange={handleChange}
            required placeholder="FACT-2026-001" />
        </div>
      </div>

      <div className="form-group">
        <label>Date de facture *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiCalendar size={15} /></span>
          <input className="form-control" type="date" name="dateFacture"
            value={formData.dateFacture} onChange={handleChange} required />
        </div>
      </div>

      <div className="form-group">
        <label>Montant total *</label>
        <div className="input-wrapper">
          <span className="input-icon"><FiDollarSign size={15} /></span>
          <input className="form-control" type="number" name="montantTotal"
            value={formData.montantTotal} onChange={handleChange}
            required placeholder="150000" />
        </div>
      </div>

      {/* Répartition preview */}
      <div className="repartition-preview">
        <h4>Répartition automatique</h4>
        <div className="preview-item">
          <span>Eau (1/3)</span>
          <strong>{fmtPreview(montantEau)}</strong>
        </div>
        <div className="preview-item">
          <span>Électricité (2/3)</span>
          <strong>{fmtPreview(montantElec)}</strong>
        </div>
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel}>Annuler</button>
        <button type="submit" className="btn btn-primary" disabled={isLoading}>
          {isLoading ? 'Enregistrement…' : (initialData ? 'Modifier' : 'Enregistrer la facture')}
        </button>
      </div>
    </form>
  );
}

export default FactureForm;